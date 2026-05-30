package models;

import java.io.Serial;
import java.io.Serializable;
import java.time.ZonedDateTime;
import java.util.Objects;

/**
 * Основная доменная сущность коллекции.
 * <p>
 * Объекты этого класса хранятся в коллекции и сериализуются в JSON-файл.
 */
public class HumanBeing implements Comparable<HumanBeing>, Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Integer id; // >0, уникальный, авто-генерация
    private String name; // не null, не пустая
    private Coordinates coordinates; // не null
    private ZonedDateTime creationDate; // не null, авто-генерация
    private boolean realHero;
    private Boolean hasToothpick; // не null
    private Long impactSpeed; // максимум 826, может быть null
    private WeaponType weaponType; // не null
    private Mood mood; // может быть null
    private Car car; // может быть null

    /**
     * Создаёт пустой объект человека.
     */
    public HumanBeing() {
    }

    /**
     * Создаёт объект человека со всеми полями.
     *
     * @param id уникальный идентификатор
     * @param name имя человека
     * @param coordinates координаты
     * @param creationDate дата создания объекта
     * @param realHero признак настоящего героя
     * @param hasToothpick признак наличия зубочистки
     * @param impactSpeed скорость удара
     * @param weaponType тип оружия
     * @param mood настроение
     * @param car автомобиль
     */
    public HumanBeing(
            Integer id,
            String name,
            Coordinates coordinates,
            ZonedDateTime creationDate,
            boolean realHero,
            Boolean hasToothpick,
            Long impactSpeed,
            WeaponType weaponType,
            Mood mood,
            Car car
    ) {
        this.id = id;
        this.name = name;
        this.coordinates = coordinates;
        this.creationDate = creationDate;
        this.realHero = realHero;
        this.hasToothpick = hasToothpick;
        this.impactSpeed = impactSpeed;
        this.weaponType = weaponType;
        this.mood = mood;
        this.car = car;
    }

    /**
     * Возвращает идентификатор объекта.
     *
     * @return идентификатор
     */
    public Integer getId() {
        return id;
    }

    /**
     * Возвращает имя человека.
     *
     * @return имя
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает координаты человека.
     *
     * @return координаты
     */
    public Coordinates getCoordinates() {
        return coordinates;
    }

    /**
     * Возвращает дату создания объекта.
     *
     * @return дата создания
     */
    public ZonedDateTime getCreationDate() {
        return creationDate;
    }

    /**
     * Проверяет, является ли человек настоящим героем.
     *
     * @return {@code true}, если объект помечен как настоящий герой
     */
    public boolean isRealHero() {
        return realHero;
    }

    /**
     * Возвращает признак наличия зубочистки.
     *
     * @return значение поля hasToothpick
     */
    public Boolean getHasToothpick() {
        return hasToothpick;
    }

    /**
     * Возвращает скорость удара.
     *
     * @return скорость удара или {@code null}
     */
    public Long getImpactSpeed() {
        return impactSpeed;
    }

    /**
     * Возвращает тип оружия.
     *
     * @return тип оружия
     */
    public WeaponType getWeaponType() {
        return weaponType;
    }

    /**
     * Возвращает настроение.
     *
     * @return настроение или {@code null}
     */
    public Mood getMood() {
        return mood;
    }

    /**
     * Возвращает автомобиль.
     *
     * @return автомобиль или {@code null}
     */
    public Car getCar() {
        return car;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Сравнение выполняется сначала по {@code impactSpeed}, затем по
     * {@code weaponType}, и в конце по {@code id}.
     */
    @Override
    public int compareTo(HumanBeing other) {
        if (other == null) return 1;

        long a = impactSpeed == null ? Long.MAX_VALUE : impactSpeed;
        long b = other.impactSpeed == null ? Long.MAX_VALUE : other.impactSpeed;
        int cmp = Long.compare(a, b);
        if (cmp != 0) return cmp;

        cmp = weaponType.compareTo(other.weaponType);
        if (cmp != 0) return cmp;

        return Integer.compare(id, other.id);
    }

    /** {@inheritDoc} */
    @Override
    public String toString() {
        return "HumanBeing{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", coordinates=" + coordinates +
                ", creationDate=" + creationDate +
                ", realHero=" + realHero +
                ", hasToothpick=" + hasToothpick +
                ", impactSpeed=" + impactSpeed +
                ", weaponType=" + weaponType +
                ", mood=" + mood +
                ", car=" + car +
                '}';
    }

    /** {@inheritDoc} */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof HumanBeing that)) return false;
        return Objects.equals(id, that.id);
    }

    /** {@inheritDoc} */
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
