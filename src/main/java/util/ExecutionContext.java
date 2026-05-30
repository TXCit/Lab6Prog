package util;

import io.InputManager;
import io.OutputManager;
import managers.CollectionManager;
import managers.CommandManager;

/**
 * Контекст выполнения команды.
 * <p>
 * Содержит ссылки на менеджеры и сервисы, необходимые командам во время работы.
 */
public final class ExecutionContext {
    private final InputManager in;
    private final OutputManager out;
    private final CollectionManager collectionManager;
    private final CommandManager commandManager;

    /**
     * Создаёт контекст выполнения команды.
     *
     * @param in менеджер ввода
     * @param out менеджер вывода
     * @param collectionManager менеджер коллекции
     * @param commandManager менеджер команд
     */
    public ExecutionContext(InputManager in, OutputManager out, CollectionManager collectionManager, CommandManager commandManager) {
        this.in = in;
        this.out = out;
        this.collectionManager = collectionManager;
        this.commandManager = commandManager;
    }

    /**
     * Возвращает менеджер ввода.
     *
     * @return менеджер ввода
     */
    public InputManager in() {
        return in;
    }

    /**
     * Возвращает менеджер вывода.
     *
     * @return менеджер вывода
     */
    public OutputManager out() {
        return out;
    }

    /**
     * Возвращает менеджер коллекции.
     *
     * @return менеджер коллекции
     */
    public CollectionManager collectionManager() {
        return collectionManager;
    }

    /**
     * Возвращает менеджер команд.
     *
     * @return менеджер команд
     */
    public CommandManager commandManager() {
        return commandManager;
    }
}
