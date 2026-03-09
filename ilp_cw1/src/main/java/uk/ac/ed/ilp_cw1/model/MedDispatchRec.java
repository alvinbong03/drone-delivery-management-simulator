package uk.ac.ed.ilp_cw1.model;

public class MedDispatchRec {

    private Integer id;
    private String date;       // "YYYY-MM-DD"
    private String time;       // "HH:mm" or "HH:mm:ss"
    private DispatchRequirements requirements;
    private Position delivery; // location of the actual delivery

    public MedDispatchRec() {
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

    public Position getDelivery() {
        return delivery;
    }

    public void setDelivery(Position delivery) {
        this.delivery = delivery;
    }
}
