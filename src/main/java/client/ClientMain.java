package client;

import io.InputManager;
import io.OutputManager;

import java.io.IOException;

/**
 * Точка входа клиентского приложения.
 */
public final class ClientMain {
    private ClientMain() {
    }

    public static void main(String[] args) {
        if (args == null || args.length != 2) {
            System.err.println("Использование: java client.ClientMain <host> <port>");
            System.err.println("Пример: java client.ClientMain localhost 5555");
            return;
        }

        String host = args[0];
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
        InputManager in = new InputManager(System.in, out);

        try (ClientNetworkManager network = new ClientNetworkManager(host, port)) {
            new ClientConsole(in, out, network).run();
        } catch (IOException e) {
            System.err.println("Не удалось запустить клиент: " + e.getMessage());
        }
    }
}
