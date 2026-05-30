package server;

import common.CommandDescriptions;
import common.network.Request;
import common.network.Response;
import managers.CollectionManager;
import models.HumanBeing;
import models.WeaponType;
import util.HumanBeingValidator;
import util.IdGenerator;
import util.ValidationException;

import java.time.ZonedDateTime;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * Выполняет полученные от клиента команды над коллекцией на стороне сервера.
 */
public final class ServerCommandExecutor {
    private final CollectionManager collectionManager;

    public ServerCommandExecutor(CollectionManager collectionManager) {
        this.collectionManager = collectionManager;
    }

    public Response execute(Request request) {
        if (request == null || request.commandName() == null || request.commandName().isBlank()) {
            return Response.error("Пустой запрос.");
        }

        String commandName = request.commandName().trim();
        String[] args = request.args();

        try {
            return switch (commandName) {
                case "help" -> help();
                case "info" -> info(args);
                case "show" -> show(args);
                case "add" -> add(args, request.humanBeing());
                case "update" -> update(args, request.humanBeing());
                case "remove_by_id" -> removeById(args);
                case "clear" -> clear(args);
                case "save" -> Response.error("Команда save недоступна клиенту. Сохранять коллекцию может только сервер.");
                case "execute_script" -> Response.error("Команда execute_script выполняется на клиенте и не отправляется на сервер.");
                case "exit" -> Response.error("Команда exit закрывает клиент локально и не должна останавливать сервер.");
                case "add_if_min" -> addIfMin(args, request.humanBeing());
                case "remove_lower" -> removeLower(args, request.humanBeing());
                case "history" -> Response.error("Команда history хранится на клиенте.");
                case "count_less_than_weapon_type" -> countLessThanWeaponType(args);
                case "print_ascending" -> printAscending(args);
                case "print_field_descending_car" -> printFieldDescendingCar(args);
                default -> Response.error("Неизвестная команда: " + commandName + ". Введите help для списка команд.");
            };
        } catch (ValidationException e) {
            return Response.error("Ошибка валидации объекта: " + e.getMessage());
        } catch (Exception e) {
            return Response.error("Ошибка выполнения команды " + commandName + ": " + e.getMessage());
        }
    }

    private Response help() {
        return Response.ok("Доступные команды:\n" + CommandDescriptions.clientVisibleCommands().stream()
                .map(c -> "  " + c)
                .collect(Collectors.joining("\n")));
    }

    private Response info(String[] args) {
        if (args.length != 0) return Response.error("Использование: info");
        return Response.ok("Тип коллекции: " + collectionManager.getCollectionType() + "\n" +
                "Дата инициализации: " + collectionManager.getInitializationDate() + "\n" +
                "Количество элементов: " + collectionManager.size());
    }

    private Response show(String[] args) {
        if (args.length != 0) return Response.error("Использование: show");
        if (collectionManager.size() == 0) return Response.ok("Коллекция пуста.");
        return Response.okWithHumans("Элементы коллекции:", collectionManager.sortedAscending());
    }

    private Response add(String[] args, HumanBeing incoming) throws ValidationException {
        if (args.length != 0) return Response.error("Использование: add");
        HumanBeing h = withServerFields(incoming, IdGenerator.next(), ZonedDateTime.now());
        HumanBeingValidator.validate(h);
        boolean added = collectionManager.add(h);
        return added ? Response.ok("Элемент добавлен. id=" + h.getId())
                : Response.error("Элемент не добавлен: объект с таким id уже есть.");
    }

    private Response update(String[] args, HumanBeing incoming) throws ValidationException {
        if (args.length != 1) return Response.error("Использование: update <id>");
        int id = parseId(args[0]);
        var existing = collectionManager.findById(id);
        if (existing.isEmpty()) return Response.error("Элемент с id=" + id + " не найден.");

        HumanBeing updated = withServerFields(incoming, id, existing.get().getCreationDate());
        HumanBeingValidator.validate(updated);
        boolean ok = collectionManager.updateById(id, updated);
        return ok ? Response.ok("Элемент обновлён.") : Response.error("Не удалось обновить элемент.");
    }

    private Response removeById(String[] args) {
        if (args.length != 1) return Response.error("Использование: remove_by_id <id>");
        int id = parseId(args[0]);
        boolean removed = collectionManager.removeById(id);
        return Response.ok(removed ? "Элемент удалён." : "Элемент с id=" + id + " не найден.");
    }

    private Response clear(String[] args) {
        if (args.length != 0) return Response.error("Использование: clear");
        collectionManager.clear();
        return Response.ok("Коллекция очищена.");
    }

    private Response addIfMin(String[] args, HumanBeing incoming) throws ValidationException {
        if (args.length != 0) return Response.error("Использование: add_if_min");
        HumanBeing candidateForCompare = withServerFields(incoming, Integer.MAX_VALUE, ZonedDateTime.now());
        HumanBeingValidator.validate(candidateForCompare);

        var min = collectionManager.min();
        if (min.isEmpty() || candidateForCompare.compareTo(min.get()) < 0) {
            HumanBeing toAdd = withServerFields(incoming, IdGenerator.next(), ZonedDateTime.now());
            HumanBeingValidator.validate(toAdd);
            collectionManager.add(toAdd);
            return Response.ok("Элемент добавлен (add_if_min). id=" + toAdd.getId());
        }
        return Response.ok("Элемент не добавлен: он не меньше минимального.");
    }

    private Response removeLower(String[] args, HumanBeing incoming) throws ValidationException {
        if (args.length != 0) return Response.error("Использование: remove_lower");
        HumanBeing pivot = withServerFields(incoming, IdGenerator.next(), ZonedDateTime.now());
        HumanBeingValidator.validate(pivot);
        int removed = collectionManager.removeLowerThan(pivot);
        return Response.ok("Удалено элементов: " + removed);
    }

    private Response countLessThanWeaponType(String[] args) {
        if (args.length != 1) {
            return Response.error("Использование: count_less_than_weapon_type <weaponType>\n" +
                    "Возможные значения: " + Arrays.toString(WeaponType.values()));
        }
        WeaponType weaponType;
        try {
            weaponType = WeaponType.valueOf(args[0].trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Response.error("Ошибка: weaponType должен быть одной из констант: " + Arrays.toString(WeaponType.values()));
        }
        return Response.ok("Количество элементов: " + collectionManager.countLessThanWeaponType(weaponType));
    }

    private Response printAscending(String[] args) {
        if (args.length != 0) return Response.error("Использование: print_ascending");
        if (collectionManager.size() == 0) return Response.ok("Коллекция пуста.");
        return Response.okWithHumans("Элементы коллекции в порядке возрастания:", collectionManager.sortedAscending());
    }

    private Response printFieldDescendingCar(String[] args) {
        if (args.length != 0) return Response.error("Использование: print_field_descending_car");
        if (collectionManager.size() == 0) return Response.ok("Коллекция пуста.");
        return Response.okWithCars("car (в порядке убывания):", collectionManager.carsSortedDescending());
    }

    private static int parseId(String value) {
        try {
            int id = Integer.parseInt(value.trim());
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("id должен быть положительным целым числом.");
        }
    }

    private static HumanBeing withServerFields(HumanBeing source, int id, ZonedDateTime creationDate) {
        if (source == null) {
            throw new IllegalArgumentException("Для этой команды необходимо передать объект HumanBeing.");
        }
        return new HumanBeing(
                id,
                source.getName(),
                source.getCoordinates(),
                creationDate,
                source.isRealHero(),
                source.getHasToothpick(),
                source.getImpactSpeed(),
                source.getWeaponType(),
                source.getMood(),
                source.getCar()
        );
    }
}
