# Percolation Simulation

A Java simulation of percolation on an `n`-by-`n` grid. Sites are opened one at a
time, and a weighted union-find data structure tracks whether open sites connect
from the top of the grid to the bottom. Repeated random trials estimate the
percolation threshold and its 95% confidence interval.

## What it demonstrates

- Modeling a grid and validating one-based row and column coordinates.
- Incremental connectivity with weighted quick-union.
- Monte Carlo simulation using randomized site selection.
- Estimating a mean, sample standard deviation, and confidence interval.
- Preventing backwash by maintaining a second union-find structure for fullness
  checks.

## Project files

- `Percolation.java` — grid state, opening, fullness, and percolation queries.
- `PercolationStats.java` — independent trials and statistical summaries.
- `PercolationVisualizer.java` — Swing interface for watching randomized sites
  open on a grid.
- `PercolationTest.java` — focused checks for connectivity, backwash, input
  validation, and confidence intervals.
- `algs4.jar` — Princeton's Algorithms library, used for union-find and
  statistics/random-number utilities. Its `COPYING` license text is included
  inside the JAR.
- `Percolation-Project-Evidence.pdf` — a concise project overview suitable as
  supporting evidence.

## Requirements

- Java 11 or later.
- The included `algs4.jar` dependency.

## Compile and run

Run these commands from this directory:

```sh
mkdir -p out
javac -cp algs4.jar -d out Percolation.java PercolationStats.java PercolationVisualizer.java
java -cp "out:algs4.jar" PercolationStats 20 100
```

The two arguments are grid size and number of trials. The output reports the
mean threshold, sample standard deviation, and 95% confidence interval. Results
vary between runs because each trial opens randomly selected sites.

On Windows, replace the classpath separator `:` with `;`.

## Run the visualizer

```sh
java -cp "out:algs4.jar" PercolationVisualizer
```

Choose a grid size, then use **Start** to animate random site openings, **Pause**
to stop the animation, **Step** to open one site at a time, or **Reset** to start
a fresh randomized trial. Gray sites are blocked, orange sites are open but not
connected to the top, and teal sites are full (connected to the top). The run
stops when the grid percolates and displays the open-site threshold. A desktop
environment capable of displaying Swing windows is required.

## Run the focused checks

```sh
mkdir -p out
javac -cp algs4.jar -d out Percolation.java PercolationStats.java PercolationTest.java
java -cp "out:algs4.jar" PercolationTest
```

## Implementation notes

The grid is represented by an `n`-by-`n` array. Each site maps to a union-find
identifier, and opening a site joins it to any open orthogonal neighbors.
Connectivity operations use weighted quick-union with path compression, with
amortized near-constant time per operation. The data structures use `O(n²)`
space.

One union-find structure includes virtual top and bottom sites for the
percolation query. A second structure omits the virtual bottom site, preventing
sites that connect only to the bottom from being incorrectly reported as full
after the system percolates.

## Third-party code and publishing

The bundled `algs4.jar` is a third-party dependency and contains its own
`COPYING` file. Keep the JAR intact and review its included terms before
redistributing it. No license has been assigned here to the project source;
choose and add one only if you intend to grant reuse rights. Review the
dependency and your institution's project-evidence guidance before publishing.
