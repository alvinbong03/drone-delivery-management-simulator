package uk.ac.ed.ilp_cw1.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Drone {

    private String name;
    private String id;
    private Capability capability;

    public Drone() {}

    public String getName() { return name; }
    public String getId() { return id; }
    public Capability getCapability() { return capability; }

    public void setName(String name) { this.name = name; }
    public void setId(String id) { this.id = id; }
    public void setCapability(Capability capability) { this.capability = capability; }
}
