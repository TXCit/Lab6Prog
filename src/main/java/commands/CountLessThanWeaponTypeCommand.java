package commands;

import managers.CollectionManager;
import models.WeaponType;
import util.ExecutionContext;

/**
 * Подсчитывает количество элементов, у которых значение поля weaponType меньше заданного.
 */
public final class CountLessThanWeaponTypeCommand implements Command {
    private final CollectionManager collectionManager;

    /**
     * Создаёт команду.
     *
     * @param collectionManager менеджер коллекции для подсчёта элементов
     */
    public CountLessThanWeaponTypeCommand(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    /** {@inheritDoc} */
    @Override
    public String name() {
        return "count_less_than_weapon_type";
    }

    /** {@inheritDoc} */
    @Override
    public String description() {
        return "count_less_than_weapon_type <weaponType> : вывести количество элементов, weaponType которых меньше заданного";
    }

    /** {@inheritDoc} */
    @Override
    public boolean execute(String[] args, ExecutionContext ctx) {
        if (args.length != 1) {
            ctx.out().errorln("Использование: count_less_than_weapon_type <weaponType>");
            ctx.out().errorln("Возможные значения: AXE, SHOTGUN, BAT");
            return false;
        }
        WeaponType wt;
        try {
            wt = WeaponType.valueOf(args[0].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            ctx.out().errorln("Ошибка: weaponType должен быть одной из констант: AXE, SHOTGUN, BAT");
            return false;
        }
        long count = collectionManager.countLessThanWeaponType(wt);
        ctx.out().println("Количество элементов: " + count);
        return false;
    }
}
