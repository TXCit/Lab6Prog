package common.network;

import java.io.IOException;
import java.net.SocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.DatagramChannel;
import java.util.Arrays;
import java.util.UUID;

/**
 * Отправляет большое сообщение несколькими UDP-датаграммами.
 */
public final class ChunkedDatagramSender {
    private static final int MAX_DATAGRAM_SIZE = 65_507;

    /**
     * Размер полезной части меньше максимума, потому что сам NetworkChunk
     * тоже сериализуется и добавляет служебные байты.
     */
    private static final int CHUNK_PAYLOAD_SIZE = 200;

    public void send(DatagramChannel channel, SocketAddress address, byte[] data) throws IOException {
        String messageId = UUID.randomUUID().toString();
        int total = Math.max(1, (data.length + CHUNK_PAYLOAD_SIZE - 1) / CHUNK_PAYLOAD_SIZE);

        for (int index = 0; index < total; index++) {
            int from = index * CHUNK_PAYLOAD_SIZE;
            int to = Math.min(data.length, from + CHUNK_PAYLOAD_SIZE);

            byte[] payload = Arrays.copyOfRange(data, from, to);
            NetworkChunk chunk = new NetworkChunk(messageId, index, total, payload);


            System.out.println("Отправляется фрагмент " + (index + 1) + "/" + total
                    + ", размер payload = " + payload.length);

                        byte[] packet = SerializationUtils.serialize(chunk);

            if (packet.length > MAX_DATAGRAM_SIZE) {
                throw new IOException("Фрагмент сообщения всё ещё слишком большой для UDP-датаграммы.");
            }

            sendPacket(channel, address, packet);
        }
    }

    public void send(DatagramChannel channel, byte[] data) throws IOException {
        send(channel, null, data);
    }

    private void sendPacket(DatagramChannel channel, SocketAddress address, byte[] packet) throws IOException {
        ByteBuffer buffer = ByteBuffer.wrap(packet);

        while (true) {
            int sent = address == null
                    ? channel.write(buffer)
                    : channel.send(buffer, address);

            if (sent > 0) {
                return;
            }

            sleepQuietly(2);
        }
    }

    private static void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}