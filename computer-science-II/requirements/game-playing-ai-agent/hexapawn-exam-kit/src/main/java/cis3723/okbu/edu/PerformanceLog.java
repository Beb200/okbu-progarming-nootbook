package cis3723.okbu.edu;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * F5.4/F7.5: appends one CSV row per AI move to a performance log.
 */
public class PerformanceLog {
    public static final String DEFAULT_FILE = "performance_log.csv";
    static final String HEADER = "timestamp,move_number,player,move,time_ms,nodes_explored";

    private final Path file;

    public PerformanceLog(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("File is required");
        }
        this.file = file;
    }

    public Path getFile() {
        return file;
    }

    /** Appends a row, writing the header first if the file is new or empty. */
    public void logMove(int moveNumber, Player player, String move, double timeMillis,
            long nodesExplored) {
        String row = String.format(Locale.ROOT, "%s,%d,%s,%s,%.3f,%d",
                LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME),
                moveNumber, player, move, timeMillis, nodesExplored);
        try {
            boolean needsHeader = !Files.exists(file) || Files.size(file) == 0;
            try (BufferedWriter writer = Files.newBufferedWriter(file,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                if (needsHeader) {
                    writer.write(HEADER);
                    writer.newLine();
                }
                writer.write(row);
                writer.newLine();
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Could not write " + file, e);
        }
    }
}
