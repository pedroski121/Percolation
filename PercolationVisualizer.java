import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.concurrent.ThreadLocalRandom;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

public class PercolationVisualizer {
    private static final Color BLOCKED_COLOR = new Color(226, 232, 240);
    private static final Color OPEN_COLOR = new Color(242, 174, 76);
    private static final Color FULL_COLOR = new Color(31, 139, 151);

    private final JSpinner gridSize = new JSpinner(new SpinnerNumberModel(30, 1, 80, 1));
    private final JButton runButton = new JButton("Start");
    private final JButton stepButton = new JButton("Step");
    private final JLabel statusLabel = new JLabel();
    private final GridPanel gridPanel = new GridPanel();
    private final Timer timer = new Timer(45, event -> openNextSite());

    private Percolation percolation;
    private int[] siteOrder;
    private int nextSite;

    private PercolationVisualizer() {
        JFrame frame = new JFrame("Percolation Visualizer");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel content = new JPanel(new BorderLayout(12, 12));
        content.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        controls.add(new JLabel("Grid size:"));
        controls.add(gridSize);
        controls.add(runButton);
        controls.add(stepButton);
        JButton resetButton = new JButton("Reset");
        controls.add(resetButton);
        content.add(controls, BorderLayout.NORTH);

        JPanel footer = new JPanel(new BorderLayout(8, 8));
        footer.add(createLegend(), BorderLayout.NORTH);
        footer.add(statusLabel, BorderLayout.SOUTH);
        content.add(gridPanel, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);

        gridSize.addChangeListener(event -> resetSimulation());
        runButton.addActionListener(event -> toggleRun());
        stepButton.addActionListener(event -> {
            timer.stop();
            runButton.setText("Start");
            openNextSite();
        });
        resetButton.addActionListener(event -> resetSimulation());

        resetSimulation();
        frame.setContentPane(content);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
    }

    private static JPanel createLegend() {
        JPanel legend = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        legend.add(createLegendItem(BLOCKED_COLOR, "Blocked"));
        legend.add(createLegendItem(OPEN_COLOR, "Open"));
        legend.add(createLegendItem(FULL_COLOR, "Full (connected to top)"));
        return legend;
    }

    private static JPanel createLegendItem(Color color, String label) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        JPanel swatch = new JPanel();
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(14, 14));
        swatch.setBorder(BorderFactory.createLineBorder(new Color(150, 158, 168)));
        item.add(swatch);
        item.add(new JLabel(label));
        return item;
    }

    private void resetSimulation() {
        timer.stop();
        int size = (int) gridSize.getValue();
        percolation = new Percolation(size);
        siteOrder = new int[size * size];
        for (int i = 0; i < siteOrder.length; i++) {
            siteOrder[i] = i;
        }
        shuffle(siteOrder);
        nextSite = 0;
        runButton.setText("Start");
        runButton.setEnabled(true);
        stepButton.setEnabled(true);
        gridPanel.setGrid(percolation, size);
        updateStatus("Ready");
    }

    private static void shuffle(int[] values) {
        for (int i = values.length - 1; i > 0; i--) {
            int j = ThreadLocalRandom.current().nextInt(i + 1);
            int value = values[i];
            values[i] = values[j];
            values[j] = value;
        }
    }

    private void toggleRun() {
        if (timer.isRunning()) {
            timer.stop();
            runButton.setText("Start");
            updateStatus("Paused");
        } else if (nextSite < siteOrder.length && !percolation.percolates()) {
            timer.start();
            runButton.setText("Pause");
            updateStatus("Opening sites");
        }
    }

    private void openNextSite() {
        if (nextSite >= siteOrder.length || percolation.percolates()) {
            finishSimulation();
            return;
        }

        int site = siteOrder[nextSite++];
        int size = (int) gridSize.getValue();
        percolation.open((site / size) + 1, (site % size) + 1);
        gridPanel.repaint();

        if (percolation.percolates()) {
            finishSimulation();
        } else {
            updateStatus(timer.isRunning() ? "Opening sites" : "Paused");
        }
    }

    private void finishSimulation() {
        timer.stop();
        runButton.setText("Complete");
        runButton.setEnabled(false);
        stepButton.setEnabled(false);
        double threshold = (double) percolation.numberOfOpenSites() / siteOrder.length;
        updateStatus(String.format("Percolated at %.1f%% open sites (%d / %d)",
                threshold * 100, percolation.numberOfOpenSites(), siteOrder.length));
    }

    private void updateStatus(String state) {
        statusLabel.setText(String.format("%s | %d / %d open sites",
                state, percolation.numberOfOpenSites(), siteOrder.length));
    }

    private static final class GridPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private transient Percolation percolation;
        private int size;

        private GridPanel() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(580, 580));
        }

        private void setGrid(Percolation percolation, int size) {
            this.percolation = percolation;
            this.size = size;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            if (percolation == null) {
                return;
            }

            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int gridWidth = Math.max(1, Math.min(getWidth(), getHeight()) - 24);
            int left = (getWidth() - gridWidth) / 2;
            int top = (getHeight() - gridWidth) / 2;

            for (int row = 0; row < size; row++) {
                int y1 = top + (row * gridWidth / size);
                int y2 = top + ((row + 1) * gridWidth / size);
                for (int col = 0; col < size; col++) {
                    int x1 = left + (col * gridWidth / size);
                    int x2 = left + ((col + 1) * gridWidth / size);
                    Color color = BLOCKED_COLOR;
                    if (percolation.isOpen(row + 1, col + 1)) {
                        color = percolation.isFull(row + 1, col + 1) ? FULL_COLOR : OPEN_COLOR;
                    }
                    g.setColor(color);
                    g.fillRect(x1 + 1, y1 + 1, Math.max(1, x2 - x1 - 2), Math.max(1, y2 - y1 - 2));
                }
            }

            g.setColor(new Color(90, 102, 116));
            g.setStroke(new BasicStroke(1.2f));
            g.drawRect(left, top, gridWidth, gridWidth);
            g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PercolationVisualizer::new);
    }
}
