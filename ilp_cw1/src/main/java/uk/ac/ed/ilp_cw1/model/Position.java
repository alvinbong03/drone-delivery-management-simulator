package uk.ac.ed.ilp_cw1.model;

public class Position { // use Double for validity checking: "lng" exists but not "lat" in a JSON body
    private Double lng;
    private Double lat;

    public Position() {}

    public Position(Double lng, Double lat) {
        this.lng = lng;
        this.lat = lat;
    }

    public Double getLng() { return lng; }
    public Double getLat() { return lat; }

    public void setLng(Double lng) { this.lng = lng; }
    public void setLat(Double lat) { this.lat = lat; }
}
