package commands;

import managers.CollectionManager;
import util.ExecutionContext;

/**
 * Очищает текущую коллекцию.
 */
public final class ClearCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер очищаемой коллекции
     */
    public ClearCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "clear";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "очистить коллекцию";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        collectionManager.clear();
        ctx.out().println("Коллекция очищена.");
        return false;
    }
}
