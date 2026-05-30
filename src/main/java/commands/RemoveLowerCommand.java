package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;
import util.HumanBeingInputBuilder;

/**
 * Удаляет из коллекции все элементы, меньшие заданного пользователем.
 */
public final class RemoveLowerCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, из которой удаляются элементы
     */
    public RemoveLowerCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "remove_lower";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "удалить из коллекции все элементы, меньшие, чем заданный";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        HumanBeingInputBuilder builder = new HumanBeingInputBuilder(ctx.in(), ctx.out());
        HumanBeing pivot = builder.readNew();

        int removed = collectionManager.removeLowerThan(pivot);
        ctx.out().println("Удалено элементов: " + removed);
        return false;
    }
}
