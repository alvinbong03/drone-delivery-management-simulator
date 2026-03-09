package uk.ac.ed.ilp_cw1.service;

import uk.ac.ed.ilp_cw1.model.Position;
import uk.ac.ed.ilp_cw1.model.Region;

import java.util.List;

public class Calculation {

    public double distance(Position a, Position b) {
        if (a == null || b == null) throw new IllegalArgumentException("Null coordinates");
        double lngdiff = a.getLng() - b.getLng();
        double latdiff = a.getLat() - b.getLat();
        return Math.sqrt(lngdiff * lngdiff + latdiff * latdiff); //Pythagorean distance
    }

    public boolean isClose(Position a, Position b) {
        if (a == null || b == null) {throw new IllegalArgumentException("Null coordinates");}

        double  distance = distance(a,b);
        return distance < 0.00015;
    }

    public Position nextPosition(Position start, Double angle) {
        if (start == null || angle == null)
            throw new IllegalArgumentException("Null parameters");

        double  MOVE_LENGTH = 0.00015;
        double radians = Math.toRadians(angle);

        //0° = east, 90° = north
        double newLng = start.getLng() + MOVE_LENGTH * Math.cos(radians);
        double newLat = start.getLat() + MOVE_LENGTH * Math.sin(radians);

        return new Position(newLng, newLat);
    }

    public boolean isInRegion(Position point, Region region) { //from JSON body
        if (point == null || region == null || region.getVertices() == null)
            throw new IllegalArgumentException("Invalid input");

        List<Position> vertices = region.getVertices();
        int n = vertices.size();
        if (n < 3) return false; // not a valid polygon

        boolean inside = false;
        double x = point.getLng();
        double y = point.getLat();

        // loop every edge (j -> 1)
        for (int i = 0, j = n - 1; i < n; j = i++) {
            double xi = vertices.get(i).getLng();
            double yi = vertices.get(i).getLat();
            double xj = vertices.get(j).getLng();
            double yj = vertices.get(j).getLat();

            //left AND check if height is in between 2 vertices
            //right AND check if the crossing is to the right of the point
            boolean intersect = ((yi > y) != (yj > y)) && (x < xi + ((xj - xi) * (y - yi) / (yj - yi)));

            if (intersect) inside = !inside; // flip the inside status
        }
        return inside;
    }

}
