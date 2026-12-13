import edu.princeton.cs.algs4.StdStats;
import java.util.ArrayList;
import java.util.List;
import java.util.SplittableRandom;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadLocalRandom;

public class PercolationStats {
    private static final double CONFIDENCE_95 = 1.96;

    private final int trials;
    private final double[] thresholds;

    // Perform independent trials on an n-by-n grid using one worker.
    public PercolationStats(int n, int trials) {
        this(n, trials, 1, ThreadLocalRandom.current().nextLong());
    }

    // Perform independent trials using the requested number of workers.
    public PercolationStats(int n, int trials, int parallelism) {
        this(n, trials, parallelism, ThreadLocalRandom.current().nextLong());
    }

    // The seed makes serial and parallel benchmark runs directly comparable.
    public PercolationStats(int n, int trials, int parallelism, long seed) {
        if (n <= 0 || trials <= 0 || parallelism <= 0) {
            throw new IllegalArgumentException("Grid size, trials, and parallelism must be positive");
        }

        this.trials = trials;
        thresholds = new double[trials];

        if (parallelism == 1) {
            SplittableRandom seedGenerator = new SplittableRandom(seed);
            for (int i = 0; i < trials; i++) {
                thresholds[i] = runTrial(n, seedGenerator.split());
            }
        } else {
            runParallelTrials(n, parallelism, seed);
        }
    }

    private void runParallelTrials(int n, int parallelism, long seed) {
        ExecutorService executor = Executors.newFixedThreadPool(Math.min(parallelism, trials));
        try {
            List<Callable<Double>> tasks = new ArrayList<>(trials);
            SplittableRandom seedGenerator = new SplittableRandom(seed);
            for (int i = 0; i < trials; i++) {
                SplittableRandom trialRandom = seedGenerator.split();
                tasks.add(() -> runTrial(n, trialRandom));
            }

            List<Future<Double>> futures = executor.invokeAll(tasks);
            for (int i = 0; i < futures.size(); i++) {
                thresholds[i] = futures.get(i).get();
            }
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Percolation trials were interrupted", exception);
        } catch (ExecutionException exception) {
            throw new IllegalStateException("A percolation trial failed", exception.getCause());
        } finally {
            executor.shutdownNow();
        }
    }

    private static double runTrial(int n, SplittableRandom random) {
        Percolation percolation = new Percolation(n);

        while (!percolation.percolates()) {
            int row = random.nextInt(n) + 1;
            int col = random.nextInt(n) + 1;
            percolation.open(row, col);
        }

        return (double) percolation.numberOfOpenSites() / (n * n);
    }

    // Sample mean of the percolation threshold.
    public double mean() {
        return StdStats.mean(thresholds);
    }

    // Sample standard deviation of the percolation threshold.
    public double stddev() {
        return StdStats.stddev(thresholds);
    }

    // Low endpoint of the 95% confidence interval.
    public double confidenceLo() {
        return mean() - (CONFIDENCE_95 * stddev() / Math.sqrt(trials));
    }

    // High endpoint of the 95% confidence interval.
    public double confidenceHi() {
        return mean() + (CONFIDENCE_95 * stddev() / Math.sqrt(trials));
    }

    public static void main(String[] args) {
        if (args.length < 2 || args.length > 3) {
            System.err.println("Usage: PercolationStats <grid-size> <trials> [parallelism]");
            System.exit(2);
        }

        int gridSize = Integer.parseInt(args[0]);
        int trials = Integer.parseInt(args[1]);
        int parallelism = args.length == 3 ? Integer.parseInt(args[2]) : 1;
        PercolationStats stats = new PercolationStats(gridSize, trials, parallelism);

        System.out.println("grid size = " + gridSize);
        System.out.println("trials = " + trials);
        System.out.println("parallelism = " + parallelism);
        System.out.println("mean = " + stats.mean());
        System.out.println("stddev = " + stats.stddev());
        System.out.println("95% confidence interval = [" + stats.confidenceLo()
                + ", " + stats.confidenceHi() + "]");
    }
}
