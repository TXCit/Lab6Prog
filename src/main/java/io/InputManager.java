package io;

import util.InputTerminatedException;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Управляет вводом команд из стандартного потока и из вложенных скриптов.
 * <p>
 * Класс поддерживает стек источников ввода, что позволяет выполнять команду
 * {@code execute_script} с защитой от рекурсивных вызовов на уровне
 * {@link managers.CommandManager}.
 */
public final class InputManager {
    private final OutputManager out;
    private final Deque<BufferedReader> readers = new ArrayDeque<>();
    private final Deque<String> sources = new ArrayDeque<>();
    private final Deque<String> endedSources = new ArrayDeque<>();

    /**
     * Создаёт менеджер ввода и регистрирует стандартный поток как базовый источник.
     *
     * @param in входной поток пользователя
     * @param out менеджер вывода для служебных сообщений
     */
    public InputManager(InputStream in, OutputManager out) {
        this.out = out;
        readers.push(new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8)));
        sources.push("STDIN");
    }

    /**
     * Проверяет, выполняется ли в данный момент ввод из скрипта.
     *
     * @return {@code true}, если поверх стандартного ввода открыт хотя бы один
     *         скриптовый источник
     */
    public boolean isScriptMode() {
        return readers.size() > 1;
    }

    /**
     * Читает следующую строку из активного источника ввода.
     * <p>
     * Если текущий скрипт завершается, менеджер автоматически закрывает его и
     * возвращается к предыдущему источнику.
     *
     * @return считанная строка или {@code null}, если все источники ввода исчерпаны
     */
    public String readLine() {
        try {
            while (!readers.isEmpty()) {
                String line = readers.peek().readLine();
                if (line != null) {
                    return line;
                }
                if (readers.size() > 1) {
                    closeTopReader();
                    continue;
                }
                return null;
            }
            return null;
        } catch (IOException e) {
            throw new InputTerminatedException("Ошибка чтения ввода: " + e.getMessage(), e);
        }
    }

    /**
     * Добавляет новый скриптовый источник ввода на вершину стека.
     *
     * @param filePath путь к скриптовому файлу
     * @throws IOException если файл не удалось открыть
     */
    public void pushScript(String filePath) throws IOException {
        File file = new File(filePath);
        InputStreamReader isr = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8);
        readers.push(new BufferedReader(isr));
        sources.push(file.getAbsolutePath());
        out.println(">> Выполнение скрипта: " + file.getAbsolutePath());
    }

    /**
     * Закрывает текущий скриптовый источник ввода и возвращается к предыдущему.
     */
    public void popScript() {
        if (readers.size() <= 1) {
            return;
        }
        closeTopReader();
    }

    /**
     * Возвращает имя текущего активного источника ввода.
     *
     * @return имя текущего источника ввода
     */
    public String currentSource() {
        return sources.peek();
    }

    /**
     * Извлекает имя последнего завершившегося источника ввода.
     *
     * @return имя завершившегося источника или {@code null}, если таких источников нет
     */
    public String pollEndedSource() {
        return endedSources.pollFirst();
    }

    private void closeTopReader() {
        BufferedReader br = readers.pop();
        String src = sources.pop();
        try {
            br.close();
        } catch (IOException ignored) {
        }
        endedSources.addLast(src);
        out.println("<< Завершён ввод из: " + src);
    }
}
