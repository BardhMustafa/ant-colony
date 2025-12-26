package aco;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * Represents an ant in the Ant Colony Optimization algorithm.
 * Each ant builds a solution (tour) by visiting cities probabilistically
 * based on pheromone levels and heuristic information.
 * 
 * Sipas dokumentit: "Çdo milingonë vepron në mënyrë lokale, por përmes 
 * bashkëpunimit të gjithë kolonisë krijohet një zgjidhje globale e mirë."
 * 
 * @author Erjona Shala, Arbenita Kodraliu, Bardh Mustafa
 * Universiteti i Prishtinës "Hasan Prishtina"
 */
public class Ant {
    private final List<Integer> tour;          // Rruga e ndërtuar nga milingona
    private final Set<Integer> visitedCities;  // Qytetet e vizituara
    private double tourLength;                  // Gjatësia totale e rrugës
    private int currentCity;                    // Qyteti aktual
    private final Random random;

    /**
     * Creates a new ant starting at the specified city, using a shared Random instance.
     * 
     * @param startCity The index of the starting city
     * @param random    The shared Random instance
     */
    public Ant(int startCity, Random random) {
        this.tour = new ArrayList<>();
        this.visitedCities = new HashSet<>();
        this.tourLength = 0.0;
        this.currentCity = startCity;
        this.random = random;
        // Vendosja e milingonës në nyjen fillestare
        tour.add(startCity);
        visitedCities.add(startCity);
    }

    /**
     * Selects the next city to visit based on pheromone and heuristic information.
     * 
     * Lëvizja probabilistike: "Milingonat nuk zgjedhin gjithmonë të njëjtën rrugë.
     * Ato lëvizin sipas probabilitetit, i cili varet nga sasia e feromonit në rrugë
     * dhe gjatësia e rrugës."
     * 
     * @param pheromones    Pheromone matrix
     * @param distances     Distance matrix
     * @param alpha         Weight of pheromone influence (α)
     * @param beta          Weight of heuristic influence (β)
     * @param numberOfCities Total number of cities
     * @return The index of the selected next city, or -1 if no city is available
     */
    public int selectNextCity(double[][] pheromones, double[][] distances, 
                              double alpha, double beta, int numberOfCities) {
        
        List<Integer> unvisitedCities = getUnvisitedCities(numberOfCities);
        
        if (unvisitedCities.isEmpty()) {
            return -1;
        }

        // Llogaritja e probabiliteteve për çdo qytet të pa-vizituar
        double[] probabilities = new double[numberOfCities];
        double sum = 0.0;

        for (int city : unvisitedCities) {
            double pheromone = pheromones[currentCity][city];
            // Heuristic: 1/distance (shorter distances are more attractive)
            double heuristic = 1.0 / distances[currentCity][city];
            
            // Probabiliteti = (pheromone^α) * (heuristic^β)
            double probability = Math.pow(pheromone, alpha) * Math.pow(heuristic, beta);
            probabilities[city] = probability;
            sum += probability;
        }

        // Normalize probabilities and select using roulette wheel
        if (sum == 0.0) {
            // If all probabilities are zero, select randomly
            return unvisitedCities.get(random.nextInt(unvisitedCities.size()));
        }

        // Roulette wheel selection
        double randomValue = random.nextDouble() * sum;
        double cumulativeProbability = 0.0;

        for (int city : unvisitedCities) {
            cumulativeProbability += probabilities[city];
            if (cumulativeProbability >= randomValue) {
                return city;
            }
        }

        // Fallback: return last unvisited city
        return unvisitedCities.get(unvisitedCities.size() - 1);
    }

    /**
     * Moves the ant to the specified city.
     * 
     * @param nextCity  The city to move to
     * @param distances Distance matrix for calculating tour length
     */
    public void moveToCity(int nextCity, double[][] distances) {
        tourLength += distances[currentCity][nextCity];
        tour.add(nextCity);
        visitedCities.add(nextCity);
        currentCity = nextCity;
    }

    /**
     * Completes the tour by returning to the starting city.
     * 
     * @param distances Distance matrix
     */
    public void completeTour(double[][] distances) {
        int startCity = tour.get(0);
        tourLength += distances[currentCity][startCity];
        tour.add(startCity);
    }

    /**
     * Gets the list of unvisited cities.
     * 
     * @param numberOfCities Total number of cities
     * @return List of unvisited city indices
     */
    public List<Integer> getUnvisitedCities(int numberOfCities) {
        List<Integer> unvisited = new ArrayList<>();
        for (int i = 0; i < numberOfCities; i++) {
            if (!visitedCities.contains(i)) {
                unvisited.add(i);
            }
        }
        return unvisited;
    }

    /**
     * Checks if the ant has visited all cities.
     * 
     * @param numberOfCities Total number of cities
     * @return true if all cities have been visited
     */
    public boolean hasVisitedAllCities(int numberOfCities) {
        return visitedCities.size() == numberOfCities;
    }

    /**
     * Resets the ant for a new iteration.
     * 
     * @param startCity The new starting city
     */
    public void reset(int startCity) {
        tour.clear();
        visitedCities.clear();
        tourLength = 0.0;
        currentCity = startCity;
        tour.add(startCity);
        visitedCities.add(startCity);
    }

    // Getters
    public List<Integer> getTour() {
        return new ArrayList<>(tour);
    }
    
    /**
     * Returns the actual tour list for in-place modifications (used by 2-opt).
     */
    public List<Integer> getMutableTour() {
        return tour;
    }
    
    /**
     * Recalculates the tour length after modifications (e.g., after 2-opt).
     * 
     * @param distances Distance matrix
     */
    public void recalculateTourLength(double[][] distances) {
        tourLength = 0.0;
        for (int i = 0; i < tour.size() - 1; i++) {
            tourLength += distances[tour.get(i)][tour.get(i + 1)];
        }
    }

    public double getTourLength() {
        return tourLength;
    }

    public int getCurrentCity() {
        return currentCity;
    }

    public int getTourSize() {
        return tour.size();
    }

    /**
     * Returns a string representation of the tour.
     */
    public String getTourAsString(City[] cities) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tour.size(); i++) {
            sb.append(cities[tour.get(i)].getName());
            if (i < tour.size() - 1) {
                sb.append(" -> ");
            }
        }
        return sb.toString();
    }
}
