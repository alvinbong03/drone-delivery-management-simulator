package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Per-drone comparison between a baseline run and a scenario run.
 * All "delta" getters are derived values: scenario - baseline.
 */
public class DeltaDroneMetrics {

    private String droneId;

    // baseline
    private int baselineMoves;
    private double baselineCost;
    private int baselineDeliveries;

    // scenario
    private int scenarioMoves;
    private double scenarioCost;
    private int scenarioDeliveries;

    public DeltaDroneMetrics() {
    }

    // --- identity ------------------------------------------------------------

    public String getDroneId() {
        return droneId;
    }

    public void setDroneId(String droneId) {
        this.droneId = droneId;
    }

    // --- baseline values -----------------------------------------------------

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

    public int getBaselineDeliveries() {
        return baselineDeliveries;
    }

    public void setBaselineDeliveries(int baselineDeliveries) {
        this.baselineDeliveries = baselineDeliveries;
    }

    // --- scenario values -----------------------------------------------------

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

    public int getScenarioDeliveries() {
        return scenarioDeliveries;
    }

    public void setScenarioDeliveries(int scenarioDeliveries) {
        this.scenarioDeliveries = scenarioDeliveries;
    }

    // --- derived deltas (scenario - baseline) --------------------------------

    public int getDeltaMoves() {
        return scenarioMoves - baselineMoves;
    }

    public double getDeltaCost() {
        return scenarioCost - baselineCost;
    }

    public int getDeltaDeliveries() {
        return scenarioDeliveries - baselineDeliveries;
    }
}