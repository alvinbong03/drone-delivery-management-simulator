package uk.ac.ed.ilp_cw1.simulation.model;

import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse; 

import java.util.List;

/**
 * Wrapper object containing all map-related data
 * to be displayed in the React UI.
 */
public class MapData {

    private List<ServicePointDTO> servicePoints;
    private List<DroneStartDTO> droneStartPositions;
    private List<RestrictedAreaDTO> restrictedAreas;
    private List<DeliveryPointDTO> deliveries;

    // ✅ NEW: full CW2 result so the frontend can draw flight paths
    private CalcDeliveryPathResponse cw2Result;

    public List<ServicePointDTO> getServicePoints() {
        return servicePoints;
    }

    public void setServicePoints(List<ServicePointDTO> servicePoints) {
        this.servicePoints = servicePoints;
    }

    public List<DroneStartDTO> getDroneStartPositions() {
        return droneStartPositions;
    }

    public void setDroneStartPositions(List<DroneStartDTO> droneStartPositions) {
        this.droneStartPositions = droneStartPositions;
    }

    public List<RestrictedAreaDTO> getRestrictedAreas() {
        return restrictedAreas;
    }

    public void setRestrictedAreas(List<RestrictedAreaDTO> restrictedAreas) {
        this.restrictedAreas = restrictedAreas;
    }

    public List<DeliveryPointDTO> getDeliveries() {
        return deliveries;
    }

    public void setDeliveries(List<DeliveryPointDTO> deliveries) {
        this.deliveries = deliveries;
    }

    // ---------- NEW getters / setters ----------

    public CalcDeliveryPathResponse getCw2Result() {
        return cw2Result;
    }

    public void setCw2Result(CalcDeliveryPathResponse cw2Result) {
        this.cw2Result = cw2Result;
    }
}
