public class PercolationTest {
    public static void main(String[] args) {
        testPercolationAndBackwash();
        testClosedSitesAreNotFull();
        testConfidenceIntervalCanBeCalledFirst();
        testInvalidArguments();
        System.out.println("All percolation tests passed.");
    }

    private static void testPercolationAndBackwash() {
        Percolation percolation = new Percolation(3);
        percolation.open(1, 1);
        percolation.open(2, 1);
        percolation.open(3, 1);
        percolation.open(3, 3);

        check(percolation.percolates(), "vertical open path should percolate");
        check(!percolation.isFull(3, 3), "disconnected bottom site must not backwash");
        check(percolation.numberOfOpenSites() == 4, "open-site count should be four");
    }

    private static void testClosedSitesAreNotFull() {
        Percolation percolation = new Percolation(2);
        percolation.open(1, 1);

        check(!percolation.isOpen(2, 1), "site should start closed");
        check(!percolation.isFull(2, 1), "closed site must not be full");
        percolation.open(1, 1);
        check(percolation.numberOfOpenSites() == 1, "opening an open site must not increment count");
    }

    private static void testConfidenceIntervalCanBeCalledFirst() {
        PercolationStats stats = new PercolationStats(1, 2);

        check(stats.confidenceLo() == 1.0, "lower confidence bound should be one for a 1x1 grid");
        check(stats.confidenceHi() == 1.0, "upper confidence bound should be one for a 1x1 grid");
    }

    private static void testInvalidArguments() {
        expectIllegalArgument(() -> new Percolation(0));
        expectIllegalArgument(() -> new Percolation(2).open(0, 1));
        expectIllegalArgument(() -> new PercolationStats(2, 0));
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
            throw new AssertionError("expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // Expected.
        }
    }
}
