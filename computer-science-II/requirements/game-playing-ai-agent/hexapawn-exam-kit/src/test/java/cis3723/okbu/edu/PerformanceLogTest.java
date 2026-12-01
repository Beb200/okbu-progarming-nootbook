package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class PerformanceLogTest {
    @TempDir
    Path folder;

    @Test
    void writesHeaderOnceAndOneRowPerMove() throws IOException {
        Path file = folder.resolve("performance_log.csv");
        PerformanceLog log = new PerformanceLog(file);

        log.logMove(2, Player.O, "5", 0.25, 0);
        log.logMove(4, Player.O, "9", 1.5, 3610);

        List<String> lines = Files.readAllLines(file);
        assertEquals(3, lines.size());
        assertEquals(PerformanceLog.HEADER, lines.get(0));
        assertTrue(lines.get(1).endsWith(",2,O,5,0.250,0"), lines.get(1));
        assertTrue(lines.get(2).endsWith(",4,O,9,1.500,3610"), lines.get(2));
    }

    @Test
    void timerReturnsValueAndElapsedTime() {
        Timer.Result<String> result = Timer.time(() -> "done");

        assertEquals("done", result.value());
        assertTrue(result.elapsedNanos() >= 0);
    }
}
