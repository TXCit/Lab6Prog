package models;

import java.io.Serializable;

/**
 * Возможные значения настроения человека.
 */
public enum Mood implements Serializable {
    /** Печальное настроение. */
    SORROW,
    /** Тоскливое настроение. */
    LONGING,
    /** Мрачное настроение. */
    GLOOM,
    /** Неистовое состояние. */
    FRENZY
}
