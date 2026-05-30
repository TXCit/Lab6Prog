package managers;

import commands.Command;
import io.InputManager;
import io.OutputManager;
import util.ExecutionContext;
import util.InputTerminatedException;

import java.io.IOException;
import java.nio.file.Path;
import java.util.*;

/**
 * Регистрирует и исполняет пользовательские команды.
 * <p>
 * Также отвечает за историю команд и контроль рекурсивного выполнения скриптов.
 */
public final class CommandManager {
    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final OutputManager out;
    private final InputManager in;
    private final HistoryManager historyManager = new HistoryManager();

    private final Deque<Path> scriptStack = new ArrayDeque<>();
    private final Set<Path> scriptSet = new HashSet<>();

    /**
     * Создаёт менеджер команд.
     *
     * @param out менеджер вывода сообщений
     * @param in менеджер ввода команд и скриптов
     */
    public CommandManager(OutputManager out, InputManager in) {
        this.out = out;
        this.in = in;
    }

    /**
     * Регистрирует новую команду по её имени.
     *
     * @param command команда для регистрации
     */
    public void register(Command command) {
        commands.put(command.name(), command);
    }

    /**
     * Возвращает все зарегистрированные команды в порядке регистрации.
     *
     * @return неизменяемая коллекция команд
     */
    public Collection<Command> getCommands() {
        return Collections.unmodifiableCollection(commands.values());
    }

    /**
     * Ищет зарегистрированную команду по имени.
     *
     * @param name имя команды
     * @return найденная команда или пустой результат
     */
    public Optional<Command> find(String name) {
        return Optional.ofNullable(commands.get(name));
    }

    /**
     * Возвращает менеджер истории выполнения команд.
     *
     * @return менеджер истории
     */
    public HistoryManager getHistoryManager() {
        return historyManager;
    }

    /**
     * Разбирает строку ввода и выполняет соответствующую команду.
     *
     * @param line исходная строка пользовательского ввода
     * @param ctx контекст выполнения команд
     * @return {@code true}, если приложение должно завершиться после выполнения
     */
    public boolean executeLine(String line, ExecutionContext ctx) {
        String[] parts = tokenize(line);
        if (parts.length == 0) return false;

        String cmdName = parts[0];
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);

        Command cmd = commands.get(cmdName);
        if (cmd == null) {
            out.errorln("Неизвестная команда: " + cmdName + ". Введите 'help' для списка команд.");
            return false;
        }

        historyManager.add(cmdName);

        try {
            return cmd.execute(args, ctx);
        } catch (InputTerminatedException e) {
            out.errorln("Ошибка ввода: " + e.getMessage());
            if (in.isScriptMode()) {
                out.errorln("Скрипт будет прерван из-за ошибки ввода.");
                popScript();
            }
            return false;
        } catch (Exception e) {
            out.errorln("Ошибка выполнения команды '" + cmdName + "': " + e.getMessage());
            return false;
        }
    }

    private static String[] tokenize(String line) {
        return line.trim().split("\\s+");
    }

    /**
     * Подключает скрипт к исполнению, если это не приводит к рекурсии.
     *
     * @param fileName путь к скриптовому файлу
     * @return {@code true}, если скрипт успешно подключён
     */
    public boolean pushScript(String fileName) {
        Path p = Path.of(fileName).toAbsolutePath().normalize();

        if (scriptSet.contains(p)) {
            out.errorln("Ошибка: обнаружена рекурсия execute_script (файл уже выполняется): " + p);
            return false;
        }

        try {
            in.pushScript(p.toString());
            scriptStack.push(p);
            scriptSet.add(p);
            return true;
        } catch (IOException e) {
            out.errorln("Не удалось открыть скрипт: " + e.getMessage());
            return false;
        }
    }

    /**
     * Завершает выполнение текущего скрипта и удаляет его из стека активных скриптов.
     */
    public void popScript() {
        if (scriptStack.isEmpty()) return;
        Path p = scriptStack.pop();
        scriptSet.remove(p);
        in.popScript();
    }

    /**
     * Уведомляет менеджер о естественном завершении источника ввода скрипта.
     *
     * @param endedSource абсолютный путь к завершившемуся источнику или {@code null}
     */
    public void notifyScriptEnded(String endedSource) {
        if (endedSource == null || endedSource.equals("STDIN")) return;
        Path p = Path.of(endedSource).toAbsolutePath().normalize();
        scriptSet.remove(p);

        if (!scriptStack.isEmpty() && scriptStack.peek().equals(p)) {
            scriptStack.pop();
            return;
        }
        scriptStack.remove(p);
    }
}
