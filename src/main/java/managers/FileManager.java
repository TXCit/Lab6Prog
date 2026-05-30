package managers;

import io.OutputManager;
import models.HumanBeing;
import util.GsonProvider;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.*;

/**
 * Отвечает за чтение и запись коллекции в JSON-файл.
 */
public final class FileManager {
    private final Path filePath;
    private final OutputManager out;

    /**
     * Создаёт файловый менеджер.
     *
     * @param filePath путь к JSON-файлу коллекции
     * @param out менеджер вывода служебных сообщений
     */
    public FileManager(Path filePath, OutputManager out) {
        this.filePath = filePath;
        this.out = out;
    }

    /**
     * Возвращает путь к файлу коллекции.
     *
     * @return путь к рабочему файлу
     */
    public Path getFilePath() {
        return filePath;
    }

    /**
     * Считывает коллекцию из файла.
     *
     * @return список элементов, полученных из JSON-файла
     * @throws IOException если файл отсутствует, недоступен или не может быть прочитан
     */
    public List<HumanBeing> read() throws IOException {
        File file = filePath.toFile();

        if (!file.exists()) {
            throw new FileNotFoundException("Файл не найден: " + file.getAbsolutePath());
        }
        if (!file.canRead()) {
            throw new IOException("Нет прав на чтение файла: " + file.getAbsolutePath());
        }

        try (InputStreamReader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            HumanBeing[] arr = GsonProvider.gson().fromJson(reader, HumanBeing[].class);
            if (arr == null) {
                return new ArrayList<>();
            }
            return new ArrayList<>(Arrays.asList(arr));
        }
    }

    /**
     * Записывает коллекцию в файл в формате JSON.
     *
     * @param humans множество элементов для записи
     * @throws IOException если запись в файл невозможна
     */
    public void write(Set<HumanBeing> humans) throws IOException {
        File file = filePath.toFile();

        if (file.exists() && !file.canWrite()) {
            throw new IOException("Нет прав на запись в файл: " + file.getAbsolutePath());
        }

        try (OutputStreamWriter writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8)) {
            GsonProvider.gson().toJson(humans, writer);
            writer.flush();
        }

        out.println("Коллекция сохранена в файл: " + file.getAbsolutePath());
    }
}
