package uk.ac.ed.ilp_cw1.model;

import java.util.List;

// Matches /restricted-areas JSON
public class RestrictedArea {

    private String name;
    private Integer id;
    private Limits limits;
    private List<Position> vertices;

    public RestrictedArea() {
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

    public Limits getLimits() {
        return limits;
    }

    public void setLimits(Limits limits) {
        this.limits = limits;
    }

    public List<Position> getVertices() {
        return vertices;
    }

    public void setVertices(List<Position> vertices) {
        this.vertices = vertices;
    }
}
