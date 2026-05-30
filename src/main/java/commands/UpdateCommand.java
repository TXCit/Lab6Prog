package commands;

import managers.CollectionManager;
import models.HumanBeing;
import util.ExecutionContext;
import util.HumanBeingInputBuilder;

/**
 * Обновляет значение элемента коллекции по его идентификатору.
 */
public final class UpdateCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, в которой выполняется обновление
     */
    public UpdateCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "update";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "update <id> : обновить значение элемента коллекции по id";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        if (args.length != 1) {
            ctx.out().errorln("Использование: update <id>");
            return false;
        }
        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            ctx.out().errorln("Ошибка: id должен быть числом.");
            return false;
        }

        var existingOpt = collectionManager.findById(id);
        if (existingOpt.isEmpty()) {
            ctx.out().errorln("Элемент с id=" + id + " не найден.");
            return false;
        }

        HumanBeing existing = existingOpt.get();
        HumanBeingInputBuilder builder = new HumanBeingInputBuilder(ctx.in(), ctx.out());
        HumanBeing updated = builder.readForUpdate(existing);

        boolean ok = collectionManager.updateById(id, updated);
        ctx.out().println(ok ? "Элемент обновлён." : "Не удалось обновить элемент.");
        return false;
    }
}
