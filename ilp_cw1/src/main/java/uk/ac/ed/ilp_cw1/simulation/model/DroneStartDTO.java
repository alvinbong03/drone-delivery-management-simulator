package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * DTO to show the starting location of each drone on the map.
 * Each drone belongs to a service point.
 * from swaggerui /drones-for-service-point
 */
public class DroneStartDTO {

    private String droneId;
    private Integer servicePointId;
    private double lat;
    private double lng;

    public String getDroneId() {
        return droneId;
    }

    public void setDroneId(String droneId) {
        this.droneId = droneId;
    }

    public Integer getServicePointId() {
        return servicePointId;
    }

    public void setServicePointId(Integer servicePointId) {
        this.servicePointId = servicePointId;
    }

    public double getLat() {
        return lat;
    }

    public void setLat(double lat) {
        this.lat = lat;
    }

    public double getLng() {
        return lng;
    }

    public void setLng(double lng) {
        this.lng = lng;
    }
}
