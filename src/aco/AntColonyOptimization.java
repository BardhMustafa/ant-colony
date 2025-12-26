package aco;

import java.util.Random;

/**
 * Implementation of the Ant Colony Optimization (ACO) algorithm for the 
 * Traveling Salesman Problem (TSP).
 * 
 * Based on: Dorigo, M., Maniezzo, V., & Colorni, A. (1996). Ant System.
 * 
 * Sipas dokumentit: "Ant Colony Optimization (ACO) e ka origjinën në punimin 
 * themelor 'Ant System' ku autorët prezantuan për herë të parë një qasje të re 
 * metaheuristike të frymëzuar nga sjellja kolektive e milingonave reale gjatë 
 * kërkimit të ushqimit."
 * 
 * @author Erjona Shala, Arbenita Kodraliu, Bardh Mustafa
 * Universiteti i Prishtinës "Hasan Prishtina"
 */
public class AntColonyOptimization {
            // Animation support fields
            private int currentIteration = 0;
            private int totalIterations = 0;
            private boolean initializedForAnimation = false;
            /**
             * Prepares the algorithm for step-by-step animation.
             */
            public void prepareAnimation(int iterations) {
                if (cities == null) throw new IllegalStateException("Duhet të thirret initialize() para prepareAnimation()!");
                this.totalIterations = iterations;
                this.currentIteration = 0;
                this.bestTour = null;
                this.bestTourLength = Double.MAX_VALUE;
                initializedForAnimation = true;
            }

            /**
             * Runs the next iteration of the algorithm for animation.
             * Returns true if more iterations remain, false if finished.
             */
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

            /**
             * Returns the current iteration number (for animation).
             */
            public int getCurrentIteration() {
                return currentIteration;
            }
        /**
         * Sets the random seed for reproducible results.
         */
        public void setRandomSeed(int seed) {
            this.random = new Random(seed);
        }
    
    // ================== PARAMETRAT E ALGORITMIT ==================
    
    /**
     * α (alpha): Pesha e ndikimit të feromonit në vendimmarrje
     * Vlera më e lartë = milingonat ndjekin më shumë rrugët me feromon të lartë
     */
    private double alpha;
    
    /**
     * β (beta): Pesha e informacionit heuristik (distanca)
     * Vlera më e lartë = milingonat preferojnë rrugë më të shkurtra
     */
    private double beta;
    
    /**
     * ρ (rho): Shkalla e avullimit të feromonit (0-1)
     * "Feromonet nuk janë të përhershme; ato avullohen me kalimin e kohës"
     */
    private double evaporationRate;
    
    /**
     * Q: Konstanta për llogaritjen e feromonit të depozituar
     */
    private double Q;
    
    /**
     * Vlera fillestare e feromonit në të gjitha rrugët
     */
    private double initialPheromone;
    
    /**
     * Numri i milingonave në koloni
     */
    private int numberOfAnts;
    
    /**
     * Numri maksimal i iteracioneve
     */
    private int maxIterations;
    
    // ================== MAX-MIN ANT SYSTEM PARAMETERS ==================
    
    /**
     * Minimum pheromone level to prevent stagnation
     */
    private double minPheromone = 0.0001;
    
    /**
     * Maximum pheromone level to prevent early convergence
     */
    private double maxPheromone = 10.0;
    
    /**
     * Elitist weight: how much extra pheromone the best ant deposits
     */
    private double elitistWeight = 2.0;
    
    /**
     * Whether to use 2-opt local search optimization
     */
    private boolean use2Opt = true;
    
    // ================== STRUKTURAT E TË DHËNAVE ==================
    
    private City[] cities;
    private double[][] distances;      // Matrica e distancave
    private double[][] pheromones;     // Matrica e feromoneve
    private Ant[] ants;
    private int numberOfCities;
    
    // Zgjidhja më e mirë e gjetur
    private int[] bestTour;
    private double bestTourLength;
    
    private Random random;
    private boolean verbose;
    
    /**
     * Creates an ACO solver with default parameters.
     * 
     * Default values based on common literature recommendations.
     */
    public AntColonyOptimization() {
        // Parametrat default
        this.alpha = 1.0;           // Ndikimi i feromonit
        this.beta = 5.0;            // Ndikimi i distancës
        this.evaporationRate = 0.5; // Shkalla e avullimit
        this.Q = 500;               // Konstanta e feromonit
        this.initialPheromone = 1.0;
        this.numberOfAnts = 50;
        this.maxIterations = 1000;
        this.random = new Random();
        this.verbose = true;
    }
    
    /**
     * Creates an ACO solver with custom parameters.
     */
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
    
    /**
     * HAPI 1: Inicializimi i parametrave dhe feromoneve
     * 
     * "Në këtë hap përcaktohen parametrat kryesorë të algoritmit dhe 
     * inicializohet matrica e feromoneve për të gjitha lidhjet e grafit 
     * me një vlerë fillestare."
     */
    public void initialize(City[] cities) {
        this.cities = cities;
        this.numberOfCities = cities.length;
        
        // Inicializimi i matricës së distancave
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
        
        // Inicializimi i matricës së feromoneve me vlerë fillestare
        this.pheromones = new double[numberOfCities][numberOfCities];
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                pheromones[i][j] = initialPheromone;
            }
        }
        
        // Inicializimi i zgjidhjes më të mirë
        this.bestTour = null;
        this.bestTourLength = Double.MAX_VALUE;
        
        if (verbose) {
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║         ANT COLONY OPTIMIZATION - INICIALIZIMI              ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.printf("║ Numri i qyteteve:        %-36d ║%n", numberOfCities);
            System.out.printf("║ Numri i milingonave:     %-36d ║%n", numberOfAnts);
            System.out.printf("║ Iteracionet maksimale:   %-36d ║%n", maxIterations);
            System.out.printf("║ Alpha (α):               %-36.2f ║%n", alpha);
            System.out.printf("║ Beta (β):                %-36.2f ║%n", beta);
            System.out.printf("║ Shkalla e avullimit (ρ): %-36.2f ║%n", evaporationRate);
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
            System.out.println();
        }
    }
    
    /**
     * HAPI 2: Vendosja e milingonave në nyjet fillestare
     * 
     * "Pas inicializimit, krijohen objektet që përfaqësojnë milingonat dhe 
     * secila prej tyre vendoset në një nyje fillestare të grafit."
     */
    private void initializeAnts() {
        ants = new Ant[numberOfAnts];
        for (int i = 0; i < numberOfAnts; i++) {
            // Vendosja e çdo milingone në një nyje të rastësishme
            int startCity = random.nextInt(numberOfCities);
            ants[i] = new Ant(startCity, random);
        }
    }
    
    /**
     * HAPI 3: Ndërtimi i zgjidhjes
     * 
     * "Ky është hapi kryesor i algoritmit, ku secila milingonë ndërton 
     * gradualisht një zgjidhje duke lëvizur nga një nyje në tjetrën."
     */
    private void constructSolutions() {
        for (Ant ant : ants) {
            // Ndërtimi i rrugës derisa të vizitohen të gjitha qytetet
            while (!ant.hasVisitedAllCities(numberOfCities)) {
                int nextCity = ant.selectNextCity(pheromones, distances, 
                                                   alpha, beta, numberOfCities);
                if (nextCity != -1) {
                    ant.moveToCity(nextCity, distances);
                }
            }
            // Mbyllja e turit duke u kthyer në qytetin fillestar
            ant.completeTour(distances);
        }
    }
    
    /**
     * HAPI 4: Vlerësimi i zgjidhjeve (with optional 2-opt local search)
     * 
     * "Pasi të gjitha milingonat përfundojnë ndërtimin e rrugëve të tyre, 
     * zgjidhjet e krijuara vlerësohen sipas funksionit objektiv."
     */
    private void evaluateSolutions() {
        for (Ant ant : ants) {
            // Apply 2-opt local search if enabled
            if (use2Opt) {
                apply2OptToAnt(ant);
            }
            
            double tourLength = ant.getTourLength();
            
            // Përditësimi i zgjidhjes më të mirë globale
            if (tourLength < bestTourLength) {
                bestTourLength = tourLength;
                bestTour = ant.getTour().stream().mapToInt(Integer::intValue).toArray();
            }
        }
    }
    
    /**
     * 2-opt Local Search Optimization
     * 
     * Improves a tour by iteratively reversing segments to eliminate crossing edges.
     * This is a classic local search technique for TSP that can significantly
     * improve solution quality.
     */
    private void apply2OptToAnt(Ant ant) {
        java.util.List<Integer> tour = ant.getMutableTour();
        int n = tour.size() - 1; // Exclude the return to start
        
        if (n < 4) return; // Need at least 4 cities for 2-opt
        
        boolean improved = true;
        int maxIterations = 100; // Limit iterations to prevent infinite loops
        int iterations = 0;
        
        while (improved && iterations < maxIterations) {
            improved = false;
            iterations++;
            
            for (int i = 0; i < n - 2; i++) {
                for (int j = i + 2; j < n; j++) {
                    // Skip adjacent edges
                    if (j == i + 1) continue;
                    
                    // Calculate current distance
                    int city1 = tour.get(i);
                    int city2 = tour.get(i + 1);
                    int city3 = tour.get(j);
                    int city4 = tour.get((j + 1) % n);
                    
                    double currentDist = distances[city1][city2] + distances[city3][city4];
                    double newDist = distances[city1][city3] + distances[city2][city4];
                    
                    // If swapping edges improves the tour
                    if (newDist < currentDist - 0.0001) {
                        // Reverse the segment between i+1 and j
                        reverse2OptSegment(tour, i + 1, j);
                        improved = true;
                    }
                }
            }
        }
        
        // Recalculate tour length after 2-opt
        ant.recalculateTourLength(distances);
    }
    
    /**
     * Reverses a segment of the tour for 2-opt optimization.
     */
    private void reverse2OptSegment(java.util.List<Integer> tour, int start, int end) {
        while (start < end) {
            int temp = tour.get(start);
            tour.set(start, tour.get(end));
            tour.set(end, temp);
            start++;
            end--;
        }
    }
    
    /**
     * HAPI 5: Avullimi i feromonit (with MAX-MIN bounds)
     * 
     * "Në këtë fazë zvogëlohet sasia e feromonit në të gjitha lidhjet e grafit 
     * për të shmangur dominimin e zgjidhjeve të vjetra dhe për të nxitur 
     * eksplorimin e rrugëve të reja."
     */
    private void evaporatePheromones() {
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                // Avullimi: τ_ij = (1 - ρ) * τ_ij
                pheromones[i][j] *= (1 - evaporationRate);
                
                // MAX-MIN bounds to prevent stagnation and early convergence
                if (pheromones[i][j] < minPheromone) {
                    pheromones[i][j] = minPheromone;
                } else if (pheromones[i][j] > maxPheromone) {
                    pheromones[i][j] = maxPheromone;
                }
            }
        }
    }
    
    /**
     * HAPI 6: Përditësimi i feromoneve (with Elitist Strategy)
     * 
     * "Pas avullimit, feromonet përforcohen vetëm në ato lidhje që janë 
     * pjesë e zgjidhjeve më të mira."
     * 
     * Kur një milingonë gjen një rrugë të mirë, ajo lë më shumë feromon.
     * Elitist strategy: Best-so-far ant deposits extra pheromone.
     */
    private void updatePheromones() {
        // Përditësimi bazuar në të gjitha milingonat
        for (Ant ant : ants) {
            double contribution = Q / ant.getTourLength();
            java.util.List<Integer> tour = ant.getTour();
            
            // Depozitimi i feromonit në çdo lidhje të rrugës
            for (int i = 0; i < tour.size() - 1; i++) {
                int from = tour.get(i);
                int to = tour.get(i + 1);
                
                // Δτ_ij = Q / L (ku L është gjatësia e rrugës)
                pheromones[from][to] += contribution;
                pheromones[to][from] += contribution; // Graf i padrejtuar
            }
        }
        
        // Elitist reinforcement: Best-so-far ant deposits extra pheromone
        if (bestTour != null && elitistWeight > 0) {
            double elitistContribution = elitistWeight * (Q / bestTourLength);
            for (int i = 0; i < bestTour.length - 1; i++) {
                int from = bestTour[i];
                int to = bestTour[i + 1];
                pheromones[from][to] += elitistContribution;
                pheromones[to][from] += elitistContribution;
            }
            // Also reinforce the return edge
            pheromones[bestTour[bestTour.length - 1]][bestTour[0]] += elitistContribution;
            pheromones[bestTour[0]][bestTour[bestTour.length - 1]] += elitistContribution;
        }
        
        // Apply MAX-MIN bounds after update
        for (int i = 0; i < numberOfCities; i++) {
            for (int j = 0; j < numberOfCities; j++) {
                if (pheromones[i][j] > maxPheromone) {
                    pheromones[i][j] = maxPheromone;
                }
            }
        }
    }
    
    /**
     * Ekzekutimi i algoritmit kryesor ACO
     * 
     * Kombinon të gjithë hapat e algoritmit në një cikël iterativ.
     */
    public void solve() {
        if (cities == null) {
            throw new IllegalStateException("Duhet të thirret initialize() para solve()!");
        }
        
        if (verbose) {
            System.out.println("🐜 Fillimi i optimizimit me Ant Colony...\n");
        }
        
        long startTime = System.currentTimeMillis();
        
        // HAPI 7: Kontrolli i kushteve të ndalimit (cikli kryesor)
        for (int iteration = 1; iteration <= maxIterations; iteration++) {
            
            // Hapi 2: Inicializimi i milingonave
            initializeAnts();
            
            // Hapi 3: Ndërtimi i zgjidhjeve
            constructSolutions();
            
            // Hapi 4: Vlerësimi i zgjidhjeve
            evaluateSolutions();
            
            // Hapi 5: Avullimi i feromonit
            evaporatePheromones();
            
            // Hapi 6: Përditësimi i feromoneve
            updatePheromones();
            
            // Printimi i progresit
            if (verbose && (iteration % 100 == 0 || iteration == 1)) {
                System.out.printf("Iteracioni %4d: Rruga më e mirë = %.2f%n", 
                                  iteration, bestTourLength);
            }
        }
        
        long endTime = System.currentTimeMillis();
        
        if (verbose) {
            System.out.println();
            System.out.println("╔══════════════════════════════════════════════════════════════╗");
            System.out.println("║              REZULTATET E OPTIMIZIMIT                        ║");
            System.out.println("╠══════════════════════════════════════════════════════════════╣");
            System.out.printf("║ Gjatësia më e mirë e rrugës: %-32.2f ║%n", bestTourLength);
            System.out.printf("║ Koha e ekzekutimit:          %-28d ms ║%n", (endTime - startTime));
            System.out.println("╚══════════════════════════════════════════════════════════════╝");
        }
    }
    
    /**
     * Returns the best tour found.
     */
    public int[] getBestTour() {
        return bestTour != null ? bestTour.clone() : null;
    }
    
    /**
     * Returns the length of the best tour.
     */
    public double getBestTourLength() {
        return bestTourLength;
    }
    
    /**
     * Returns a string representation of the best tour.
     */
    public String getBestTourAsString() {
        if (bestTour == null) {
            return "Nuk është gjetur asnjë zgjidhje!";
        }
        
        StringBuilder sb = new StringBuilder();
        sb.append("Rruga më e mirë: ");
        for (int i = 0; i < bestTour.length; i++) {
            sb.append(cities[bestTour[i]].getName());
            if (i < bestTour.length - 1) {
                sb.append(" → ");
            }
        }
        return sb.toString();
    }
    

    public void printBestSolution() {
        System.out.println("\n" + "═".repeat(64));
        System.out.println("ZGJIDHJA MË E MIRË E GJETUR");
        System.out.println("═".repeat(64));
        
        if (bestTour == null) {
            System.out.println("Nuk është gjetur asnjë zgjidhje!");
            return;
        }
        
        System.out.println("\nRruga:");
        for (int i = 0; i < bestTour.length; i++) {
            City city = cities[bestTour[i]];
            System.out.printf("  %d. %s%n", i + 1, city);
            
            if (i < bestTour.length - 1) {
                double dist = distances[bestTour[i]][bestTour[i + 1]];
                System.out.printf("     ↓ (distanca: %.2f)%n", dist);
            }
        }
        
        System.out.println("\nGjatësia totale: " + String.format("%.2f", bestTourLength));
        System.out.println("═".repeat(64));
    }
    
    
    public void setAlpha(double alpha) {
        this.alpha = alpha;
    }
    
    public void setBeta(double beta) {
        this.beta = beta;
    }
    
    public void setEvaporationRate(double evaporationRate) {
        this.evaporationRate = evaporationRate;
    }
    
    public void setQ(double Q) {
        this.Q = Q;
    }
    
    public void setNumberOfAnts(int numberOfAnts) {
        this.numberOfAnts = numberOfAnts;
    }
    
    public void setMaxIterations(int maxIterations) {
        this.maxIterations = maxIterations;
    }
    
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }
    
    public void setInitialPheromone(double initialPheromone) {
        this.initialPheromone = initialPheromone;
    }
    
    public double[][] getPheromones() {
        return pheromones;
    }
    
    public double[][] getDistances() {
        return distances;
    }
    
    // ================== NEW PARAMETER SETTERS ==================
    
    public void setMinPheromone(double minPheromone) {
        this.minPheromone = minPheromone;
    }
    
    public void setMaxPheromone(double maxPheromone) {
        this.maxPheromone = maxPheromone;
    }
    
    public void setElitistWeight(double elitistWeight) {
        this.elitistWeight = elitistWeight;
    }
    
    public void setUse2Opt(boolean use2Opt) {
        this.use2Opt = use2Opt;
    }
    
    public boolean isUse2Opt() {
        return use2Opt;
    }
}
