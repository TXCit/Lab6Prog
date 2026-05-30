package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;
import util.HumanBeingInputBuilder;

/**
 * Добавляет новый элемент только в том случае, если он меньше текущего минимального элемента коллекции.
 */
public final class AddIfMinCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, с которой работает команда
     */
    public AddIfMinCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "add_if_min";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "добавить новый элемент, если он меньше минимального в коллекции";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        HumanBeingInputBuilder builder = new HumanBeingInputBuilder(ctx.in(), ctx.out());
        HumanBeing candidate = builder.readNew();

        var minOpt = collectionManager.min();
        if (minOpt.isEmpty() || candidate.compareTo(minOpt.get()) < 0) {
            collectionManager.add(candidate);
            ctx.out().println("Элемент добавлен (add_if_min).");
        } else {
            ctx.out().println("Элемент не добавлен: он не меньше минимального.");
        }
        return false;
    }
}
