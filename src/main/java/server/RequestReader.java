package server;

import common.network.NetworkChunk;
import common.network.SerializationUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Модуль чтения UDP-запросов в неблокирующем режиме.
 * Умеет собирать один большой запрос из нескольких UDP-датаграмм.
 */
public final class RequestReader {
    private static final int MAX_DATAGRAM_SIZE = 65_507;

    private final ByteBuffer buffer = ByteBuffer.allocate(MAX_DATAGRAM_SIZE);
    private final Map<String, PartialMessage> requests = new HashMap<>();

    public Optional<ReceivedDatagram> read(DatagramChannel channel) throws IOException {
        buffer.clear();

        SocketAddress address = channel.receive(buffer);

        if (address == null) {
            return Optional.empty();
        }

        buffer.flip();

        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);

        try {
            Object packetObject = SerializationUtils.deserialize(data);

            if (!(packetObject instanceof NetworkChunk chunk)) {
                return Optional.of(new ReceivedDatagram(address, data));
            }

            byte[] fullMessage = acceptChunk(address, chunk);

            if (fullMessage == null) {
                return Optional.empty();
            }

            return Optional.of(new ReceivedDatagram(address, fullMessage));
        } catch (ClassNotFoundException e) {
            throw new IOException("Не удалось десериализовать сетевой фрагмент.", e);
        }
    }

    private byte[] acceptChunk(SocketAddress address, NetworkChunk chunk) throws IOException {
        String key = address + ":" + chunk.messageId();

        PartialMessage partial = requests.computeIfAbsent(
                key,
                ignored -> new PartialMessage(chunk.total())
        );

        byte[] result = partial.add(chunk.index(), chunk.payload());

        if (result != null) {
            requests.remove(key);
        }

        return result;
    }

    private static final class PartialMessage {
        private final byte[][] chunks;
        private int received;

        private PartialMessage(int total) {
            this.chunks = new byte[total][];
        }

        private byte[] add(int index, byte[] payload) throws IOException {
            if (index < 0 || index >= chunks.length) {
                throw new IOException("Получен фрагмент запроса с некорректным номером.");
            }

            if (chunks[index] == null) {
                chunks[index] = payload;
                received++;
            }

            if (received != chunks.length) {
                return null;
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();

            for (byte[] chunk : chunks) {
                out.write(chunk);
            }

            return out.toByteArray();
        }
    }
}