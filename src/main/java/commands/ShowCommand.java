package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;

/**
 * Выводит все элементы коллекции в строковом виде.
 */
public final class ShowCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер отображаемой коллекции
     */
    public ShowCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "show";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести все элементы коллекции в строковом представлении";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        if (collectionManager.size() == 0) {
            ctx.out().println("Коллекция пуста.");
            return false;
        }
        for (HumanBeing h : collectionManager.getAll()) {
            ctx.out().println(h.toString());
        }
        return false;
    }
}
