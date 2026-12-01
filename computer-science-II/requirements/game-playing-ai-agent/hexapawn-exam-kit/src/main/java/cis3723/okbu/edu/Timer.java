package cis3723.okbu.edu;

import java.util.function.Supplier;

/**
 * F5.3: measures how long a call takes.
 */
public final class Timer {
    /**
     * The value a timed call returned and how long it took.
     */
    public record Result<T>(T value, long elapsedNanos) {
        public double elapsedMillis() {
            return elapsedNanos / 1_000_000.0;
        }
    }

    private Timer() {
    }

    /** Runs the call and returns its value along with the elapsed time. */
    public static <T> Result<T> time(Supplier<T> call) {
        long start = System.nanoTime();
        T value = call.get();
        return new Result<>(value, System.nanoTime() - start);
    }
}
