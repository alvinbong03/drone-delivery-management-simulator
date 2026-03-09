package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Simple DTO for coordinates on the map.
 */
public class PositionDTO {

    private double lat;
    private double lng;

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
