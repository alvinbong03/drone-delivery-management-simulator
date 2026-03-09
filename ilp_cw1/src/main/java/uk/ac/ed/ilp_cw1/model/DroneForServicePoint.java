package uk.ac.ed.ilp_cw1.model;

import java.util.List;

public class DroneForServicePoint {

    private int servicePointId;
    private List<DronesAvailability> drones;

    public int getServicePointId() { return servicePointId; }
    public void setServicePointId(int servicePointId) { this.servicePointId = servicePointId; }

    public List<DronesAvailability> getDrones() { return drones; }
    public void setDrones(List<DronesAvailability> drones) { this.drones = drones; }
}
