import java.util.Arrays;
import java.util.Locale;

public class PercolationBenchmark {
    private static final int[] GRID_SIZES = {50, 100, 200};
    private static final int DEFAULT_TRIALS = 300;
    private static final int DEFAULT_PARALLELISM =
            Math.max(1, Runtime.getRuntime().availableProcessors());
    private static final long DEFAULT_SEED = 20261213L;
    private static final int REPETITIONS = 3;

    private PercolationBenchmark() {
    }

    public static void main(String[] args) {
        if (args.length > 3) {
            System.err.println("Usage: PercolationBenchmark [trials] [parallelism] [seed]");
            System.exit(2);
        }

        int trials = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_TRIALS;
        int parallelism = args.length > 1
                ? Integer.parseInt(args[1]) : DEFAULT_PARALLELISM;
        long seed = args.length > 2 ? Long.parseLong(args[2]) : DEFAULT_SEED;
        if (trials <= 0 || parallelism <= 0) {
            throw new IllegalArgumentException("Trials and parallelism must be positive");
        }

        new PercolationStats(20, 25, 1, seed);
        new PercolationStats(20, 25, parallelism, seed);

        System.out.printf(Locale.ROOT,
                "Trials: %d | Workers: %d | Seed: %d | Runtime: median of %d runs%n",
                trials, parallelism, seed, REPETITIONS);
        System.out.println("| N | Trials | Mean | 95% confidence interval | |mean - 0.593|"
                + " | Serial (ms) | Parallel (ms) | Speedup |");
        System.out.println("|---:|---:|---:|:---:|---:|---:|---:|---:|");

        for (int size : GRID_SIZES) {
            TimedStats serial = measure(size, trials, 1, seed);
            TimedStats parallel = measure(size, trials, parallelism, seed);
            double speedup = (double) serial.medianNanos / parallel.medianNanos;
            double distance = Math.abs(serial.stats.mean() - 0.593);
            System.out.printf(Locale.ROOT,
                    "| %d | %d | %.6f | [%.6f, %.6f] | %.6f | %.2f | %.2f | %.2fx |%n",
                    size, trials, serial.stats.mean(), serial.stats.confidenceLo(),
                    serial.stats.confidenceHi(), distance,
                    serial.medianNanos / 1_000_000.0,
                    parallel.medianNanos / 1_000_000.0, speedup);
        }
    }

    private static TimedStats measure(int size, int trials, int parallelism, long seed) {
        long[] durations = new long[REPETITIONS];
        PercolationStats stats = null;
        for (int i = 0; i < REPETITIONS; i++) {
            long start = System.nanoTime();
            stats = new PercolationStats(size, trials, parallelism, seed);
            durations[i] = System.nanoTime() - start;
        }
        Arrays.sort(durations);
        return new TimedStats(stats, durations[REPETITIONS / 2]);
    }

    private static final class TimedStats {
        private final PercolationStats stats;
        private final long medianNanos;

        private TimedStats(PercolationStats stats, long medianNanos) {
            this.stats = stats;
            this.medianNanos = medianNanos;
        }
    }
}
