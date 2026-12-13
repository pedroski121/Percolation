import edu.princeton.cs.algs4.StdRandom;
import edu.princeton.cs.algs4.StdStats;


public class PercolationStats {
    private static final double CONFIDENCE_95 = 1.96;
    private int trials; 
    private int grid;
    private double[] xt;

    // perform independent trials on an n-by-n grid
    public PercolationStats(int n, int trials) {
        if (n <= 0 || trials <= 0) {
            throw new IllegalArgumentException();
        }
        Percolation p;
        grid = n*n;
        this.trials = trials;
        xt = new double[trials];
       for (int i = 0; i < xt.length; i++) {
        p = new Percolation(n);     

        while (true) {
            p.open(StdRandom.uniformInt(1, n+1), StdRandom.uniformInt(1, n+1));
            if (p.percolates()) {
                xt[i] = (double) p.numberOfOpenSites()/(double) grid;
                break;
            }
        }
     }  
        
    }

    // sample mean of percolation threshold
    public double mean() {
        return StdStats.mean(xt);
    }

    // sample standard deviation of percolation threshold
    public double stddev() {
        return StdStats.stddev(xt);
    }

    // low endpoint of 95% confidence interval
    public double confidenceLo() {
        return mean() - (CONFIDENCE_95 * stddev() / Math.sqrt(trials));
    }

    // high endpoint of 95% confidence interval
    public double confidenceHi() {
        return mean() + (CONFIDENCE_95 * stddev() / Math.sqrt(trials));
    }

//    // test client (see below)
   public static void main(String[] args) {
        
        int gridSize = Integer.parseInt(args[0]);
        int trials = Integer.parseInt(args[1]);
        
        
        PercolationStats p = new PercolationStats(gridSize, trials);
        System.out.println("mean = "+p.mean());
        System.out.println("stddev = "+p.stddev());
        double lowConfidence = p.confidenceLo();
        double highConfidence = p.confidenceHi();
        System.out.println("95% confidence interval = "+"["+lowConfidence+", "+highConfidence+"]");

   }

}