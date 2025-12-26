package aco;

import java.util.Random;

public class AntColonyOptimization {

    private int currentIteration = 0;
    private int totalIterations = 0;
    private boolean initializedForAnimation = false;

    public void prepareAnimation(int iterations) {
        if (cities == null) throw new IllegalStateException("Duhet të thirret initialize() para prepareAnimation()!");
        this.totalIterations = iterations;
        this.currentIteration = 0;
        this.bestTour = null;
        this.bestTourLength = Double.MAX_VALUE;
        initializedForAnimation = true;
    }

    public boolean nextIteration() {
        if (!initializedForAnimation) throw new IllegalStateException("Duhet të thirret prepareAnimation() para nextIteration()!");
        if (currentIteration >= totalIterations) return false;
        currentIteration++;
        initializeAnts();
        constructSolutions();
        evaluateSolutions();
        evaporatePheromones();
        updatePheromones();
        return currentIteration < totalIterations;
    }

    public int getCurrentIteration() {
        return currentIteration;
    }

    public void setRandomSeed(int seed) {
        this.random = new Random(seed);
    }
    
    private double alpha;
    private double beta;
    private double evaporationRate;
    private double Q;
    private double initialPheromone;
    private int numberOfAnts;
    private int maxIterations;
    
    private double minPheromone = 0.0001;
    private double maxPheromone = 10.0;
    private double elitistWeight = 2.0;
    private boolean use2Opt = true;
    
    private City[] cities;
    private double[][] distances;
    private double[][] pheromones;
    private Ant[] ants;
    private int numberOfCities;
    
    private int[] bestTour;
    private double bestTourLength;
    
    private Random random;
    private boolean verbose;
    
    public AntColonyOptimization() {
        this.alpha = 1.0;
        this.beta = 5.0;
        this.evaporationRate = 0.5;
        this.Q = 500;
        this.initialPheromone = 1.0;
        this.numberOfAnts = 50;
        this.maxIterations = 1000;
        this.random = new Random();
        this.verbose = true;
    }
    
    public AntColonyOptimization(double alpha, double beta, double evaporationRate,
                                  double Q, int numberOfAnts, int maxIterations) {
        this.alpha = alpha;
        this.beta = beta;
        this.evaporationRate = evaporationRate;
        this.Q = Q;
        this.initialPheromone = 1.0;
        this.numberOfAnts = numberOfAnts;
        this.maxIterations = maxIterations;
        this.random = new Random();
        this.verbose = true;
    }
    
    public void initialize(City[] cities) {
        this.cities = cities;
        this.numberOfCities = cities.length;
        
        this.distances = new double[numberOfCities][numberOfCities];
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                if (i != j) {
                    distances[i][j] = cities[i].distanceTo(cities[j]);
                } else {
                    distances[i][j] = 0;
                }
            }
        }
        
        this.pheromones = new double[numberOfCities][numberOfCities];
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                pheromones[i][j] = initialPheromone;
            }
        }
        
        this.bestTour = null;
        this.bestTourLength = Double.MAX_VALUE;
        
        if (verbose) {
            System.out.println("--- INICIALIZIMI ---");
            System.out.printf("Pika: %d, Milingona: %d, Iteracione: %d%n", numberOfCities, numberOfAnts, maxIterations);
            System.out.println();
        }
    }
    
    private void initializeAnts() {
        ants = new Ant[numberOfAnts];
        for (int i = 0; i < numberOfAnts; i++) {
            int startCity = random.nextInt(numberOfCities);
            ants[i] = new Ant(startCity, random);
        }
    }
    
    private void constructSolutions() {
        for (Ant ant : ants) {
            while (!ant.hasVisitedAllCities(numberOfCities)) {
                int nextCity = ant.selectNextCity(pheromones, distances, 
                                                   alpha, beta, numberOfCities);
                if (nextCity != -1) {
                    ant.moveToCity(nextCity, distances);
                }
            }
            ant.completeTour(distances);
        }
    }
    
    private void evaluateSolutions() {
        for (Ant ant : ants) {
            if (use2Opt) {
                apply2OptToAnt(ant);
            }
            double tourLength = ant.getTourLength();
            if (tourLength < bestTourLength) {
                bestTourLength = tourLength;
                bestTour = ant.getTour().stream().mapToInt(Integer::intValue).toArray();
            }
        }
    }
    
    private void apply2OptToAnt(Ant ant) {
        java.util.List<Integer> tour = ant.getMutableTour();
        int n = tour.size() - 1; 
        
        if (n < 4) return;
        
        boolean improved = true;
        int maxIterations = 100;
        int iterations = 0;
        
        while (improved && iterations < maxIterations) {
            improved = false;
            iterations++;
            
            for (int i = 0; i < n - 2; i++) {
                for (int j = i + 2; j < n; j++) {
                    if (j == i + 1) continue;
                    
                    int city1 = tour.get(i);
                    int city2 = tour.get(i + 1);
                    int city3 = tour.get(j);
                    int city4 = tour.get((j + 1) % n);
                    
                    double currentDist = distances[city1][city2] + distances[city3][city4];
                    double newDist = distances[city1][city3] + distances[city2][city4];
                    
                    if (newDist < currentDist - 0.0001) {
                        reverse2OptSegment(tour, i + 1, j);
                        improved = true;
                    }
                }
            }
        }
        ant.recalculateTourLength(distances);
    }
    
    private void reverse2OptSegment(java.util.List<Integer> tour, int start, int end) {
        while (start < end) {
            int temp = tour.get(start);
            tour.set(start, tour.get(end));
            tour.set(end, temp);
            start++;
            end--;
        }
    }
    
    private void evaporatePheromones() {
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                pheromones[i][j] *= (1 - evaporationRate);
                if (pheromones[i][j] < minPheromone) {
                    pheromones[i][j] = minPheromone;
                } else if (pheromones[i][j] > maxPheromone) {
                    pheromones[i][j] = maxPheromone;
                }
            }
        }
    }
    
    private void updatePheromones() {
        for (Ant ant : ants) {
            double contribution = Q / ant.getTourLength();
            java.util.List<Integer> tour = ant.getTour();
            for (int i = 0; i < tour.size() - 1; i++) {
                int from = tour.get(i);
                int to = tour.get(i + 1);
                pheromones[from][to] += contribution;
                pheromones[to][from] += contribution;
            }
        }
        
        if (bestTour != null && elitistWeight > 0) {
            double elitistContribution = elitistWeight * (Q / bestTourLength);
            for (int i = 0; i < bestTour.length - 1; i++) {
                int from = bestTour[i];
                int to = bestTour[i + 1];
                pheromones[from][to] += elitistContribution;
                pheromones[to][from] += elitistContribution;
            }
            pheromones[bestTour[bestTour.length - 1]][bestTour[0]] += elitistContribution;
            pheromones[bestTour[0]][bestTour[bestTour.length - 1]] += elitistContribution;
        }
        
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                if (pheromones[i][j] > maxPheromone) {
                    pheromones[i][j] = maxPheromone;
                }
            }
        }
    }
    
    public void solve() {
        if (cities == null) {
            throw new IllegalStateException("Duhet të thirret initialize() para solve()!");
        }
        
        if (verbose) {
            System.out.println("Ant Colony Optimization filloi...");
        }
        
        long startTime = System.currentTimeMillis();
        
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            initializeAnts();
            constructSolutions();
            evaluateSolutions();
            evaporatePheromones();
            updatePheromones();
            
            if (verbose && (iteration % 100 == 0 || iteration == 1)) {
                System.out.printf("Iteracioni %d: Rruga = %.2f%n", iteration, bestTourLength);
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        if (verbose) {
            System.out.println("\n--- REZULTATET ---");
            System.out.printf("Gjatësia: %.2f%nKoha: %d ms%n", bestTourLength, (endTime - startTime));
        }
    }
    
    public int[] getBestTour() {
        return bestTour != null ? bestTour.clone() : null;
    }
    
    public double getBestTourLength() {
        return bestTourLength;
    }
    
    public String getBestTourAsString() {
        if (bestTour == null) return "Nuk ka zgjidhje!";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bestTour.length; i++) {
            sb.append(cities[bestTour[i]].getName());
            if (i < bestTour.length - 1) sb.append(" -> ");
        }
        return sb.toString();
    }
    
    public void printBestSolution() {
        if (bestTour == null) {
            System.out.println("Nuk ka zgjidhje!");
            return;
        }
        System.out.println("\nRruga:");
        for (int i = 0; i < bestTour.length; i++) {
            City city = cities[bestTour[i]];
            System.out.printf("%d. %s%n", i + 1, city);
            if (i < bestTour.length - 1) {
                double dist = distances[bestTour[i]][bestTour[i + 1]];
                System.out.printf("   (dist: %.2f)%n", dist);
            }
        }
        System.out.printf("%nGjatësia totale: %.2f%n", bestTourLength);
    }
    
    public void setAlpha(double alpha) { this.alpha = alpha; }
    public void setBeta(double beta) { this.beta = beta; }
    public void setEvaporationRate(double evaporationRate) { this.evaporationRate = evaporationRate; }
    public void setQ(double Q) { this.Q = Q; }
    public void setNumberOfAnts(int numberOfAnts) { this.numberOfAnts = numberOfAnts; }
    public void setMaxIterations(int maxIterations) { this.maxIterations = maxIterations; }
    public void setVerbose(boolean verbose) { this.verbose = verbose; }
    public void setInitialPheromone(double initialPheromone) { this.initialPheromone = initialPheromone; }
    public double[][] getPheromones() { return pheromones; }
    public double[][] getDistances() { return distances; }
    public void setMinPheromone(double minPheromone) { this.minPheromone = minPheromone; }
    public void setMaxPheromone(double maxPheromone) { this.maxPheromone = maxPheromone; }
    public void setElitistWeight(double elitistWeight) { this.elitistWeight = elitistWeight; }
    public void setUse2Opt(boolean use2Opt) { this.use2Opt = use2Opt; }
    public boolean isUse2Opt() { return use2Opt; }
}
