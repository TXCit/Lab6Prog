package commands;

import managers.CollectionManager;
import models.Car;
import util.ExecutionContext;

/**
 * Печатает значения поля car для всех элементов коллекции в порядке убывания.
 */
public final class PrintFieldDescendingCarCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции, из которой извлекаются значения car
     */
    public PrintFieldDescendingCarCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "print_field_descending_car";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "вывести значения поля car всех элементов в порядке убывания";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        var cars = collectionManager.carsSortedDescending();
        if (cars.isEmpty()) {
            ctx.out().println("Коллекция пуста.");
            return false;
        }

        ctx.out().println("car (в порядке убывания):");
        for (Car c : cars) {
            ctx.out().println(c == null ? "null" : c.toString());
        }
        return false;
    }
}
