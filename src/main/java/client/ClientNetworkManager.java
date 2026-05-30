package client;

import common.network.ChunkedDatagramSender;
import common.network.NetworkChunk;
import common.network.Request;
import common.network.Response;
import common.network.SerializationUtils;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.PortUnreachableException;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.HashMap;
import java.util.Map;

/**
 * Отправляет сериализованные запросы и принимает ответы по UDP через неблокирующий канал.
 */
public final class ClientNetworkManager implements AutoCloseable {
    private static final int MAX_DATAGRAM_SIZE = 65_507;
    private static final long RESPONSE_TIMEOUT_MILLIS = 3_000;

    private final DatagramChannel channel;
    private final ChunkedDatagramSender sender = new ChunkedDatagramSender();
    private final Map<String, PartialMessage> responses = new HashMap<>();

    public ClientNetworkManager(String host, int port) throws IOException {
        channel = DatagramChannel.open();
        channel.configureBlocking(false);
        channel.connect(new InetSocketAddress(host, port));
    }

    public Response send(Request request) throws IOException, ServerUnavailableException {
        try {
            responses.clear();

            byte[] requestBytes = SerializationUtils.serialize(request);
            sender.send(channel, requestBytes);

            long deadline = System.currentTimeMillis() + RESPONSE_TIMEOUT_MILLIS;

            while (System.currentTimeMillis() < deadline) {
                Response response = receiveResponseIfReady();

                if (response != null) {
                    return response;
                }

                sleepQuietly(20);
            }

            responses.clear();

            throw new ServerUnavailableException("Сервер временно недоступен или не отвечает.");
        } catch (PortUnreachableException e) {
            throw new ServerUnavailableException("Сервер временно недоступен или не отвечает.", e);
        }
    }

    private Response receiveResponseIfReady() throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(MAX_DATAGRAM_SIZE);
        buffer.clear();

        var address = channel.receive(buffer);

        if (address == null) {
            return null;
        }

        buffer.flip();

        byte[] data = new byte[buffer.remaining()];
        buffer.get(data);

        try {
            Object packetObject = SerializationUtils.deserialize(data);

            if (packetObject instanceof Response response) {
                return response;
            }

            if (!(packetObject instanceof NetworkChunk chunk)) {
                throw new IOException("Сервер вернул объект неподдерживаемого типа.");
            }

            byte[] fullMessage = acceptChunk(chunk);

            if (fullMessage == null) {
                return null;
            }

            Object responseObject = SerializationUtils.deserialize(fullMessage);

            if (responseObject instanceof Response response) {
                return response;
            }

            throw new IOException("Сервер вернул объект неподдерживаемого типа.");
        } catch (ClassNotFoundException e) {
            throw new IOException("Не удалось десериализовать ответ сервера.", e);
        }
    }

    private byte[] acceptChunk(NetworkChunk chunk) throws IOException {
        PartialMessage partial = responses.computeIfAbsent(
                chunk.messageId(),
                id -> new PartialMessage(chunk.total())
        );

        byte[] result = partial.add(chunk.index(), chunk.payload());

        if (result != null) {
            responses.remove(chunk.messageId());
        }

        return result;
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Override
    public void close() throws IOException {
        channel.close();
    }

    private static final class PartialMessage {
        private final byte[][] chunks;
        private int received;

        private PartialMessage(int total) {
            this.chunks = new byte[total][];
        }

        private byte[] add(int index, byte[] payload) throws IOException {
            if (index < 0 || index >= chunks.length) {
                throw new IOException("Получен фрагмент ответа с некорректным номером.");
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