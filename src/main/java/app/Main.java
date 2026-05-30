package app;

import io.InputManager;
import io.OutputManager;

/**
 * Точка входа в приложение.
 * <p>
 * Ожидает путь к JSON-файлу с коллекцией в качестве единственного аргумента
 * командной строки, инициализирует менеджеры ввода/вывода и передаёт управление
 * консольному циклу приложения.
 */
public final class Main {

    private Main() {
    }

    /**
     * Запускает приложение.
     *
     * @param args аргументы командной строки; ожидается единственный элемент — путь
     *             к JSON-файлу с исходной коллекцией
     */
    public static void main(String[] args) {
        if (args == null || args.length != 1) {
            System.err.println("Ошибка: необходимо передать имя файла JSON как аргумент командной строки.");
            System.err.println("Пример: java -jar target/itmoprog2sem-lab5-1.0.0.jar data.json");
            return;
        }

        String fileName = args[0];
        OutputManager out = new OutputManager(System.out, System.err);
        InputManager in = new InputManager(System.in, out);

        new Console(fileName, in, out).run();
    }
}
