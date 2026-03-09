package uk.ac.ed.ilp_cw1.model;

public class NextPositionBody {
    //will read the JSON body to get info
    private Position start;
    private Double angle;

    public Position getStart() {
        return start;
    }

    public void setStart(Position start) {
        this.start = start;
    }

    public Double getAngle() {
        return angle;
    }

    public void setAngle(Double angle) {
        this.angle = angle;
    }
}
