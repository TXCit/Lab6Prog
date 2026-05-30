package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;

/**
 * Печатает элементы коллекции в порядке возрастания.
 */
public final class PrintAscendingCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, элементы которой выводятся
     */
    public PrintAscendingCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "print_ascending";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести элементы коллекции в порядке возрастания";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        var list = collectionManager.sortedAscending();
        if (list.isEmpty()) {
            ctx.out().println("Коллекция пуста.");
            return false;
        }
        for (HumanBeing h : list) {
            ctx.out().println(h.toString());
        }
        return false;
    }
}
