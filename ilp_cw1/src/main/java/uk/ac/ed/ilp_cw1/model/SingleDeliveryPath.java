package uk.ac.ed.ilp_cw1.model;

import java.util.List;

public class SingleDeliveryPath {

    private Integer deliveryId;          // null for the return trip
    private List<Position> flightPath;   // includes hover (duplicated last point)

    public SingleDeliveryPath() {
    }

    public Integer getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(Integer deliveryId) {
        this.deliveryId = deliveryId;
    }

    public List<Position> getFlightPath() {
        return flightPath;
    }

    public void setFlightPath(List<Position> flightPath) {
        this.flightPath = flightPath;
    }
}
