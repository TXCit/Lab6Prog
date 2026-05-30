package commands;

import managers.CollectionManager;
import util.ExecutionContext;

/**
 * Сохраняет текущее состояние коллекции в файл.
 */
public final class SaveCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, выполняющий сохранение
     */
    public SaveCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "save";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "сохранить коллекцию в файл";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        collectionManager.save();
        return false;
    }
}
