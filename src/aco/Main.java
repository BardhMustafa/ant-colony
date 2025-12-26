package aco;

import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Main {
    
    public static void main(String[] args) {
        System.out.println("\n--- ANT COLONY OPTIMIZATION ---\n");
        
        System.out.println("SHEMBULLI 1: 10 Pika (me 2-opt)");
        runPointsExample();
        
        System.out.println("\n\nSHEMBULLI 2: 20 Pika Random");
        runRandomExample(20);
        
        System.out.println("\n\nSHEMBULLI 3: Krahasimi i Parametrave");
        runParameterComparison();
        
        System.out.println("\n\nSHEMBULLI 4: Krahasimi 2-opt");
        compare2Effect();
    }
    
    private static void runPointsExample() {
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
        
        AntColonyOptimization aco = new AntColonyOptimization();
        aco.setAlpha(1.0);
        aco.setBeta(5.0);
        aco.setEvaporationRate(0.5);
        aco.setNumberOfAnts(30);
        aco.setMaxIterations(500);
        aco.setUse2Opt(true);
        aco.setElitistWeight(2.0);
        
        aco.initialize(points);
        aco.solve();
        aco.printBestSolution();

        List<City> cityList = Arrays.asList(points);
        List<Integer> bestTourList = new ArrayList<>();
        if (aco.getBestTour() != null) {
            for (int cityIdx : aco.getBestTour()) {
                bestTourList.add(cityIdx);
            }
            if (!bestTourList.isEmpty() && !bestTourList.get(0).equals(bestTourList.get(bestTourList.size() - 1))) {
                bestTourList.add(bestTourList.get(0));
            }
            ACOVisualizer.showWindow(cityList, bestTourList);
        }
    }
    
    private static void runRandomExample(int numberOfPoints) {
        Random random = new Random(42);
        City[] cities = new City[numberOfPoints];
        for (int i = 0; i < numberOfPoints; i++) {
            cities[i] = new City(i, random.nextDouble() * 100, random.nextDouble() * 100, "P" + (i + 1));
        }
        
        AntColonyOptimization aco = new AntColonyOptimization();
        aco.setUse2Opt(true);
        aco.initialize(cities);
        aco.solve();
        System.out.println("\nZgjidhja më e mire: " + aco.getBestTourAsString());
    }
    
    private static void runParameterComparison() {
        Random random = new Random(123);
        int numberOfPoints = 15;
        City[] cities = new City[numberOfPoints];
        for (int i = 0; i < numberOfPoints; i++) {
            cities[i] = new City(i, random.nextDouble() * 100, random.nextDouble() * 100, "P" + i);
        }
        
        double[][] configs = {
            {0.5, 2.0, 0.3},
            {1.0, 5.0, 0.5},
            {2.0, 3.0, 0.7},
            {1.0, 10.0, 0.5},
        };
        
        System.out.println("Config | Gjatësia | Koha (ms)");
        for (double[] config : configs) {
            AntColonyOptimization aco = new AntColonyOptimization();
            aco.setAlpha(config[0]);
            aco.setBeta(config[1]);
            aco.setEvaporationRate(config[2]);
            aco.setVerbose(false);
            aco.setUse2Opt(true);
            aco.initialize(cities);
            
            long start = System.currentTimeMillis();
            aco.solve();
            long end = System.currentTimeMillis();
            
            System.out.printf("%.1f, %.1f, %.1f | %.2f | %d%n", config[0], config[1], config[2], aco.getBestTourLength(), (end - start));
        }
    }
    
    private static void compare2Effect() {
        Random random = new Random(456);
        int n = 25;
        City[] cities = new City[n];
        for (int i = 0; i < n; i++) {
            cities[i] = new City(i, random.nextDouble() * 100, random.nextDouble() * 100, "P" + i);
        }
        
        AntColonyOptimization aco1 = new AntColonyOptimization();
        aco1.setVerbose(false);
        aco1.setUse2Opt(false);
        aco1.setRandomSeed(789);
        aco1.initialize(cities);
        long s1 = System.currentTimeMillis();
        aco1.solve();
        long e1 = System.currentTimeMillis();
        
        AntColonyOptimization aco2 = new AntColonyOptimization();
        aco2.setVerbose(false);
        aco2.setUse2Opt(true);
        aco2.setRandomSeed(789);
        aco2.initialize(cities);
        long s2 = System.currentTimeMillis();
        aco2.solve();
        long e2 = System.currentTimeMillis();
        
        System.out.printf("Pa 2-opt: %.2f (%d ms)%n", aco1.getBestTourLength(), (e1 - s1));
        System.out.printf("Me 2-opt: %.2f (%d ms)%n", aco2.getBestTourLength(), (e2 - s2));
    }
}
