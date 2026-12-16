package wr.Lab_1;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class Log {

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    public static synchronized void info(String agent, String message) {
        System.out.println(
                "[" + LocalTime.now().format(FORMAT) + "]"
                        + " [" + agent + "] " + message
        );
    }
}