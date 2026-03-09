package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * DTO for visualising each delivery point on the map.
 */
public class DeliveryPointDTO {

    private String deliveryId;
    private double lat;
    private double lng;
    private boolean success;  // true = delivered successfully, false = failed

    public String getDeliveryId() {
        return deliveryId;
    }

    public void setDeliveryId(String deliveryId) {
        this.deliveryId = deliveryId;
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

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}
