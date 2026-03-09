package uk.ac.ed.ilp_cw1.simulation.model;

import java.util.List;

import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse;
import uk.ac.ed.ilp_cw1.model.MedDelivery;

/**
 * Represents a single run of the path planner
 * for a given list of deliveries and a given system state.
 */
public class SimulationRun {

    private String label;                       // e.g. "baseline", "scenarioA"
    private List<MedDelivery> deliveries;       // deliveries we asked to plan
    private CalcDeliveryPathResponse cw2Result; // raw CW2 result

    public SimulationRun() {
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public List<MedDelivery> getDeliveries() {
        return deliveries;
    }

    public void setDeliveries(List<MedDelivery> deliveries) {
        this.deliveries = deliveries;
    }

    public CalcDeliveryPathResponse getCw2Result() {
        return cw2Result;
    }

    public void setCw2Result(CalcDeliveryPathResponse cw2Result) {
        this.cw2Result = cw2Result;
    }
}
