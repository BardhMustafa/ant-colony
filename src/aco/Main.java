package aco;

/**
 * Main class demonstrating the Ant Colony Optimization algorithm
 * for solving the Traveling Salesman Problem (TSP).
 * 
 * Sipas dokumentit: "Traveling Salesman Problem (TSP) kërkon gjetjen e rrugës 
 * më të shkurtër të mundshme që viziton çdo qytet vetëm një herë dhe kthehet 
 * në pikën fillestare."
 * 
 * @author Erjona Shala, Arbenita Kodraliu, Bardh Mustafa
 * Universiteti i Prishtinës "Hasan Prishtina"
 */
public class Main {
    
    public static void main(String[] args) {
        System.out.println();
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║          🐜 ANT COLONY OPTIMIZATION - TSP SOLVER 🐜          ║");
        System.out.println("║                                                              ║");
        System.out.println("║     Universiteti i Prishtinës \"Hasan Prishtina\"              ║");
        System.out.println("║     Erjona Shala, Arbenita Kodraliu, Bardh Mustafa           ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝");
        System.out.println();
        
        // ============ SHEMBULLI 1: 10 Points ============
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("SHEMBULLI 1: 10 Points (with 2-opt optimization)");
        System.out.println("═══════════════════════════════════════════════════════════════\n");
        
        runPointsExample();
        
        // ============ SHEMBULLI 2: Random Points ============
        System.out.println("\n\n");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("SHEMBULLI 2: 20 Random Points");
        System.out.println("═══════════════════════════════════════════════════════════════\n");
        
        runRandomExample(20);
        
        // ============ SHEMBULLI 3: Parameter Comparison ============
        System.out.println("\n\n");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("SHEMBULLI 3: Parameter Comparison (α, β, ρ)");
        System.out.println("═══════════════════════════════════════════════════════════════\n");
        
        runParameterComparison();
        
        // ============ SHEMBULLI 4: 2-opt vs No 2-opt ============
        System.out.println("\n\n");
        System.out.println("═══════════════════════════════════════════════════════════════");
        System.out.println("SHEMBULLI 4: Comparison - With 2-opt vs Without 2-opt");
        System.out.println("═══════════════════════════════════════════════════════════════\n");
        
        compare2OptEffect();
    }
    
    /**
     * Shembulli 1: TSP with 10 fixed points
     */
    private static void runPointsExample() {
        // Create 10 points in a structured layout
        City[] points = {
            new City(0, 20.0, 50.0, "A"),
            new City(1, 35.0, 80.0, "B"),
            new City(2, 55.0, 90.0, "C"),
            new City(3, 80.0, 75.0, "D"),
            new City(4, 90.0, 50.0, "E"),
            new City(5, 80.0, 25.0, "F"),
            new City(6, 55.0, 10.0, "G"),
            new City(7, 35.0, 20.0, "H"),
            new City(8, 50.0, 50.0, "I"),
            new City(9, 65.0, 55.0, "J")
        };
        
        System.out.println("Points in the problem:");
        for (City point : points) {
            System.out.println("  • " + point);
        }
        System.out.println();
        
        // Create and configure ACO with enhanced features
        AntColonyOptimization aco = new AntColonyOptimization();
        aco.setAlpha(1.0);           // Pheromone influence
        aco.setBeta(5.0);            // Distance influence
        aco.setEvaporationRate(0.5); // Evaporation rate
        aco.setNumberOfAnts(30);     // Number of ants
        aco.setMaxIterations(500);   // Number of iterations
        aco.setUse2Opt(true);        // Enable 2-opt local search
        aco.setElitistWeight(2.0);   // Elitist reinforcement
        
        // Run the algorithm
        aco.initialize(points);
        aco.solve();
        aco.printBestSolution();

        // Visualize the result using Swing
        java.util.List<City> cityList = java.util.Arrays.asList(points);
        java.util.List<Integer> bestTourList = new java.util.ArrayList<>();
        if (aco.getBestTour() != null) {
            for (int cityIdx : aco.getBestTour()) {
                bestTourList.add(cityIdx);
            }
            // Ensure the tour is closed (return to start)
            if (!bestTourList.isEmpty() && !bestTourList.get(0).equals(bestTourList.get(bestTourList.size() - 1))) {
                bestTourList.add(bestTourList.get(0));
            }
            ACOVisualizer.showWindow(cityList, bestTourList);
        }
    }
    
    /**
     * Shembulli 2: TSP with random points
     */
    private static void runRandomExample(int numberOfPoints) {
        java.util.Random random = new java.util.Random(42); // Seed for reproducibility
        
        // Create random points
        City[] cities = new City[numberOfPoints];
        for (int i = 0; i < numberOfPoints; i++) {
            double x = random.nextDouble() * 100;
            double y = random.nextDouble() * 100;
            cities[i] = new City(i, x, y, "P" + (i + 1));
        }
        
        System.out.println("Created " + numberOfPoints + " random points in a 100x100 space.\n");
        
        // Create and run ACO with 2-opt enabled
        AntColonyOptimization aco = new AntColonyOptimization();
        aco.setAlpha(1.0);
        aco.setBeta(5.0);
        aco.setEvaporationRate(0.5);
        aco.setNumberOfAnts(50);
        aco.setMaxIterations(1000);
        aco.setUse2Opt(true);
        
        aco.initialize(cities);
        aco.solve();
        
        System.out.println("\n" + aco.getBestTourAsString());
    }
    
    /**
     * Shembulli 3: Comparison with different parameters
     * 
     * Sipas dokumentit: "Vendosja e ndjeshme e parametrave: Zgjedhja e gabuar 
     * e parametrave si α, β, shkalla e avullimit të feromonit mund të çojë në 
     * performancë të dobët ose ngecje në minima lokale."
     */
    private static void runParameterComparison() {
        java.util.Random random = new java.util.Random(123);
        
        // Create same set of points for fair comparison
        int numberOfPoints = 15;
        City[] cities = new City[numberOfPoints];
        for (int i = 0; i < numberOfPoints; i++) {
            cities[i] = new City(i, random.nextDouble() * 100, 
                                    random.nextDouble() * 100, "P" + i);
        }
        
        // Configurations to test
        double[][] configs = {
            {0.5, 2.0, 0.3},  // α=0.5, β=2.0, ρ=0.3
            {1.0, 5.0, 0.5},  // α=1.0, β=5.0, ρ=0.5 (default)
            {2.0, 3.0, 0.7},  // α=2.0, β=3.0, ρ=0.7
            {1.0, 10.0, 0.5}, // α=1.0, β=10.0, ρ=0.5 (prefer short distances)
        };
        
        System.out.println("Comparison of different configurations (500 iterations, 30 ants, 2-opt enabled):\n");
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║   α      β      ρ     │  Best Tour Length   │  Time (ms)     ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        
        for (double[] config : configs) {
            double alpha = config[0];
            double beta = config[1];
            double rho = config[2];
            
            AntColonyOptimization aco = new AntColonyOptimization();
            aco.setAlpha(alpha);
            aco.setBeta(beta);
            aco.setEvaporationRate(rho);
            aco.setNumberOfAnts(30);
            aco.setMaxIterations(500);
            aco.setVerbose(false);
            aco.setUse2Opt(true);
            
            aco.initialize(cities);
            
            long startTime = System.currentTimeMillis();
            aco.solve();
            long endTime = System.currentTimeMillis();
            
            System.out.printf("║  %.1f    %.1f    %.1f   │      %8.2f        │    %5d       ║%n",
                              alpha, beta, rho, aco.getBestTourLength(), (endTime - startTime));
        }
        
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        
        System.out.println("\nInterpretation:");
        System.out.println("• High α: Ants follow high-pheromone paths more strongly");
        System.out.println("• High β: Ants prefer shorter distances");
        System.out.println("• High ρ: Pheromones evaporate faster, more exploration");
    }
    
    /**
     * Shembulli 4: Comparison of 2-opt optimization effect
     */
    private static void compare2OptEffect() {
        java.util.Random random = new java.util.Random(456);
        
        int numberOfPoints = 25;
        City[] cities = new City[numberOfPoints];
        for (int i = 0; i < numberOfPoints; i++) {
            cities[i] = new City(i, random.nextDouble() * 100, 
                                    random.nextDouble() * 100, "P" + i);
        }
        
        System.out.println("Comparing ACO with and without 2-opt local search (25 points):\n");
        System.out.println("╔═══════════════════════════════════════════════════════════════╗");
        System.out.println("║     Configuration      │  Best Tour Length   │  Time (ms)    ║");
        System.out.println("╠═══════════════════════════════════════════════════════════════╣");
        
        // Without 2-opt
        AntColonyOptimization acoNo2Opt = new AntColonyOptimization();
        acoNo2Opt.setNumberOfAnts(50);
        acoNo2Opt.setMaxIterations(500);
        acoNo2Opt.setVerbose(false);
        acoNo2Opt.setUse2Opt(false);
        acoNo2Opt.setRandomSeed(789);
        acoNo2Opt.initialize(cities);
        
        long start1 = System.currentTimeMillis();
        acoNo2Opt.solve();
        long end1 = System.currentTimeMillis();
        
        System.out.printf("║  Without 2-opt         │      %8.2f        │    %5d       ║%n",
                          acoNo2Opt.getBestTourLength(), (end1 - start1));
        
        // With 2-opt
        AntColonyOptimization acoWith2Opt = new AntColonyOptimization();
        acoWith2Opt.setNumberOfAnts(50);
        acoWith2Opt.setMaxIterations(500);
        acoWith2Opt.setVerbose(false);
        acoWith2Opt.setUse2Opt(true);
        acoWith2Opt.setRandomSeed(789);
        acoWith2Opt.initialize(cities);
        
        long start2 = System.currentTimeMillis();
        acoWith2Opt.solve();
        long end2 = System.currentTimeMillis();
        
        System.out.printf("║  With 2-opt            │      %8.2f        │    %5d       ║%n",
                          acoWith2Opt.getBestTourLength(), (end2 - start2));
        
        System.out.println("╚═══════════════════════════════════════════════════════════════╝");
        
        double improvement = ((acoNo2Opt.getBestTourLength() - acoWith2Opt.getBestTourLength()) 
                              / acoNo2Opt.getBestTourLength()) * 100;
        
        System.out.printf("\n2-opt improvement: %.2f%% shorter tour%n", improvement);
        System.out.println("\nNote: 2-opt takes more time but typically finds better solutions.");
    }
}
