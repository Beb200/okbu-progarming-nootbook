package cis3723.okbu.edu;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import cis3723.okbu.edu.LineGame.LineState;

class TournamentTest {
    private final LineGame game = new LineGame();
    private final Tournament<LineState, Integer> tournament = new Tournament<>(game, game.start());
    private final Heuristic<LineState> threat = game.threat();
    private final Heuristic<LineState> positional = game.positional();

    @TempDir
    Path folder;

    @Test
    void playsEveryGameAndAlternatesTheFirstPlayer() {
        List<Tournament.GameRecord> records = tournament.run(threat, positional, 20, 2, 1);

        assertEquals(20, records.size());
        for (Tournament.GameRecord record : records) {
            String expectedFirst = record.gameNumber() % 2 == 1 ? "threat" : "positional";
            assertEquals(expectedFirst, record.firstPlayerHeuristic());
            assertTrue(List.of("threat", "positional", Tournament.DRAW).contains(record.winnerHeuristic()));
            // A game on a line of 7 lasts from 5 to 7 moves.
            assertTrue(record.numMoves() >= 5 && record.numMoves() <= 7, "moves: " + record.numMoves());
        }
    }

    @Test
    void sameSeedGivesTheSameFile() throws IOException {
        // F9.8/F9.9 acceptance and NF6.
        Path first = folder.resolve("first.csv");
        Path second = folder.resolve("second.csv");

        Tournament.writeCsv(first, tournament.run(threat, positional, 20, 2, 99));
        Tournament.writeCsv(second, tournament.run(threat, positional, 20, 2, 99));

        List<String> lines = Files.readAllLines(first);
        assertEquals(Tournament.HEADER, lines.get(0));
        assertEquals(21, lines.size());
        assertEquals(lines, Files.readAllLines(second));
    }

    @Test
    void randomOpeningsVaryTheGames() {
        // Without random openings, every game with the same first player would be identical.
        List<Tournament.GameRecord> records = tournament.run(threat, positional, 40, 2, 7);

        long distinctLengths = records.stream().map(Tournament.GameRecord::numMoves).distinct().count();
        assertTrue(distinctLengths > 1, "all games had the same length");
    }

    @Test
    void totalsAddUpForEachHeuristic() {
        List<Tournament.GameRecord> records = tournament.run(threat, positional, 20, 2, 5);

        List<Tournament.Totals> totals = Tournament.totals(records, "threat", "positional");

        assertEquals(2, totals.size());
        for (Tournament.Totals each : totals) {
            assertEquals(20, each.wins() + each.losses() + each.draws(), each.heuristic());
        }
        assertEquals(totals.get(0).wins(), totals.get(1).losses());
        assertEquals(totals.get(0).draws(), totals.get(1).draws());
    }

    @Test
    void rejectsHeuristicsThatCannotBeToldApart() {
        assertThrows(IllegalArgumentException.class, () -> tournament.run(threat, threat, 2, 2, 1));
        assertThrows(IllegalArgumentException.class,
                () -> tournament.run(threat, new Heuristic<>(Tournament.DRAW, state -> 0), 2, 2, 1));
        assertThrows(IllegalArgumentException.class, () -> tournament.run(threat, positional, 0, 2, 1));
    }
}
