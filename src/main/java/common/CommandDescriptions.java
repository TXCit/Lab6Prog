package common;

import java.util.List;

/**
 * Справка по клиентским командам, общая для клиента и сервера.
 */
public final class CommandDescriptions {
    private CommandDescriptions() {
    }

    public static List<String> clientVisibleCommands() {
        return List.of(
                "help : вывести справку по доступным командам",
                "info : вывести информацию о коллекции",
                "show : вывести все элементы коллекции",
                "add : добавить новый элемент в коллекцию",
                "update <id> : обновить элемент коллекции по id",
                "remove_by_id <id> : удалить элемент коллекции по id",
                "clear : очистить коллекцию",
                "execute_script <file_name> : выполнить команды из файла на клиенте",
                "exit : завершить клиентское приложение",
                "add_if_min : добавить новый элемент, если он меньше минимального",
                "remove_lower : удалить элементы, меньшие заданного",
                "history : вывести последние команды клиента",
                "count_less_than_weapon_type <weaponType> : подсчитать элементы с меньшим weaponType",
                "print_ascending : вывести элементы в порядке возрастания",
                "print_field_descending_car : вывести car в порядке убывания"
        );
    }
}
