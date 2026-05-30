package app;

import commands.*;
import io.InputManager;
import io.OutputManager;
import managers.CollectionManager;
import managers.CommandManager;
import managers.FileManager;
import util.ExecutionContext;

import java.nio.file.Path;

/**
 * Консольная оболочка приложения.
 * <p>
 * Создаёт менеджеры работы с файлами, коллекцией и командами, загружает данные и
 * запускает основной цикл чтения и исполнения пользовательских команд.
 */
public final class Console {
    private final String dataFileName;
    private final InputManager in;
    private final OutputManager out;

    /**
     * Создаёт консоль приложения.
     *
     * @param dataFileName путь к JSON-файлу, из которого загружается и в который
     *                     сохраняется коллекция
     * @param in менеджер пользовательского ввода
     * @param out менеджер вывода сообщений и ошибок
     */
    public Console(String dataFileName, InputManager in, OutputManager out) {
        this.dataFileName = dataFileName;
        this.in = in;
        this.out = out;
    }

    /**
     * Запускает консольный цикл приложения.
     * <p>
     * Метод инициализирует менеджеры, загружает коллекцию из файла, регистрирует
     * команды и затем читает строки ввода до получения команды завершения или конца
     * входного потока.
     */
    public void run() {
        FileManager fileManager = new FileManager(Path.of(dataFileName), out);
        CollectionManager collectionManager = new CollectionManager(fileManager, out);
        collectionManager.load();

        CommandManager commandManager = new CommandManager(out, in);
        registerCommands(commandManager, collectionManager);

        ExecutionContext ctx = new ExecutionContext(in, out, collectionManager, commandManager);

        out.println("Коллекция загружена. Введите 'help' для списка команд.");
        while (true) {
            if (!in.isScriptMode()) {
                out.print("> ");
            }
            String line = in.readLine();

            String ended;
            while ((ended = in.pollEndedSource()) != null) {
                commandManager.notifyScriptEnded(ended);
            }

            if (line == null) {
                out.println("\nВвод завершён. Завершение программы.");
                break;
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }

            boolean shouldExit = commandManager.executeLine(line, ctx);
            if (shouldExit) {
                break;
            }
        }
    }

    private static void registerCommands(CommandManager cm, CollectionManager collectionManager) {
        cm.register(new HelpCommand(cm));
        cm.register(new InfoCommand(collectionManager));
        cm.register(new ShowCommand(collectionManager));
        cm.register(new AddCommand(collectionManager));
        cm.register(new UpdateCommand(collectionManager));
        cm.register(new RemoveByIdCommand(collectionManager));
        cm.register(new ClearCommand(collectionManager));
        cm.register(new SaveCommand(collectionManager));
        cm.register(new ExecuteScriptCommand(cm));
        cm.register(new ExitCommand());
        cm.register(new AddIfMinCommand(collectionManager));
        cm.register(new RemoveLowerCommand(collectionManager));
        cm.register(new HistoryCommand(cm.getHistoryManager()));
        cm.register(new CountLessThanWeaponTypeCommand(collectionManager));
        cm.register(new PrintAscendingCommand(collectionManager));
        cm.register(new PrintFieldDescendingCarCommand(collectionManager));
    }
}
