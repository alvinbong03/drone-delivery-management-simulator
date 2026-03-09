package uk.ac.ed.ilp_cw1.model;

import java.util.List;

public class DroneFlightPath {

    private String droneId;
    private List<SingleDeliveryPath> deliveries;

    public DroneFlightPath() {
    }

    public String getDroneId() {
        return droneId;
    }

    public void setDroneId(String droneId) {
        this.droneId = droneId;
    }

    public List<SingleDeliveryPath> getDeliveries() {
        return deliveries;
    }

    public void setDeliveries(List<SingleDeliveryPath> deliveries) {
        this.deliveries = deliveries;
    }
}
