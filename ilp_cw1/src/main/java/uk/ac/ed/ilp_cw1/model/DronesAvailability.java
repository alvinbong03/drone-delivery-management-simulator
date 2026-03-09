package uk.ac.ed.ilp_cw1.model;

import java.util.List;

public class DronesAvailability {

    private String id;
    private List<Availability> availability;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public List<Availability> getAvailability() { return availability; }
    public void setAvailability(List<Availability> availability) { this.availability = availability; }
}
