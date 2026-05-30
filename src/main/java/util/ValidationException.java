package util;

/**
 * Исключение, выбрасываемое при нарушении ограничений модели данных.
 */
public class ValidationException extends Exception {
    /**
     * Создаёт исключение валидации с сообщением.
     *
     * @param message описание причины ошибки валидации
     */
    public ValidationException(String message) {
        super(message);
    }
}
