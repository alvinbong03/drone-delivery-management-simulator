package uk.ac.ed.ilp_cw1.simulation.model;

public class DeltaMetrics {

    private double deltaServiceLevel;
    private double deltaCostPerDelivery;
    private double deltaTotalCost;
    private double deltaFailureRate;
    private double deltaMaxUtilisation;
    private double resilienceScoreBaseline;
    private double resilienceScoreScenario;

    // Getters & Setters
    public double getDeltaServiceLevel() {
        return deltaServiceLevel;
    }

    public void setDeltaServiceLevel(double deltaServiceLevel) {
        this.deltaServiceLevel = deltaServiceLevel;
    }

    public double getDeltaCostPerDelivery() {
        return deltaCostPerDelivery;
    }

    public void setDeltaCostPerDelivery(double deltaCostPerDelivery) {
        this.deltaCostPerDelivery = deltaCostPerDelivery;
    }

    public double getDeltaTotalCost() {
        return deltaTotalCost;
    }

    public void setDeltaTotalCost(double deltaTotalCost) {
        this.deltaTotalCost = deltaTotalCost;
    }

    public double getDeltaFailureRate() {
        return deltaFailureRate;
    }

    public void setDeltaFailureRate(double deltaFailureRate) {
        this.deltaFailureRate = deltaFailureRate;
    }

    public double getDeltaMaxUtilisation() {
        return deltaMaxUtilisation;
    }

    public void setDeltaMaxUtilisation(double deltaMaxUtilisation) {
        this.deltaMaxUtilisation = deltaMaxUtilisation;
    }

    public double getResilienceScoreBaseline() {
        return resilienceScoreBaseline;
    }

    public void setResilienceScoreBaseline(double resilienceScoreBaseline) {
        this.resilienceScoreBaseline = resilienceScoreBaseline;
    }

    public double getResilienceScoreScenario() {
        return resilienceScoreScenario;
    }

    public void setResilienceScoreScenario(double resilienceScoreScenario) {
        this.resilienceScoreScenario = resilienceScoreScenario;
    }
}
