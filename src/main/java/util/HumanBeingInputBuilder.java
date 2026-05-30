package util;

import io.InputManager;
import io.OutputManager;
import models.*;

import java.time.ZonedDateTime;

/**
 * Пошагово считывает поля объекта {@link HumanBeing} из пользовательского ввода.
 */
public final class HumanBeingInputBuilder {

    private final InputManager in;
    private final OutputManager out;

    /**
     * Создаёт построитель объекта человека.
     *
     * @param in менеджер ввода
     * @param out менеджер вывода подсказок и ошибок
     */
    public HumanBeingInputBuilder(InputManager in, OutputManager out) {
        this.in = in;
        this.out = out;
    }

    /**
     * Считывает новый объект с автоматически сгенерированными идентификатором и
     * датой создания.
     *
     * @return новый корректный объект {@link HumanBeing}
     */
    public HumanBeing readNew() {
        int id = IdGenerator.next();
        ZonedDateTime creationDate = ZonedDateTime.now();
        return readWithFixedIdAndDate(id, creationDate);
    }

    /**
     * Считывает новое состояние существующего объекта, сохраняя его id и дату создания.
     *
     * @param existing существующий объект, чьи id и creationDate должны сохраниться
     * @return обновлённый объект {@link HumanBeing}
     */
    public HumanBeing readForUpdate(HumanBeing existing) {
        return readWithFixedIdAndDate(existing.getId(), existing.getCreationDate());
    }

    /**
     * Считывает объект для отправки клиентом на сервер.
     * id и creationDate оставляются пустыми: их назначает сервер.
     *
     *  объект с пользовательскими полями без серверных авто-полей
     */
    public HumanBeing readForClient() {
        String name = readRequiredString("Введите name (не пусто): ");
        Coordinates coordinates = readCoordinates();
        boolean realHero = readBoolean("Введите realHero (true/false): ");
        Boolean hasToothpick = readBooleanObject("Введите hasToothpick (true/false): ");
        Long impactSpeed = readNullableLong("Введите impactSpeed (<= 826, пусто = null): ", 826L);
        WeaponType weaponType = readWeaponType();
        Mood mood = readNullableMood();
        Car car = readNullableCar();
        return new HumanBeing(null, name, coordinates, null, realHero, hasToothpick, impactSpeed, weaponType, mood, car);
    }

    private HumanBeing readWithFixedIdAndDate(int id, ZonedDateTime creationDate) {
        String name = readRequiredString("Введите name (не пусто): ");
        Coordinates coordinates = readCoordinates();
        boolean realHero = readBoolean("Введите realHero (true/false): ");
        Boolean hasToothpick = readBooleanObject("Введите hasToothpick (true/false): ");
        Long impactSpeed = readNullableLong("Введите impactSpeed (<= 826, пусто = null): ", 826L);
        WeaponType weaponType = readWeaponType();
        Mood mood = readNullableMood();
        Car car = readNullableCar();

        HumanBeing h = new HumanBeing(id, name, coordinates, creationDate, realHero, hasToothpick,
                impactSpeed, weaponType, mood, car);

        try {
            HumanBeingValidator.validate(h);
        } catch (ValidationException e) {

            throw new InputTerminatedException("Внутренняя ошибка валидации: " + e.getMessage());
        }

        return h;
    }

    private Coordinates readCoordinates() {
        float x = readFloat("Введите coordinates.x (float): ");
        int y = readInt("Введите coordinates.y (int): ");
        return new Coordinates(x, y);
    }

    private Car readNullableCar() {
        String s = readNullableString("Введите car.name (пусто = null): ");
        if (s == null) return null;
        return new Car(s);
    }

    private Mood readNullableMood() {
        out.println("Возможные значения mood: " + joinEnumValues(Mood.values()));
        String s = readNullableString("Введите mood (пусто = null): ");
        if (s == null) return null;
        while (true) {
            try {
                return Mood.valueOf(s.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                out.errorln("Ошибка: mood должен быть одной из констант: " + joinEnumValues(Mood.values()));
                s = readNullableString("Введите mood (пусто = null): ");
                if (s == null) return null;
            }
        }
    }

    private WeaponType readWeaponType() {
        out.println("Возможные значения weaponType: " + joinEnumValues(WeaponType.values()));
        while (true) {
            String s = readRequiredString("Введите weaponType: ");
            try {
                return WeaponType.valueOf(s.trim().toUpperCase());
            } catch (IllegalArgumentException e) {
                out.errorln("Ошибка: weaponType должен быть одной из констант: " + joinEnumValues(WeaponType.values()));
            }
        }
    }

    private static String joinEnumValues(Enum<?>[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            sb.append(values[i].name());
            if (i < values.length - 1) sb.append(", ");
        }
        return sb.toString();
    }

    private String readRequiredString(String prompt) {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) {
                throw new InputTerminatedException("Ввод завершён.");
            }
            line = line.trim();
            if (!line.isEmpty()) {
                return line;
            }
            out.errorln("Ошибка: значение не должно быть пустым. Повторите ввод.");
        }
    }

    private String readNullableString(String prompt) {
        out.print(prompt);
        String line = in.readLine();
        if (line == null) {
            throw new InputTerminatedException("Ввод завершён.");
        }
        line = line.trim();
        return line.isEmpty() ? null : line;
    }

    private int readInt(String prompt) {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) throw new InputTerminatedException("Ввод завершён.");
            line = line.trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                out.errorln("Ошибка: ожидается целое число. Повторите ввод.");
            }
        }
    }

    private float readFloat(String prompt) {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) throw new InputTerminatedException("Ввод завершён.");
            line = line.trim();
            try {
                return Float.parseFloat(line);
            } catch (NumberFormatException e) {
                out.errorln("Ошибка: ожидается число с плавающей точкой (float). Повторите ввод.");
            }
        }
    }

    private Long readNullableLong(String prompt, Long max) {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) throw new InputTerminatedException("Ввод завершён.");
            line = line.trim();
            if (line.isEmpty()) {
                return null;
            }
            try {
                long value = Long.parseLong(line);
                if (max != null && value > max) {
                    out.errorln("Ошибка: число должно быть <= " + max + ". Повторите ввод.");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                out.errorln("Ошибка: ожидается целое число (long). Повторите ввод.");
            }
        }
    }

    private boolean readBoolean(String prompt) {
        while (true) {
            out.print(prompt);
            String line = in.readLine();
            if (line == null) throw new InputTerminatedException("Ввод завершён.");
            line = line.trim().toLowerCase();
            Boolean val = parseBoolean(line);
            if (val != null) return val;
            out.errorln("Ошибка: ожидается true/false. Повторите ввод.");
        }
    }

    private Boolean readBooleanObject(String prompt) {
        return readBoolean(prompt);
    }

    private static Boolean parseBoolean(String s) {
        return switch (s) {
            case "true" -> true;
            case "false" -> false;
            default -> null;
        };
    }
}
