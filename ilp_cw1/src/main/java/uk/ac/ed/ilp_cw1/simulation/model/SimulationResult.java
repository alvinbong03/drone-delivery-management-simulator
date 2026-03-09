package uk.ac.ed.ilp_cw1.simulation.model;

import java.util.List;

/**
 * Final output returned to the React UI.
 * Contains:
 *  - scenario type
 *  - baseline vs scenario global metrics
 *  - per-drone metrics (baseline & scenario)
 *  - per-delivery delta metrics
 *  - map data for visualisation
 */
public class SimulationResult {

    private SimulationScenarioType scenarioType;

    // Global metrics for both runs
    private GlobalMetrics globalBaseline;
    private GlobalMetrics globalScenario;

    // Deltas between scenario and baseline
    private DeltaMetrics deltas;

    // Per-drone metrics
    private List<PerDroneMetrics> perDroneBaseline;
    private List<PerDroneMetrics> perDroneScenario;

    // Per-delivery metrics (baseline vs scenario)
    private List<DeltaDeliveryMetrics> perDeliveryMetrics;

    // Map visualisation data (service points, restricted areas, deliveries, drone starts)
    private MapData mapData;

    public SimulationScenarioType getScenarioType() {
        return scenarioType;
    }

    public void setScenarioType(SimulationScenarioType scenarioType) {
        this.scenarioType = scenarioType;
    }

    public GlobalMetrics getGlobalBaseline() {
        return globalBaseline;
    }

    public void setGlobalBaseline(GlobalMetrics globalBaseline) {
        this.globalBaseline = globalBaseline;
    }

    public GlobalMetrics getGlobalScenario() {
        return globalScenario;
    }

    public void setGlobalScenario(GlobalMetrics globalScenario) {
        this.globalScenario = globalScenario;
    }

    public DeltaMetrics getDeltas() {
        return deltas;
    }

    public void setDeltas(DeltaMetrics deltas) {
        this.deltas = deltas;
    }

    public List<PerDroneMetrics> getPerDroneBaseline() {
        return perDroneBaseline;
    }

    public void setPerDroneBaseline(List<PerDroneMetrics> perDroneBaseline) {
        this.perDroneBaseline = perDroneBaseline;
    }

    public List<PerDroneMetrics> getPerDroneScenario() {
        return perDroneScenario;
    }

    public void setPerDroneScenario(List<PerDroneMetrics> perDroneScenario) {
        this.perDroneScenario = perDroneScenario;
    }

    public List<DeltaDeliveryMetrics> getPerDeliveryMetrics() {
        return perDeliveryMetrics;
    }

    public void setPerDeliveryMetrics(List<DeltaDeliveryMetrics> perDeliveryMetrics) {
        this.perDeliveryMetrics = perDeliveryMetrics;
    }

    public MapData getMapData() {
        return mapData;
    }

    public void setMapData(MapData mapData) {
        this.mapData = mapData;
    }
}
