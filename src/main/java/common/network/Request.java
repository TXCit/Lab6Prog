package common.network;

import models.HumanBeing;

import java.io.Serial;
import java.io.Serializable;
import java.util.Arrays;

/**
 * Сериализуемый запрос клиента к серверу.
 * Передаётся по UDP как объект, а не как простая строка команды.
 */
public final class Request implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final String commandName;
    private final String[] args;
    private final HumanBeing humanBeing;

    public Request(String commandName, String[] args, HumanBeing humanBeing) {
        this.commandName = commandName;
        this.args = args == null ? new String[0] : args.clone();
        this.humanBeing = humanBeing;
    }

    public String commandName() {
        return commandName;
    }

    public String[] args() {
        return args.clone();
    }

    public HumanBeing humanBeing() {
        return humanBeing;
    }

    @Override
    public String toString() {
        return "Request{" +
                "commandName='" + commandName + '\'' +
                ", args=" + Arrays.toString(args) +
                ", humanBeing=" + humanBeing +
                '}';
    }
}
