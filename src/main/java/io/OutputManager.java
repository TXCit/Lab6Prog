package io;

import java.io.PrintStream;

/**
 * Централизует вывод обычных сообщений и сообщений об ошибках.
 */
public final class OutputManager {
    private final PrintStream out;
    private final PrintStream err;

    /**
     * Создаёт менеджер вывода.
     *
     * @param out поток стандартного вывода
     * @param err поток вывода ошибок
     */
    public OutputManager(PrintStream out, PrintStream err) {
        this.out = out;
        this.err = err;
    }

    /**
     * Печатает строку в стандартный вывод с переводом строки.
     *
     * @param s выводимая строка
     */
    public void println(String s) {
        out.println(s);
        out.flush();
    }


    /**
     * Печатает пустую строку в стандартный вывод.
     */
    public void println() {
        out.println();
        out.flush();
    }

    /**
     * Печатает строку в стандартный вывод без перевода строки.
     *
     * @param s выводимая строка
     */
    public void print(String s) {
        out.print(s);
        out.flush();
    }

    /**
     * Печатает сообщение об ошибке с переводом строки.
     *
     * @param s текст ошибки
     */
    public void errorln(String s) {

        out.println(s);
        out.flush();
    }

    /**
     * Печатает сообщение об ошибке без перевода строки.
     *
     * @param s текст ошибки
     */
    public void error(String s) {
        out.print(s);
        out.flush();
    }
}
