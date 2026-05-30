package server;

import java.net.SocketAddress;

/**
 * Сырые данные UDP-датаграммы вместе с адресом отправителя.
 */
public record ReceivedDatagram(SocketAddress address, byte[] data) {
}
