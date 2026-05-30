package managers;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/**
 * Хранит ограниченную историю последних выполненных команд.
 */
public final class HistoryManager {
    private static final int LIMIT = 12;

    /**
     * Создаёт пустую историю команд.
     */
    public HistoryManager() {
    }

    private final Deque<String> history = new ArrayDeque<>(LIMIT);

    /**
     * Добавляет имя команды в историю.
     *
     * @param commandName имя выполненной команды
     */
    public void add(String commandName) {
        if (commandName == null || commandName.isBlank()) {
            return;
        }
        if (history.size() == LIMIT) {
            history.removeFirst();
        }
        history.addLast(commandName);
    }

    /**
     * Возвращает историю команд в порядке их выполнения.
     *
     * @return список последних команд
     */
    public List<String> list() {
        return new ArrayList<>(history);
    }
}
