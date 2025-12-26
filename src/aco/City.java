package aco;

/**
 * Represents a city (node) in the Traveling Salesman Problem.
 * Each city has coordinates that are used to calculate distances.
 * 
 * @author Erjona Shala, Arbenita Kodraliu, Bardh Mustafa
 * Universiteti i Prishtinës "Hasan Prishtina"
 */
public class City {
    private final int id;
    private final double x;
    private final double y;
    private final String name;

    /**
     * Creates a new city with the given coordinates.
     * 
     * @param id   Unique identifier for the city
     * @param x    X-coordinate of the city
     * @param y    Y-coordinate of the city
     * @param name Name of the city
     */
    public City(int id, double x, double y, String name) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.name = name;
    }

    /**
     * Creates a new city with default name.
     */
    public City(int id, double x, double y) {
        this(id, x, y, "City " + id);
    }

    public int getId() {
        return id;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public String getName() {
        return name;
    }

    /**
     * Calculates the Euclidean distance to another city.
     * 
     * @param other The destination city
     * @return The Euclidean distance between this city and the other
     */
    public double distanceTo(City other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    @Override
    public String toString() {
        return name + " (" + x + ", " + y + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        City city = (City) obj;
        return id == city.id;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }
}
