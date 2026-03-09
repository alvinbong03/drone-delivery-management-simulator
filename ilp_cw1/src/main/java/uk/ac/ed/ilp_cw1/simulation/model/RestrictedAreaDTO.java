package uk.ac.ed.ilp_cw1.simulation.model;

import java.util.List;

/**
 * DTO for showing restricted areas (polygons) on the map.
 */
public class RestrictedAreaDTO {

    private Integer id;
    private String name;
    private List<PositionDTO> vertices;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<PositionDTO> getVertices() {
        return vertices;
    }

    public void setVertices(List<PositionDTO> vertices) {
        this.vertices = vertices;
    }
}
