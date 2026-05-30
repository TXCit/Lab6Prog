package models;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Модель автомобиля, принадлежащего объекту {@link HumanBeing}.
 */
public class Car implements Comparable<Car>, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private String name; // may be null

    /**
     * Создаёт пустой объект автомобиля.
     */
    public Car() {
    }

    /**
     * Создаёт автомобиль с указанным именем.
     *
     * @param name название автомобиля; может быть {@code null}
     */
    public Car(String name) {
        this.name = name;
    }

    /**
     * Возвращает название автомобиля.
     *
     * @return название автомобиля или {@code null}
     */
    public String getName() {
        return name;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int compareTo(Car other) {
        if (other == null) return 1;
        if (name == null && other.name == null) return 0;
        if (name == null) return -1;
        if (other.name == null) return 1;
        return name.compareToIgnoreCase(other.name);
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Car{name=" + (name == null ? "null" : "'" + name + "'") + '}';
    }

    /** {@inheritDoc} */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Car car)) return false;
        return Objects.equals(name, car.name);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(name);
    }
}
