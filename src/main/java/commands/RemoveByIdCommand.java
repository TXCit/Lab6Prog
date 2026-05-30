package commands;

import managers.CollectionManager;
import util.ExecutionContext;

/**
 * Удаляет элемент коллекции по его идентификатору.
 */
public final class RemoveByIdCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, из которой удаляется элемент
     */
    public RemoveByIdCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "remove_by_id";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "remove_by_id <id> : удалить элемент из коллекции по его id";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        if (args.length != 1) {
            ctx.out().errorln("Использование: remove_by_id <id>");
            return false;
        }
        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            ctx.out().errorln("Ошибка: id должен быть числом.");
            return false;
        }
        boolean removed = collectionManager.removeById(id);
        ctx.out().println(removed ? "Элемент удалён." : "Элемент с id=" + id + " не найден.");
        return false;
    }
}
