package util;

import com.google.gson.*;

import java.lang.reflect.Type;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Адаптер Gson для сериализации и десериализации объектов {@link ZonedDateTime}.
 */
public final class ZonedDateTimeAdapter implements JsonSerializer<ZonedDateTime>, JsonDeserializer<ZonedDateTime> {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ISO_ZONED_DATE_TIME;

    /**
     * Создаёт адаптер для работы с {@link ZonedDateTime}.
     */
    public ZonedDateTimeAdapter() {
    }


    /** {@inheritDoc} */
    @Override
    public JsonElement serialize(ZonedDateTime src, Type typeOfSrc, JsonSerializationContext context) {
        return src == null ? JsonNull.INSTANCE : new JsonPrimitive(FMT.format(src));
    }

    /** {@inheritDoc} */
    @Override
    public ZonedDateTime deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
            throws JsonParseException {
        if (json == null || json.isJsonNull()) {
            return null;
        }
        try {
            return ZonedDateTime.parse(json.getAsString(), FMT);
        } catch (Exception e) {
            throw new JsonParseException("Некорректная дата/время ZonedDateTime: " + json, e);
        }
    }
}
