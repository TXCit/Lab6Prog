package commands;

import util.ExecutionContext;

/**
 * Завершает работу приложения без автоматического сохранения коллекции.
 */
public final class ExitCommand implements Command {

    /**
     * Создаёт команду завершения приложения.
     */
    public ExitCommand() {
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "exit";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "завершить программу (без сохранения в файл)";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        ctx.out().println("Завершение программы (без сохранения).");
        return true;
    }
}
