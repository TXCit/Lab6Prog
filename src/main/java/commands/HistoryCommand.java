package commands;

import managers.HistoryManager;
import util.ExecutionContext;

/**
 * Выводит историю последних выполненных команд.
 */
public final class HistoryCommand implements Command {
    private final HistoryManager historyManager;

    /**
     * Создаёт команду.
     *
     * @param historyManager менеджер истории команд
     */
    public HistoryCommand(HistoryManager historyManager) {
        this.historyManager = historyManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "history";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести последние 12 команд (без аргументов)";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        var list = historyManager.list();
        if (list.isEmpty()) {
            ctx.out().println("История пуста.");
            return false;
        }
        ctx.out().println("Последние команды:");
        for (String s : list) {
            ctx.out().println("  " + s);
        }
        return false;
    }
}
