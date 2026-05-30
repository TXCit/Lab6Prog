package server;

import common.network.Request;
import common.network.Response;
import common.network.SerializationUtils;
import managers.CollectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.channels.DatagramChannel;

/**
 * Однопоточный UDP-сервер с неблокирующим сетевым каналом.
 */
public final class UDPServer {
    private static final Logger logger = LoggerFactory.getLogger(UDPServer.class);
    private final int port;
    private final CollectionManager collectionManager;
    private final ServerCommandExecutor executor;
    private final RequestReader requestReader = new RequestReader();
    private final ResponseSender responseSender = new ResponseSender();
    private volatile boolean running = true;

    public UDPServer(int port, CollectionManager collectionManager) {
        this.port = port;
        this.collectionManager = collectionManager;
        this.executor = new ServerCommandExecutor(collectionManager);
    }

    public void run() {
        try (DatagramChannel channel = DatagramChannel.open();
             BufferedReader serverConsole = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {

            channel.bind(new InetSocketAddress(port));
            channel.configureBlocking(false);
            logger.info("Сервер запущен на порту {}", port);
            System.out.println("Сервер запущен на порту " + port + ". Команды сервера: help, save, exit");

            while (running) {
                processServerConsole(serverConsole);
                processNetwork(channel);
                Thread.sleep(20);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.warn("Сервер прерван", e);
        } catch (IOException e) {
            logger.error("Ошибка работы UDP-сервера", e);
            System.err.println("Ошибка работы UDP-сервера: " + e.getMessage());
        } finally {
            logger.info("Сохранение коллекции перед завершением сервера");
            collectionManager.save();
            logger.info("Сервер завершил работу");
        }
    }

    public void stop() {
        running = false;
    }

    private void processServerConsole(BufferedReader serverConsole) throws IOException {
        if (!serverConsole.ready()) {
            return;
        }

        String line = serverConsole.readLine();
        if (line == null) {
            return;
        }

        line = line.trim();
        if (line.isEmpty()) {
            return;
        }

        switch (line) {
            case "help" -> System.out.println("Команды сервера:\n  help : справка\n  save : сохранить коллекцию\n  exit : сохранить коллекцию и остановить сервер");
            case "save" -> {
                logger.info("Получена серверная команда save");
                collectionManager.save();
            }
            case "exit" -> {
                logger.info("Получена серверная команда exit");
                running = false;
            }
            default -> System.out.println("Неизвестная серверная команда. Доступны: help, save, exit");
        }
    }

    private void processNetwork(DatagramChannel channel) throws IOException {
        var datagramOpt = requestReader.read(channel);
        if (datagramOpt.isEmpty()) {
            return;
        }

        ReceivedDatagram datagram = datagramOpt.get();
        logger.info("Получен новый запрос от {}", datagram.address());

        Response response;
        try {
            Object object = SerializationUtils.deserialize(datagram.data());
            if (!(object instanceof Request request)) {
                response = Response.error("Сервер получил объект неподдерживаемого типа.");
            } else {
                logger.info("Команда распознана: {}", request.commandName());
                response = executor.execute(request);
                logger.info("Команда {} выполнена, success={}", request.commandName(), response.success());
            }
        } catch (ClassNotFoundException | RuntimeException e) {
            logger.error("Ошибка десериализации или обработки запроса", e);
            response = Response.error("Ошибка обработки запроса на сервере: " + e.getMessage());
        }

        responseSender.send(channel, datagram.address(), response);
        logger.info("Ответ отправлен клиенту {}", datagram.address());
    }
}
