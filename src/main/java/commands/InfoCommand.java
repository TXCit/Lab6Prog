package commands;

import managers.CollectionManager;
import util.ExecutionContext;

/**
 * Выводит сведения о коллекции: тип, дату инициализации и количество элементов.
 */
public final class InfoCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, о которой выводится информация
     */
    public InfoCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "info";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести информацию о коллекции (тип, дата инициализации, количество элементов)";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        ctx.out().println("Тип коллекции: " + collectionManager.getCollectionType());
        ctx.out().println("Дата инициализации: " + collectionManager.getInitializationDate());
        ctx.out().println("Количество элементов: " + collectionManager.size());
        return false;
    }
}
