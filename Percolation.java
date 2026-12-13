import edu.princeton.cs.algs4.WeightedQuickUnionUF;


public class Percolation {
    private int[][] sites;
    private WeightedQuickUnionUF uf;
    private WeightedQuickUnionUF fullnessUF;
    private int topVirtual;
    private int bottomVirtual;
    private int n;
    private int openSites;
 
    public Percolation(int n) {
        if (n <= 0) {
            throw new IllegalArgumentException("Index less than zero");
        }
        this.n = n;
        sites = new int[n][n];
        uf = new WeightedQuickUnionUF((n*n)+2);
        fullnessUF = new WeightedQuickUnionUF((n*n)+1);
        topVirtual = n*n;
        bottomVirtual = (n*n) + 1;

    }

    public void open(int row, int col) {
        if (row <= 0 || col <= 0 || row > n || col > n)  {
            throw new IllegalArgumentException();
        }
        // Matrix start from (1,1) but arrays start from (0,0). So reduce one from row and column to match 
        row = row - 1;
        col = col - 1;
        if (sites[row][col] == 1) return;
        
        sites[row][col] = 1;
        openSites++;
        
        // Connect site to top or bottom virtual row only if  the row is at the top/bottom 
        if (row == 0)  {
            uf.union(topVirtual, (row*n) + col);
            fullnessUF.union(topVirtual, (row*n) + col);
        }
        if (row == sites.length - 1) {
            uf.union(bottomVirtual, (row*n) + col);
        }

        // Connect top neighbor
        if (row > 0)  {
            int topNeighbor = sites[row-1][col];
            if (topNeighbor == 1) {
                int neighborId = ((row - 1) * n) + col;
                int siteId = (row*n) + col;
                uf.union(neighborId, siteId);
                fullnessUF.union(neighborId, siteId);
            }
        }
        // Connect bottom neighbor
        if (row < sites.length-1) {
            int bottomNeighbor = sites[row+1][col];
            if (bottomNeighbor == 1) {
                int neighborId = ((row+1) * n) + col;
                int siteId = (row * n) + col;
                uf.union(neighborId, siteId);
                fullnessUF.union(neighborId, siteId);
            }
        }
        // Connect left neighbor
        if (col > 0)  {
            int leftNeighbor = sites[row][col-1];
            if (leftNeighbor == 1) {
                int neighborId = (row*n) + (col-1);
                int siteId = (row*n) + col;
                uf.union(neighborId, siteId);
                fullnessUF.union(neighborId, siteId);
            }
        }

        // Connect right neighbor
        if (col < sites.length - 1) {
            int rightNeighbor = sites[row][col+1];
            if (rightNeighbor == 1) {
                int neighborId = (row*n) + (col + 1);
                int siteId = (row*n) + col;
                uf.union(neighborId, siteId);
                fullnessUF.union(neighborId, siteId);
            }
        }
    }

    public boolean isOpen(int row, int col) {
        if (row < 1 || col < 1 || row > n || col > n)  {
            throw new IllegalArgumentException("Column and Row should be between 0 and n");
        }
        int site = sites[row-1][col-1];
        return site == 1;
    }

    public boolean isFull(int row, int col) {
        if (row < 1 || col < 1 || row > n || col > n) {
            throw new IllegalArgumentException("Column and Row should be between 0 and n");
        }
        int siteId = ((row-1)*n) + (col-1);
        final boolean connected = sites[row-1][col-1] == 1
                && fullnessUF.find(topVirtual) == fullnessUF.find(siteId);
        return connected;
    }

      // returns the number of open sites
    public int numberOfOpenSites() {
        return openSites;
    }

    // does the system percolate?
    public boolean percolates() {
        return uf.find(topVirtual) == uf.find(bottomVirtual);
    }

   public static void main(String[] args) {
    // int n = 5;
    // Percolation p = new Percolation(n);

    // // Open sites in a vertical path (should percolate)
    // p.open(1, 3);
    // p.open(2, 2);
    // p.open(2, 3);
    // p.open(3, 2);
    // p.open(4, 2);
    // p.open(4, 1);

    // System.out.println(p.numberOfOpenSites());
   
    // Check if  site is opened
    // System.out.println(p.isOpen(2,2));

    // Check if  a site is full
    // System.out.println(p.isFull(3,2));

    // Check if  system percolates
    // System.out.println(p.percolates());
    
    }
}

