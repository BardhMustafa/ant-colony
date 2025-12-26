package aco;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Simple Swing visualizer for Ant Colony Optimization results.
 * Draws cities as circles and the best path as lines.
 */
public class ACOVisualizer extends JFrame {
    private final List<City> cities;
    private List<Integer> bestTour;
    private JButton runButton;
    private JCheckBox randomSeedBox;
    private JTextField alphaField, betaField, evapField, antsField, iterField, seedField;
    private JLabel infoLabel, paramsLabel;
    private double bestTourLength = -1;
    private String bestTourString = "";
    private long lastRunTimeMs = 0;
    private int randomSeed = 42;

    public ACOVisualizer(List<City> cities, List<Integer> bestTour) {
        this.cities = cities;
        this.bestTour = bestTour;
        setTitle("Ant Colony Optimization Visualizer");
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Parameter input fields
        alphaField = new JTextField("1.0", 4);
        betaField = new JTextField("5.0", 4);
        evapField = new JTextField("0.5", 4);
        antsField = new JTextField("30", 4);
        iterField = new JTextField("500", 5);
        seedField = new JTextField("42", 5);

        // Add random seed checkbox
        randomSeedBox = new JCheckBox("Random Seed");
        randomSeedBox.setSelected(false);

        // Add Run button
        runButton = new JButton("Run ACO");
        runButton.addActionListener(e -> runACO());

        setLayout(new BorderLayout());
        JPanel topPanel = new JPanel();
        topPanel.add(new JLabel("α:"));
        topPanel.add(alphaField);
        topPanel.add(new JLabel("β:"));
        topPanel.add(betaField);
        topPanel.add(new JLabel("ρ:"));
        topPanel.add(evapField);
        topPanel.add(new JLabel("Ants:"));
        topPanel.add(antsField);
        topPanel.add(new JLabel("Iter:"));
        topPanel.add(iterField);
        topPanel.add(new JLabel("Seed:"));
        topPanel.add(seedField);
        topPanel.add(randomSeedBox);
        topPanel.add(runButton);
        add(topPanel, BorderLayout.NORTH);

        // Parameters label (shows all algorithm info)
        paramsLabel = new JLabel(" ");
        add(paramsLabel, BorderLayout.WEST);

        // Info label
        infoLabel = new JLabel(" ");
        add(infoLabel, BorderLayout.SOUTH);
    }

    @Override
    public void paint(Graphics g) {
        super.paint(g);
        if (cities == null || bestTour == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setStroke(new BasicStroke(2));
        int margin = 80;
        int w = getWidth() - 2 * margin;
        int h = getHeight() - 2 * margin;
        int n = cities.size();
        // Arrange points in a circle
        int cx = getWidth() / 2;
        int cy = getHeight() / 2;
        int radius = Math.min(w, h) / 2 - 40;
        Point[] points = new Point[n];
        for (int i = 0; i < n; i++) {
            double angle = 2 * Math.PI * i / n;
            int x = cx + (int) (radius * Math.cos(angle));
            int y = cy + (int) (radius * Math.sin(angle));
            points[i] = new Point(x, y);
        }
        // Draw points as A, B, C, ...
        for (int i = 0; i < n; i++) {
            g2.setColor(Color.RED);
            g2.fillOval(points[i].x - 8, points[i].y - 8, 16, 16);
            g2.setColor(Color.BLACK);
            String label = String.valueOf((char) ('A' + i));
            g2.drawString(label, points[i].x + 10, points[i].y - 10);
        }
        // Draw best path with arrows
        g2.setColor(Color.BLUE);
        if (bestTour != null) {
            for (int i = 0; i < bestTour.size() - 1; i++) {
                int idx1 = bestTour.get(i);
                int idx2 = bestTour.get(i + 1);
                Point p1 = points[idx1];
                Point p2 = points[idx2];
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                drawArrow(g2, p1.x, p1.y, p2.x, p2.y);
            }
        }
    }

    // Draw an arrow from (x1, y1) to (x2, y2)
    private void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2) {
        double dx = x2 - x1, dy = y2 - y1;
        double angle = Math.atan2(dy, dx);
        int len = 16;
        int arrowX = x2 - (int) (len * Math.cos(angle));
        int arrowY = y2 - (int) (len * Math.sin(angle));
        int wing = 7;
        double wingAngle = Math.PI / 7;
        int xA = arrowX + (int) (wing * Math.cos(angle + wingAngle));
        int yA = arrowY + (int) (wing * Math.sin(angle + wingAngle));
        int xB = arrowX + (int) (wing * Math.cos(angle - wingAngle));
        int yB = arrowY + (int) (wing * Math.sin(angle - wingAngle));
        g2.drawLine(x2, y2, xA, yA);
        g2.drawLine(x2, y2, xB, yB);
    }

    // Run the ACO algorithm and update the visualization
    private void runACO() {
        double alpha = parseDoubleField(alphaField, 1.0);
        double beta = parseDoubleField(betaField, 5.0);
        double evap = parseDoubleField(evapField, 0.5);
        int ants = parseIntField(antsField, 30);
        int iters = parseIntField(iterField, 500);
        int seed = parseIntField(seedField, 42);
        randomSeed = seed;

        AntColonyOptimization aco = new AntColonyOptimization();
        aco.setAlpha(alpha);
        aco.setBeta(beta);
        aco.setEvaporationRate(evap);
        aco.setNumberOfAnts(ants);
        aco.setMaxIterations(iters);
        if (!randomSeedBox.isSelected()) {
            aco.setRandomSeed(seed);
        } // else: do not set the seed, use truly random
        aco.initialize(cities.toArray(new City[0]));
        long start = System.currentTimeMillis();
        aco.solve();
        long end = System.currentTimeMillis();
        lastRunTimeMs = end - start;
        bestTour = new java.util.ArrayList<>();
        if (aco.getBestTour() != null) {
            for (int cityIdx : aco.getBestTour()) {
                bestTour.add(cityIdx);
            }
            // Ensure the tour is closed (return to start)
            if (!bestTour.isEmpty() && !bestTour.get(0).equals(bestTour.get(bestTour.size() - 1))) {
                bestTour.add(bestTour.get(0));
            }
        }
        bestTourLength = aco.getBestTourLength();
        bestTourString = aco.getBestTourAsString();
        updateInfoLabel();
        updateParamsLabel(alpha, beta, evap, ants, iters, seed);
        repaint();
    }

    private void updateParamsLabel(double alpha, double beta, double evap, int ants, int iters, int seed) {
        paramsLabel.setText(String.format("α: %.2f | β: %.2f | ρ: %.2f | Ants: %d | Iter: %d | Seed: %d", alpha, beta, evap, ants, iters, seed));
    }

    private void updateInfoLabel() {
        // Convert bestTour indices to point labels (A, B, C, ...)
        StringBuilder tourLabel = new StringBuilder();
        if (bestTour != null && !bestTour.isEmpty()) {
            for (int i = 0; i < bestTour.size(); i++) {
                tourLabel.append((char)('A' + bestTour.get(i)));
                if (i < bestTour.size() - 1) tourLabel.append(" → ");
            }
        }
        infoLabel.setText(String.format("Best length: %.2f | Time: %d ms | Tour: %s", bestTourLength, lastRunTimeMs, tourLabel.toString()));
    }

    private double parseDoubleField(JTextField field, double defaultValue) {
        try { return Double.parseDouble(field.getText()); } catch (Exception e) { return defaultValue; }
    }
    private int parseIntField(JTextField field, int defaultValue) {
        try { return Integer.parseInt(field.getText()); } catch (Exception e) { return defaultValue; }
    }

    public static void showWindow(List<City> cities, List<Integer> bestTour) {
        SwingUtilities.invokeLater(() -> {
            ACOVisualizer vis = new ACOVisualizer(cities, bestTour);
            vis.setVisible(true);
        });
    }
}
