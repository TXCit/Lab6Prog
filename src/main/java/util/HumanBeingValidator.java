package util;

import models.HumanBeing;

import java.util.HashSet;
import java.util.Set;

/**
 * Выполняет валидацию объектов {@link HumanBeing} и их наборов.
 */
public final class HumanBeingValidator {
    private HumanBeingValidator() {
    }

    /**
     * Проверяет корректность одного объекта.
     *
     * @param h объект для проверки
     * @throws ValidationException если одно из ограничений модели нарушено
     */
    public static void validate(HumanBeing h) throws ValidationException {
        if (h == null) throw new ValidationException("Элемент не должен быть null.");
        if (h.getId() == null || h.getId() <= 0) throw new ValidationException("id должен быть > 0.");
        if (h.getName() == null || h.getName().trim().isEmpty()) throw new ValidationException("name не должен быть пустым.");
        if (h.getCoordinates() == null) throw new ValidationException("coordinates не должен быть null.");
        if (h.getCreationDate() == null) throw new ValidationException("creationDate не должен быть null.");
        if (h.getHasToothpick() == null) throw new ValidationException("hasToothpick не должен быть null.");
        if (h.getWeaponType() == null) throw new ValidationException("weaponType не должен быть null.");
        if (h.getImpactSpeed() != null && h.getImpactSpeed() > 826) throw new ValidationException("impactSpeed должен быть <= 826.");
    }

    /**
     * Проверяет корректность набора объектов и уникальность их идентификаторов.
     *
     * @param humans набор объектов для проверки
     * @throws ValidationException если обнаружено некорректное состояние или
     *                             дублирующийся идентификатор
     */
    public static void validateUniqueIds(Iterable<HumanBeing> humans) throws ValidationException {
        Set<Integer> ids = new HashSet<>();
        for (HumanBeing h : humans) {
            validate(h);
            if (!ids.add(h.getId())) {
                throw new ValidationException("Повторяющийся id в файле: " + h.getId());
            }
        }
    }
}
