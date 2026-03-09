package uk.ac.ed.ilp_cw1.model;

// map /drone-service-points JSON response
public class ServicePoint {

    private String name;
    private Integer id;
    private Position location;

    public ServicePoint() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Position getLocation() {
        return location;
    }

    public void setLocation(Position location) {
        this.location = location;
    }
}
