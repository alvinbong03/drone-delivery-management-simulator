package uk.ac.ed.ilp_cw1.simulation.model;

import java.util.List;

/**
 * Request object sent from the React UI to the Spring backend.
 * Contains all simulation parameters that user can set.
 */
public class SimulationRequest {

    private SimulationScenarioType scenarioType;

    // OUTAGE scenario settings
    private int numberOfDronesOffline;
    private List<String> offlineDroneIds;

    // HIGH_DEMAND scenario settings
    // 1.0 = same as baseline, 2.0 = twice as many deliveries, etc.
    private double demandMultiplier;

    // WEATHER scenario settings
    // 1.0 = normal conditions, >1.0 = worse weather (higher costs)
    private double weatherSeverity;

    // Common fields
    private TimeSlot timeSlot;
    private int numberOfDeliveries;
    private DeliveryPattern pattern;

    // --- Getters and setters ---

    public SimulationScenarioType getScenarioType() {
        return scenarioType;
    }

    public void setScenarioType(SimulationScenarioType scenarioType) {
        this.scenarioType = scenarioType;
    }

    public int getNumberOfDronesOffline() {
        return numberOfDronesOffline;
    }

    public void setNumberOfDronesOffline(int numberOfDronesOffline) {
        this.numberOfDronesOffline = numberOfDronesOffline;
    }

    public List<String> getOfflineDroneIds() {
        return offlineDroneIds;
    }

    public void setOfflineDroneIds(List<String> offlineDroneIds) {
        this.offlineDroneIds = offlineDroneIds;
    }

    public double getDemandMultiplier() {
        return demandMultiplier;
    }

    public void setDemandMultiplier(double demandMultiplier) {
        this.demandMultiplier = demandMultiplier;
    }

    public double getWeatherSeverity() {
        return weatherSeverity;
    }

    public void setWeatherSeverity(double weatherSeverity) {
        this.weatherSeverity = weatherSeverity;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public void setTimeSlot(TimeSlot timeSlot) {
        this.timeSlot = timeSlot;
    }

    public int getNumberOfDeliveries() {
        return numberOfDeliveries;
    }

    public void setNumberOfDeliveries(int numberOfDeliveries) {
        this.numberOfDeliveries = numberOfDeliveries;
    }

    public DeliveryPattern getPattern() {
        return pattern;
    }

    public void setPattern(DeliveryPattern pattern) {
        this.pattern = pattern;
    }
}
