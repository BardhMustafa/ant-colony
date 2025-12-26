package aco;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class Ant {
    private final List<Integer> tour;
    private final Set<Integer> visitedCities;
    private double tourLength;
    private int currentCity;
    private final Random random;

    public Ant(int startCity, Random random) {
        this.tour = new ArrayList<>();
        this.visitedCities = new HashSet<>();
        this.tourLength = 0.0;
        this.currentCity = startCity;
        this.random = random;
        tour.add(startCity);
        visitedCities.add(startCity);
    }

    public int selectNextCity(double[][] pheromones, double[][] distances, 
                              double alpha, double beta, int numberOfCities) {
        
        List<Integer> unvisitedCities = getUnvisitedCities(numberOfCities);
        
        if (unvisitedCities.isEmpty()) return -1;

        double[] probabilities = new double[numberOfCities];
        double sum = 0.0;

        for (int city : unvisitedCities) {
            double pheromone = pheromones[currentCity][city];
            double heuristic = 1.0 / distances[currentCity][city];
            double probability = Math.pow(pheromone, alpha) * Math.pow(heuristic, beta);
            probabilities[city] = probability;
            sum += probability;
        }

        if (sum == 0.0) {
            return unvisitedCities.get(random.nextInt(unvisitedCities.size()));
        }

        double randomValue = random.nextDouble() * sum;
        double cumulativeProbability = 0.0;

        for (int city : unvisitedCities) {
            cumulativeProbability += probabilities[city];
            if (cumulativeProbability >= randomValue) {
                return city;
            }
        }

        return unvisitedCities.get(unvisitedCities.size() - 1);
    }

    public void moveToCity(int nextCity, double[][] distances) {
        tourLength += distances[currentCity][nextCity];
        tour.add(nextCity);
        visitedCities.add(nextCity);
        currentCity = nextCity;
    }

    public void completeTour(double[][] distances) {
        int startCity = tour.get(0);
        tourLength += distances[currentCity][startCity];
        tour.add(startCity);
    }

    public List<Integer> getUnvisitedCities(int numberOfCities) {
        List<Integer> unvisited = new ArrayList<>();
        for (int i = 0; i < numberOfCities; i++) {
            if (!visitedCities.contains(i)) unvisited.add(i);
        }
        return unvisited;
    }

    public boolean hasVisitedAllCities(int numberOfCities) {
        return visitedCities.size() == numberOfCities;
    }

    public void reset(int startCity) {
        tour.clear();
        visitedCities.clear();
        tourLength = 0.0;
        currentCity = startCity;
        tour.add(startCity);
        visitedCities.add(startCity);
    }

    public List<Integer> getTour() {
        return new ArrayList<>(tour);
    }
    
    public List<Integer> getMutableTour() {
        return tour;
    }
    
    public void recalculateTourLength(double[][] distances) {
        tourLength = 0.0;
        for (int i = 0; i < tour.size() - 1; i++) {
            tourLength += distances[tour.get(i)][tour.get(i + 1)];
        }
    }

    public double getTourLength() { return tourLength; }
    public int getCurrentCity() { return currentCity; }
    public int getTourSize() { return tour.size(); }

    public String getTourAsString(City[] cities) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < tour.size(); i++) {
            sb.append(cities[tour.get(i)].getName());
            if (i < tour.size() - 1) sb.append(" -> ");
        }
        return sb.toString();
    }
}
