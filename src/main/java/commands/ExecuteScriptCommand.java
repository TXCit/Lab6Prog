package commands;

import managers.CommandManager;
import util.ExecutionContext;

/**
 * Запускает чтение и исполнение команд из указанного скриптового файла.
 */
public final class ExecuteScriptCommand implements Command {
    private final CommandManager commandManager;

    /**
     * Создаёт команду.
     *
     * @param commandManager менеджер команд, отвечающий за подключение скриптов
     */
    public ExecuteScriptCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "execute_script";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "execute_script <file_name> : считать и исполнить скрипт из указанного файла";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        if (args.length != 1) {
            ctx.out().errorln("Использование: execute_script <file_name>");
            return false;
        }
        commandManager.pushScript(args[0]);
        return false;
    }
}
