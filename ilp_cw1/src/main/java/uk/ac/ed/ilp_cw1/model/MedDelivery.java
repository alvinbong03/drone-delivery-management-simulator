package uk.ac.ed.ilp_cw1.model;

public class MedDelivery {

    private Integer id;
    private String date;
    private String time;
    private DispatchRequirements requirements;
    private Position location;   // target position of this delivery

    public MedDelivery() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public DispatchRequirements getRequirements() {
        return requirements;
    }

    public void setRequirements(DispatchRequirements requirements) {
        this.requirements = requirements;
    }

    public Position getLocation() {
        return location;
    }

    public void setLocation(Position location) {
        this.location = location;
    }
}
