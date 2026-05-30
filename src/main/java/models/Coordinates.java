package models;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

/**
 * Координаты объекта {@link HumanBeing}.
 */
public class Coordinates implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private float x;
    private int y;

    /**
     * Создаёт пустой объект координат.
     */
    public Coordinates() {
    }

    /**
     * Создаёт координаты с заданными значениями.
     *
     * @param x координата X
     * @param y координата Y
     */
    public Coordinates(float x, int y) {
        this.x = x;
        this.y = y;
    }

    /**
     * Возвращает координату X.
     *
     * @return значение X
     */
    public float getX() {
        return x;
    }

    /**
     * Возвращает координату Y.
     *
     * @return значение Y
     */
    public int getY() {
        return y;
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "Coordinates{x=" + x + ", y=" + y + '}';
    }

    /** {@inheritDoc} */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Coordinates that)) return false;
        return Float.compare(that.x, x) == 0 && y == that.y;
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }
}
