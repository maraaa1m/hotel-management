package log;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

import model.HotelObserver;
import model.Request;
import model.RequestEvent;

public class ActivityLogger implements HotelObserver {
    private Path file;

    public ActivityLogger(String fileName) {
        this.file = Path.of(fileName);
    }

    @Override
    public void onRequestEvent(Request request, RequestEvent event) {
        String line = LocalDateTime.now() + " | " + event + " | "
                + request.getDescription() + System.lineSeparator();
        try {
            Files.writeString(file, line, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            System.out.println("Could not write the log: " + e.getMessage());
        }
    }
}