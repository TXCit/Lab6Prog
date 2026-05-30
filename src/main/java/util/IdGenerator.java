package util;

import models.HumanBeing;

import java.util.Collection;

/**
 * Генерирует уникальные положительные идентификаторы для объектов {@link HumanBeing}.
 */
public final class IdGenerator {
    private static int nextId = 1;

    private IdGenerator() {
    }

    /**
     * Возвращает следующий свободный идентификатор.
     *
     * @return новый уникальный id
     */
    public static int next() {
        return nextId++;
    }

    /**
     * Синхронизирует генератор с уже существующей коллекцией объектов.
     * <p>
     * После вызова следующий сгенерированный id не будет пересекаться с
     * положительными id, уже присутствующими в коллекции.
     *
     * @param humans коллекция существующих объектов
     */
    public static void syncWith(Collection<HumanBeing> humans) {
        java.util.HashSet<Integer> used = new java.util.HashSet<>();

        for (HumanBeing h : humans) {
            if (h != null && h.getId() != null && h.getId() > 0) {
                used.add(h.getId());
            }
        }

        int candidate = 1;
        while (used.contains(candidate)) {
            if (candidate == Integer.MAX_VALUE) {
                throw new IllegalStateException(
                        "Невозможно сгенерировать новый id: все положительные int id заняты (до Integer.MAX_VALUE)."
                );
            }
            candidate++;
        }

        nextId = candidate;
    }
}
