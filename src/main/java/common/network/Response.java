package common.network;

import models.Car;
import models.HumanBeing;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Сериализуемый ответ сервера клиенту.
 */
public final class Response implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final boolean success;
    private final String message;
    private final List<HumanBeing> humans;
    private final List<Car> cars;
    private final boolean shutdownServer;

    private Response(boolean success, String message, List<HumanBeing> humans, List<Car> cars, boolean shutdownServer) {
        this.success = success;
        this.message = message == null ? "" : message;
        this.humans = humans == null ? List.of() : new ArrayList<>(humans);
        this.cars = cars == null ? List.of() : new ArrayList<>(cars);
        this.shutdownServer = shutdownServer;
    }

    public static Response ok(String message) {
        return new Response(true, message, List.of(), List.of(), false);
    }

    public static Response okWithHumans(String message, List<HumanBeing> humans) {
        return new Response(true, message, humans, List.of(), false);
    }

    public static Response okWithCars(String message, List<Car> cars) {
        return new Response(true, message, List.of(), cars, false);
    }

    public static Response error(String message) {
        return new Response(false, message, List.of(), List.of(), false);
    }

    public static Response shutdown(String message) {
        return new Response(true, message, List.of(), List.of(), true);
    }

    public boolean success() {
        return success;
    }

    public String message() {
        return message;
    }

    public List<HumanBeing> humans() {
        return Collections.unmodifiableList(humans);
    }

    public List<Car> cars() {
        return Collections.unmodifiableList(cars);
    }

    public boolean shutdownServer() {
        return shutdownServer;
    }
}
