package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Metrics per drone for a simulation run.
 */
public class PerDroneMetrics {

    private String droneId;
    private int deliveriesHandled;
    private int movesUsed;
    private int maxMoves;
    private double utilisation;
    private double averageCost;
    private boolean overloaded;

    // Getters & Setters
    public String getDroneId() { return droneId; }
    public void setDroneId(String droneId) { this.droneId = droneId; }

    public int getDeliveriesHandled() { return deliveriesHandled; }
    public void setDeliveriesHandled(int deliveriesHandled) { this.deliveriesHandled = deliveriesHandled; }

    public int getMovesUsed() { return movesUsed; }
    public void setMovesUsed(int movesUsed) { this.movesUsed = movesUsed; }

    public int getMaxMoves() { return maxMoves; }
    public void setMaxMoves(int maxMoves) { this.maxMoves = maxMoves; }

    public double getUtilisation() { return utilisation; }
    public void setUtilisation(double utilisation) { this.utilisation = utilisation; }

    public double getAverageCost() { return averageCost; }
    public void setAverageCost(double averageCost) { this.averageCost = averageCost; }

    public boolean isOverloaded() { return overloaded; }
    public void setOverloaded(boolean overloaded) { this.overloaded = overloaded; }
}
