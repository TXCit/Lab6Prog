package models;

import java.io.Serializable;

/**
 * Допустимые типы оружия, используемые в модели {@link HumanBeing}.
 */
public enum WeaponType implements Serializable {
    /** Топор. */
    AXE,
    /** Дробовик. */
    SHOTGUN,
    /** Бита. */
    BAT
}
