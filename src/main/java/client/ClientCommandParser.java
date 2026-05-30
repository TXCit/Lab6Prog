package client;

import java.util.Arrays;

/**
 * Разбирает строку пользовательского ввода на имя команды и аргументы.
 */
public final class ClientCommandParser {
    public ParsedCommand parse(String line) {
        String[] parts = line == null ? new String[0] : line.trim().split("\\s+");
        if (parts.length == 0 || parts[0].isBlank()) {
            return new ParsedCommand("", new String[0]);
        }
        return new ParsedCommand(parts[0], Arrays.copyOfRange(parts, 1, parts.length));
    }

    public record ParsedCommand(String name, String[] args) {
    }
}
