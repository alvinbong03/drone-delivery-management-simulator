// package uk.ac.ed.ilp_cw1;

// import org.junit.jupiter.api.Test;
// import uk.ac.ed.ilp_cw1.model.Position;
// import uk.ac.ed.ilp_cw1.model.Region;
// import uk.ac.ed.ilp_cw1.service.Calculation;

// import java.util.List;

// import static org.junit.jupiter.api.Assertions.*;

// public class CalculationTests {

//     private final Calculation calc = new Calculation();

//     @Test
//     void testDistance() {
//         Position a = new Position(-3.0, 55.0);
//         Position b = new Position(-3.0, 56.0);
//         assertEquals(1.0, calc.distance(a, b), 1e-12);
//     }

//     @Test
//     void testDistanceZero() {
//         Position a = new Position(-3.0, 55.0);
//         assertEquals(0.0, calc.distance(a, a), 1e-12);
//     }

//     @Test
//     void testIsCloseTrue() {
//         Position a = new Position(-3.0, 55.0);
//         Position b = new Position(-3.0001, 55.0);
//         assertTrue(calc.isClose(a, b));
//     }

//     @Test
//     void testIsCloseFalse() {
//         Position a = new Position(-3.0, 55.0);
//         Position b = new Position(-3.01, 55.0);
//         assertFalse(calc.isClose(a, b));
//     }

//     @Test
//     void testNextPositionEast() {
//         Position start = new Position(-3.0, 55.0);
//         Position next = calc.nextPosition(start, 0.0);
//         assertTrue(next.getLng() > start.getLng());
//         assertEquals(start.getLat(), next.getLat(), 1e-12);
//     }

//     @Test
//     void testNextPositionNorth() {
//         Position start = new Position(-3.0, 55.0);
//         Position next = calc.nextPosition(start, 90.0);
//         assertTrue(next.getLat() > start.getLat());
//     }

//     @Test
//     void testIsInRegionInside() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(0.0, 1.0),
//                 new Position(1.0, 1.0),
//                 new Position(1.0, 0.0),
//                 new Position(0.0, 0.0)
//         ));
//         assertTrue(calc.isInRegion(new Position(0.5, 0.5), region));
//     }

//     @Test
//     void testIsInRegionOutside() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(0.0, 1.0),
//                 new Position(1.0, 1.0),
//                 new Position(1.0, 0.0),
//                 new Position(0.0, 0.0)
//         ));
//         assertFalse(calc.isInRegion(new Position(2.0, 2.0), region));
//     }

//     @Test
//     void testIsInRegionFewVertices() {
//         Region region = new Region();
//         region.setVertices(List.of(new Position(0.0, 0.0)));
//         assertFalse(calc.isInRegion(new Position(0.0, 0.0), region));
//     }

//     @Test
//     void testDistanceIdenticalPointsZero() {
//         Position p1 = new Position(-3.19, 55.94);
//         Position p2 = new Position(-3.19, 55.94);
//         double d = calc.distance(p1, p2);
//         assertEquals(0.0, d, 1e-12);
//     }

//     @Test
//     void testIsCloseExactlyThreshold() {
//         Position p1 = new Position(0.0, 0.0);
//         Position p2 = new Position(0.00015, 0.0);
//         assertFalse(calc.isClose(p1, p2), "Should be false when distance == 0.00015");
//     }

//     @Test
//     void testIsCloseBelowThreshold() {
//         Position p1 = new Position(0.0, 0.0);
//         Position p2 = new Position(0.00014, 0.0);
//         assertTrue(calc.isClose(p1, p2), "Should be true when distance < 0.00015");
//     }

//     @Test
//     void testNextPositionEastWest() {
//         Position start = new Position(-3.0, 55.0);
//         Position east = calc.nextPosition(start, 0.0);
//         Position west = calc.nextPosition(start, 180.0);

//         // East = increase lng, West = decrease lng
//         assertTrue(east.getLng() > start.getLng());
//         assertTrue(west.getLng() < start.getLng());
//     }

//     @Test
//     void testNextPositionNorthSouth() {
//         Position start = new Position(-3.0, 55.0);
//         Position north = calc.nextPosition(start, 90.0);
//         Position south = calc.nextPosition(start, 270.0);

//         // North = increase lat, South = decrease lat
//         assertTrue(north.getLat() > start.getLat());
//         assertTrue(south.getLat() < start.getLat());
//     }

//     @Test
//     void testNextPositionDiagonalNE() {
//         Position start = new Position(0.0, 0.0);
//         Position next = calc.nextPosition(start, 45.0);
//         // Both coordinates should increase
//         assertTrue(next.getLng() > 0.0);
//         assertTrue(next.getLat() > 0.0);
//     }

//     @Test
//     void testIsInRegionPointInsideConvexPolygon() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(1.0, 0.0),
//                 new Position(1.0, 1.0),
//                 new Position(0.0, 1.0),
//                 new Position(0.0, 0.0)
//         ));
//         Position inside = new Position(0.5, 0.5);
//         assertTrue(calc.isInRegion(inside, region));
//     }

//     @Test
//     void testIsInRegionPointOutsidePolygon() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(1.0, 0.0),
//                 new Position(1.0, 1.0),
//                 new Position(0.0, 1.0),
//                 new Position(0.0, 0.0)
//         ));
//         Position outside = new Position(2.0, 2.0);
//         assertFalse(calc.isInRegion(outside, region));
//     }

//     @Test
//     void testIsInRegionPointOnBoundary() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(1.0, 0.0),
//                 new Position(1.0, 1.0),
//                 new Position(0.0, 1.0),
//                 new Position(0.0, 0.0)
//         ));
//         Position onEdge = new Position(0.5, 0.0);
//         assertTrue(calc.isInRegion(onEdge, region));
//     }

//     @Test
//     void testIsInRegionInvalidPolygonTooFewVertices() {
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(1.0, 1.0)
//         ));
//         Position p = new Position(0.5, 0.5);
//         assertFalse(calc.isInRegion(p, region));
//     }

//     @Test
//     void testIsInRegionNullInputs() {
//         assertThrows(IllegalArgumentException.class, () -> calc.isInRegion(null, null));
//     }

//     // test if conditions
//     @Test
//     void testIsInRegionThrowsWhenPointIsNull() { // condition if point == null
//         Region region = new Region();
//         region.setVertices(List.of(
//                 new Position(0.0, 0.0),
//                 new Position(1.0, 0.0),
//                 new Position(1.0, 1.0),
//                 new Position(0.0, 1.0),
//                 new Position(0.0, 0.0)
//         ));

//         assertThrows(IllegalArgumentException.class,
//                 () -> calc.isInRegion(null, region),
//                 "Expected exception when point is null");
//     }

//     @Test
//     void testIsInRegionThrowsWhenRegionIsNull() { // condition if region == null
//         Position point = new Position(0.5, 0.5);

//         assertThrows(IllegalArgumentException.class,
//                 () -> calc.isInRegion(point, null),
//                 "Expected exception when region is null");
//     }

//     @Test
//     void testIsInRegionThrowsWhenVerticesIsNull() { // condition when region.getVertices() == null
//         Position point = new Position(0.5, 0.5);
//         Region region = new Region();
//         region.setVertices(null);

//         assertThrows(IllegalArgumentException.class,
//                 () -> calc.isInRegion(point, region),
//                 "Expected exception when vertices list is null");
//     }




//     //throw exception cheecks
//     @Test
//     void testDistanceNullInputsException() {
//         Position p = new Position(-3.19, 55.94);
//         assertThrows(IllegalArgumentException.class, () -> calc.distance(p, null));
//         assertThrows(IllegalArgumentException.class, () -> calc.distance(null, p));
//     }

//     @Test
//     void testIsCloseNullInputsThrowException() {
//         Position p = new Position(0.0, 0.0);
//         assertThrows(IllegalArgumentException.class, () -> calc.isClose(null, p));
//         assertThrows(IllegalArgumentException.class, () -> calc.isClose(p, null));
//     }

//     @Test
//     void testNextPositionNullInputsThrowException() {
//         assertThrows(IllegalArgumentException.class, () -> calc.nextPosition(null, 0.0));
//         Position start = new Position(0.0, 0.0);
//         assertThrows(IllegalArgumentException.class, () -> calc.nextPosition(start, null));
//     }

// }

