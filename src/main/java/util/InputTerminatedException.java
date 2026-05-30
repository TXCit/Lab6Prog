package util;

/**
 * Исключение, сигнализирующее о невозможности продолжать пользовательский ввод.
 */
public class InputTerminatedException extends RuntimeException {
    /**
     * Создаёт исключение с сообщением.
     *
     * @param message текст ошибки
     */
    public InputTerminatedException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением и исходной причиной.
     *
     * @param message текст ошибки
     * @param cause исходное исключение
     */
    public InputTerminatedException(String message, Throwable cause) {
        super(message, cause);
    }
}
