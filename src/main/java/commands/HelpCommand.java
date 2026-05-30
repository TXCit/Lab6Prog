package commands;

import managers.CommandManager;
import util.ExecutionContext;

/**
 * Выводит список зарегистрированных команд и их описания.
 */
public final class HelpCommand implements Command {
    private final CommandManager commandManager;

    /**
     * Создаёт команду.
     *
     * @param commandManager менеджер команд, из которого берётся список доступных команд
     */
    public HelpCommand(CommandManager commandManager) {
        this.commandManager = commandManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "help";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести справку по доступным командам";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        ctx.out().println("Доступные команды:");
        for (Command c : commandManager.getCommands()) {
            ctx.out().println("  " + c.name() + " : " + c.description());
        }
        return false;
    }
}
