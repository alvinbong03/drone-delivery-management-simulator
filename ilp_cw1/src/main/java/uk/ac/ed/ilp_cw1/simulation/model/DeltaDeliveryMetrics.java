package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Per-delivery comparison between baseline and scenario.
 * A "success" here means that the delivery id appears in the flight plan.
 */
public class DeltaDeliveryMetrics {

    private Integer deliveryId;

    // baseline outcome
    private boolean baselineSuccessful;
    private String baselineDroneId; // null if not delivered
    private int baselineMoves;      // moves dedicated to this delivery
    private double baselineCost;    // cost allocated to this delivery

    // scenario outcome
    private boolean scenarioSuccessful;
    private String scenarioDroneId;
    private int scenarioMoves;
    private double scenarioCost;

    public DeltaDeliveryMetrics() {
    }

    public Integer getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Integer deliveryId) {
        this.deliveryId = deliveryId;
    }

    // --- baseline ------------------------------------------------------------

    public boolean isBaselineSuccessful() {
        return baselineSuccessful;
    }

    public void setBaselineSuccessful(boolean baselineSuccessful) {
        this.baselineSuccessful = baselineSuccessful;
    }

    public String getBaselineDroneId() {
        return baselineDroneId;
    }

    public void setBaselineDroneId(String baselineDroneId) {
        this.baselineDroneId = baselineDroneId;
    }

    public int getBaselineMoves() {
        return baselineMoves;
    }

    public void setBaselineMoves(int baselineMoves) {
        this.baselineMoves = baselineMoves;
    }

    public double getBaselineCost() {
        return baselineCost;
    }

    public void setBaselineCost(double baselineCost) {
        this.baselineCost = baselineCost;
    }

    // --- scenario ------------------------------------------------------------

    public boolean isScenarioSuccessful() {
        return scenarioSuccessful;
    }

    public void setScenarioSuccessful(boolean scenarioSuccessful) {
        this.scenarioSuccessful = scenarioSuccessful;
    }

    public String getScenarioDroneId() {
        return scenarioDroneId;
    }

    public void setScenarioDroneId(String scenarioDroneId) {
        this.scenarioDroneId = scenarioDroneId;
    }

    public int getScenarioMoves() {
        return scenarioMoves;
    }

    public void setScenarioMoves(int scenarioMoves) {
        this.scenarioMoves = scenarioMoves;
    }

    public double getScenarioCost() {
        return scenarioCost;
    }

    public void setScenarioCost(double scenarioCost) {
        this.scenarioCost = scenarioCost;
    }

    // --- derived deltas ------------------------------------------------------

    public int getDeltaMoves() {
        return scenarioMoves - baselineMoves;
    }

    public double getDeltaCost() {
        return scenarioCost - baselineCost;
    }
}
