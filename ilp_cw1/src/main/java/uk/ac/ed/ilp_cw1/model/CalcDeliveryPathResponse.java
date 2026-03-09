package uk.ac.ed.ilp_cw1.model;

import java.util.List;

// response object for /calcDeliveryPath
public class CalcDeliveryPathResponse {

    private double totalCost;
    private int totalMoves;
    private List<DroneFlightPath> dronePaths;

    public CalcDeliveryPathResponse() {
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public int getTotalMoves() {
        return totalMoves;
    }

    public void setTotalMoves(int totalMoves) {
        this.totalMoves = totalMoves;
    }

    public List<DroneFlightPath> getDronePaths() {
        return dronePaths;
    }

    public void setDronePaths(List<DroneFlightPath> dronePaths) {
        this.dronePaths = dronePaths;
    }
}
