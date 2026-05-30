package server;

import common.network.ChunkedDatagramSender;
import common.network.Response;
import common.network.SerializationUtils;

import java.io.IOException;
import java.net.SocketAddress;
import java.nio.channels.DatagramChannel;

/**
 * Модуль отправки сериализованных ответов клиенту по UDP.
 * Если ответ большой, он разбивается на несколько UDP-датаграмм.
 */
public final class ResponseSender {
    private final ChunkedDatagramSender sender = new ChunkedDatagramSender();

    public void send(DatagramChannel channel, SocketAddress address, Response response) throws IOException {
        byte[] bytes = SerializationUtils.serialize(response);
        sender.send(channel, address, bytes);
    }
}