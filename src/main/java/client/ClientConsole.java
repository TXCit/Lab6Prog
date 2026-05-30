package client;

import common.CommandDescriptions;
import common.network.Request;
import common.network.Response;
import io.InputManager;
import io.OutputManager;
import managers.HistoryManager;
import models.Car;
import models.HumanBeing;
import models.WeaponType;
import util.HumanBeingInputBuilder;
import util.InputTerminatedException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

/**
 * Консоль клиентского приложения.
 */
public final class ClientConsole {
    private static final Set<String> SERVER_COMMANDS = Set.of(
            "info", "show", "add", "update", "remove_by_id", "clear", "add_if_min", "remove_lower",
            "count_less_than_weapon_type", "print_ascending", "print_field_descending_car"
    );

    private static final Set<String> OBJECT_COMMANDS = Set.of("add", "update", "add_if_min", "remove_lower");
    private static final Set<String> NO_ARG_SERVER_COMMANDS = Set.of(
            "info", "show", "add", "clear", "add_if_min", "remove_lower", "print_ascending", "print_field_descending_car"
    );

    private final InputManager in;
    private final OutputManager out;
    private final ClientNetworkManager network;
    private final ClientCommandParser parser = new ClientCommandParser();
    private final HistoryManager history = new HistoryManager();
    private final Set<Path> scriptStack = new HashSet<>();

    public ClientConsole(InputManager in, OutputManager out, ClientNetworkManager network) {
        this.in = in;
        this.out = out;
        this.network = network;
    }

    public void run() {
        out.println("Клиент запущен. Введите help для списка команд.");
        while (true) {
            if (!in.isScriptMode()) {
                out.print("> ");
            }

            String line = in.readLine();
            removeEndedScripts();

            if (line == null) {
                out.println("\nВвод завершён. Завершение клиента.");
                return;
            }

            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            try {
                boolean shouldExit = executeLine(line);
                if (shouldExit) {
                    return;
                }
            } catch (InputTerminatedException e) {
                out.errorln("Ошибка ввода: " + e.getMessage());
                if (in.isScriptMode()) {
                    in.popScript();
                }
            } catch (Exception e) {
                out.errorln("Ошибка: " + e.getMessage());
            }
        }
    }

    private boolean executeLine(String line) throws IOException {
        ClientCommandParser.ParsedCommand command = parser.parse(line);
        String name = command.name();
        String[] args = command.args();
        if (name.isBlank()) {
            return false;
        }

        history.add(name);

        if ("help".equals(name)) {
            printHelp();
            return false;
        }
        if ("exit".equals(name)) {
            out.println("Завершение клиентского приложения.");
            return true;
        }
        if ("history".equals(name)) {
            printHistory();
            return false;
        }
        if ("execute_script".equals(name)) {
            executeScript(args);
            return false;
        }
        if ("save".equals(name)) {
            out.errorln("Команда save убрана из клиента. Сохранять коллекцию может только сервер.");
            return false;
        }
        if (!SERVER_COMMANDS.contains(name)) {
            out.errorln("Неизвестная команда: " + name + ". Введите help для списка команд.");
            return false;
        }

        String validationError = validateClientSide(name, args);
        if (validationError != null) {
            out.errorln(validationError);
            return false;
        }

        HumanBeing humanBeing = null;
        if (OBJECT_COMMANDS.contains(name)) {
            HumanBeingInputBuilder builder = new HumanBeingInputBuilder(in, out);
            humanBeing = builder.readForClient();
        }

        Request request = new Request(name, args, humanBeing);
        try {
            Response response = network.send(request);
            printResponse(response);
        } catch (ServerUnavailableException e) {
            out.errorln(e.getMessage());
        }
        return false;
    }

    private String validateClientSide(String name, String[] args) {
        if (NO_ARG_SERVER_COMMANDS.contains(name) && args.length != 0) {
            return "Использование: " + name;
        }
        if ("update".equals(name)) {
            if (args.length != 1) return "Использование: update <id>";
            return validatePositiveInt(args[0], "id");
        }
        if ("remove_by_id".equals(name)) {
            if (args.length != 1) return "Использование: remove_by_id <id>";
            return validatePositiveInt(args[0], "id");
        }
        if ("count_less_than_weapon_type".equals(name)) {
            if (args.length != 1) {
                return "Использование: count_less_than_weapon_type <weaponType>\nВозможные значения: " + Arrays.toString(WeaponType.values());
            }
            try {
                WeaponType.valueOf(args[0].trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                return "Ошибка: weaponType должен быть одной из констант: " + Arrays.toString(WeaponType.values());
            }
        }
        return null;
    }

    private String validatePositiveInt(String value, String fieldName) {
        try {
            int parsed = Integer.parseInt(value.trim());
            if (parsed <= 0) throw new NumberFormatException();
            return null;
        } catch (NumberFormatException e) {
            return "Ошибка: " + fieldName + " должен быть положительным целым числом.";
        }
    }

    private void printHelp() {
        out.println("Доступные команды:");
        CommandDescriptions.clientVisibleCommands().forEach(c -> out.println("  " + c));
        out.println("Примечание: save недоступна клиенту, сохранение выполняется на сервере.");
    }

    private void printHistory() {
        var commands = history.list();
        if (commands.isEmpty()) {
            out.println("История команд пуста.");
            return;
        }
        out.println("Последние команды:");
        commands.forEach(c -> out.println("  " + c));
    }

    private void executeScript(String[] args) throws IOException {
        if (args.length != 1) {
            out.errorln("Использование: execute_script <file_name>");
            return;
        }

        Path path = Path.of(args[0]).toAbsolutePath().normalize();
        if (scriptStack.contains(path)) {
            out.errorln("Рекурсивный вызов скрипта запрещён: " + path);
            return;
        }

        in.pushScript(path.toString());
        scriptStack.add(path);
    }

    private void removeEndedScripts() {
        String ended;
        while ((ended = in.pollEndedSource()) != null) {
            scriptStack.remove(Path.of(ended).toAbsolutePath().normalize());
        }
    }

    private void printResponse(Response response) {
        if (response.message() != null && !response.message().isBlank()) {
            if (response.success()) {
                out.println(response.message());
            } else {
                out.errorln(response.message());
            }
        }

        for (HumanBeing human : response.humans()) {
            out.println(human.toString());
        }
        for (Car car : response.cars()) {
            out.println(car == null ? "null" : car.toString());
        }
    }
}
