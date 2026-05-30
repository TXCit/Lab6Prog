package common.network;

import java.io.Serial;
import java.io.Serializable;

/**
 * Один фрагмент большого сериализованного сообщения.
 */
public final class NetworkChunk implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String messageId;
    private final int index;
    private final int total;
    private final byte[] payload;

    public NetworkChunk(String messageId, int index, int total, byte[] payload) {
        if (messageId == null || messageId.isBlank()) {
            throw new IllegalArgumentException("messageId не может быть пустым");
        }
        if (index < 0) {
            throw new IllegalArgumentException("index не может быть отрицательным");
        }
        if (total <= 0) {
            throw new IllegalArgumentException("total должен быть положительным");
        }
        if (index >= total) {
            throw new IllegalArgumentException("index должен быть меньше total");
        }
        if (payload == null) {
            throw new IllegalArgumentException("payload не может быть null");
        }

        this.messageId = messageId;
        this.index = index;
        this.total = total;
        this.payload = payload;
    }

    public String messageId() {
        return messageId;
    }

    public int index() {
        return index;
    }

    public int total() {
        return total;
    }

    public byte[] payload() {
        return payload;
    }
}
