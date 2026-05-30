package server;

import io.OutputManager;
import managers.CollectionManager;
import managers.FileManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;

/**
 * Точка входа серверного приложения.
 */
public final class ServerMain {
    private static final Logger logger = LoggerFactory.getLogger(ServerMain.class);

    private ServerMain() {
    }

    public static void main(String[] args) {
        if (args == null || args.length != 2) {
            System.err.println("Использование: java server.ServerMain <data.json> <port>");
            System.err.println("Пример: java server.ServerMain data.json 5555");
            return;
        }

        String fileName = args[0];
        int port;
        try {
            port = Integer.parseInt(args[1]);
            if (port < 1 || port > 65_535) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println("Ошибка: port должен быть числом от 1 до 65535.");
            return;
        }

        OutputManager out = new OutputManager(System.out, System.err);
        FileManager fileManager = new FileManager(Path.of(fileName), out);
        CollectionManager collectionManager = new CollectionManager(fileManager, out);
        logger.info("Загрузка коллекции из файла {}", fileName);
        collectionManager.load();
        logger.info("Коллекция загружена, элементов: {}", collectionManager.size());

        UDPServer server = new UDPServer(port, collectionManager);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Получен сигнал завершения JVM, сервер будет остановлен");
            server.stop();
        }));
        server.run();
    }
}
