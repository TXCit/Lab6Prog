package commands;

import util.ExecutionContext;

/**
 * Общий контракт для всех консольных команд приложения.
 */
public interface Command {

    /**
     * Возвращает каноническое имя команды, используемое при вводе в консоли.
     *
     * @return имя команды
     */
    String name();

    /**
     * Возвращает краткое описание назначения команды.
     *
     * @return человекочитаемое описание команды
     */
    String description();

    /**
     * Выполняет команду с переданными аргументами.
     *
     * @param args аргументы команды без её имени
     * @param ctx контекст выполнения с доступом к вводу, выводу и менеджерам
     * @return {@code true}, если после выполнения необходимо завершить приложение,
     *         иначе {@code false}
     */
    boolean execute(String[] args, ExecutionContext ctx);
}
