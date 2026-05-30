package client;

/**
 * Исключение для ситуации, когда сервер временно не отвечает.
 */
public final class ServerUnavailableException extends Exception {
    public ServerUnavailableException(String message) {
        super(message);
    }

    public ServerUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
