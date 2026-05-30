package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;
import util.HumanBeingInputBuilder;

/**
 * Добавляет новый элемент в коллекцию.
 */
public final class AddCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, в которую добавляются элементы
     */
    public AddCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "add";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "добавить новый элемент в коллекцию (поля вводятся построчно)";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        HumanBeingInputBuilder builder = new HumanBeingInputBuilder(ctx.in(), ctx.out());
        HumanBeing h = builder.readNew();
        boolean added = collectionManager.add(h);
        ctx.out().println(added ? "Элемент добавлен." : "Элемент не добавлен (возможно, дубль по id).");
        return false;
    }
}
