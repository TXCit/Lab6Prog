package util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.time.ZonedDateTime;

/**
 * Предоставляет единый экземпляр {@link Gson} для сериализации и десериализации
 * объектов приложения.
 */
public final class GsonProvider {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .registerTypeAdapter(ZonedDateTime.class, new ZonedDateTimeAdapter())
            .create();

    private GsonProvider() {
    }

    /**
     * Возвращает настроенный экземпляр {@link Gson}.
     *
     * @return общий экземпляр Gson
     */
    public static Gson gson() {
        return GSON;
    }
}
