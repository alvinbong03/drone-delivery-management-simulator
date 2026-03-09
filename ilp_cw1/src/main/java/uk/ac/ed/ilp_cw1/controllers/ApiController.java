package uk.ac.ed.ilp_cw1.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import uk.ac.ed.ilp_cw1.model.Drone;
import uk.ac.ed.ilp_cw1.model.IsInRegionBody;
import uk.ac.ed.ilp_cw1.model.NextPositionBody;
import uk.ac.ed.ilp_cw1.model.Position;
import uk.ac.ed.ilp_cw1.model.QueryFilter;
import uk.ac.ed.ilp_cw1.model.Region;
import uk.ac.ed.ilp_cw1.model.RestrictedArea;
import uk.ac.ed.ilp_cw1.service.Calculation;
import uk.ac.ed.ilp_cw1.service.IlpDataService;
import uk.ac.ed.ilp_cw1.model.MedDispatchRec;
import uk.ac.ed.ilp_cw1.model.DispatchRequirements;
import uk.ac.ed.ilp_cw1.model.DroneForServicePoint;
import uk.ac.ed.ilp_cw1.model.DronesAvailability;
import uk.ac.ed.ilp_cw1.model.Availability;
import uk.ac.ed.ilp_cw1.model.MedDelivery;
import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse;
import uk.ac.ed.ilp_cw1.service.PathPlannerService;
import uk.ac.ed.ilp_cw1.model.DroneFlightPath;
import uk.ac.ed.ilp_cw1.model.SingleDeliveryPath;


import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.HashMap;

@RestController
@RequestMapping("/api/v1")
public class ApiController {

    private final Calculation calc = new Calculation();

    @Autowired
    private IlpDataService ilpDataService; 

    @Autowired
    private PathPlannerService pathPlannerService;

    // GET /api/v1/uid
    @GetMapping("/uid")
    public ResponseEntity<String> getUid() {
        return ResponseEntity.ok("s2549760");
    }

    @PostMapping("/distanceTo")
    public ResponseEntity<?> distanceTo(@RequestBody Map<String, Position> body) {
        try {
            Position p1 = body.get("position1");
            Position p2 = body.get("position2");

            if (p1 == null || p2 == null || !isValidPosition(p1) || !isValidPosition(p2)) {
                return ResponseEntity.badRequest().build();
            }

            double result = calc.distance(p1, p2);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    //check valid longitude and latitude
    private boolean isValidPosition(Position pos) {
        // check nulls first
        if (pos == null || pos.getLng() == null || pos.getLat() == null) {
            return false;
        }

        return pos.getLng() >= -180 && pos.getLng() <= 180 &&
                pos.getLat() >= -90 && pos.getLat() <= 90;
    }

    @PostMapping("/isCloseTo")
    public ResponseEntity<?> isCloseTo(@RequestBody Map<String, Position> body) {
        try {
            Position p1 = body.get("position1");
            Position p2 = body.get("position2");

            if (!isValidPosition(p1) || !isValidPosition(p2)) {
                return ResponseEntity.badRequest().build();
            }

            boolean result = calc.isClose(p1, p2);
            return ResponseEntity.ok(result); // return true/false
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    @PostMapping("/nextPosition")
    public ResponseEntity<?> nextPosition(@RequestBody NextPositionBody body) {
        try {
            Position start = body.getStart();
            Double angle = body.getAngle();

            // Validate input
            if (!isValidPosition(start) || angle == null) {
                return ResponseEntity.badRequest().build();
            }

            // validate angle matches one of the 16 directions (from general doc)
            if (!isValidAngle(angle)) {
                return ResponseEntity.badRequest().build();
            }

            Position next = calc.nextPosition(start, angle);
            return ResponseEntity.ok(next);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    private boolean isValidAngle(Double angle) {
        if (angle == null) return false;

        // Normalize angle to be 0<angle<360 (and remove negative)
        double normalized = ((angle % 360) + 360) % 360;

        // check for 16 compass headings with 22.5° diff
        double step = 22.5;
        // iterate through each headings
        for (int i = 0; i < 16; i++) {
            double validAngle = i * step;
            // allow small diff for floating point error
            if (Math.abs(normalized - validAngle) < 1e-9) {
                return true;
            }
        }
        return false;
    }

    @PostMapping("/isInRegion")
    public ResponseEntity<?> isInRegion(@RequestBody IsInRegionBody body) {
        try {
            Position position = body.getPosition();
            Region region = body.getRegion();

            // Validate input
            if (!isValidPosition(position) || region == null || region.getVertices() == null || region.getVertices().isEmpty()) {
                return ResponseEntity.badRequest().build();
            }

            // make sure a shape can be form ( at least two vertices )
            if (region.getVertices().size() < 3) {
                return ResponseEntity.badRequest().build();
            }

            // Validate all vertices
            for (Position v : region.getVertices()) {
                if (!isValidPosition(v)) {
                    return ResponseEntity.badRequest().build();
                }
            }

            boolean result = calc.isInRegion(position, region);
            return ResponseEntity.ok(result);

        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    ///////////////////////////////////////////////////////////////////////////////////////////////////////
    /// CW2 Endpoints /////////////////////////////////////////////////////////////////////////////////////
    /// ///////////////////////////////////////////////////////////////////////////////////////////////////
    
    @GetMapping("/dronesWithCooling/{state}")
    public ResponseEntity<List<String>> dronesWithCooling(@PathVariable String state) {
        boolean desiredCooling = Boolean.parseBoolean(state);
    Drone[] drones = ilpDataService.fetchDrones();

    List<String> result = new ArrayList<>();

    if (drones != null) {
        for (Drone d : drones) {
            if (d.getCapability() != null && d.getCapability().isCooling() == desiredCooling) {
                result.add(d.getId());
            }
        }
    }

    return ResponseEntity.ok(result);
    }

    @GetMapping("/droneDetails/{id}")
    public ResponseEntity<?> droneDetails(@PathVariable String id) {
        Drone[] drones = ilpDataService.fetchDrones();

        if (drones != null) {
            for (Drone d : drones) {
                if (d.getId().equals(id)) {
                    // Return the entire Drone JSON exactly as ILP REST outputs it
                return ResponseEntity.ok(d);
                }
            }
        }

    // CW2 requirement: return 404 when drone not found
    return ResponseEntity.status(404).build();
    }

    @GetMapping("/queryAsPath/{attribute}/{value}")
    public ResponseEntity<List<String>> queryAsPath(
            @PathVariable String attribute,
            @PathVariable String value) {

        Drone[] drones = ilpDataService.fetchDrones();
        List<String> result = new ArrayList<>();

        if (drones == null) {
            return ResponseEntity.ok(result); // empty list
        }

        for (Drone drone : drones) {
            if (drone.getCapability() == null) continue;

            switch (attribute) {

                case "cooling":
                    boolean coolingVal = Boolean.parseBoolean(value);
                    if (drone.getCapability().isCooling() == coolingVal) {
                        result.add(drone.getId());
                    }
                    break;

                case "heating":
                    boolean heatingVal = Boolean.parseBoolean(value);
                    if (drone.getCapability().isHeating() == heatingVal) {
                        result.add(drone.getId());
                    }
                    break;
                case "capacity":
                    try {
                        double capVal = Double.parseDouble(value);
                        if (drone.getCapability().getCapacity() == capVal) {
                            result.add(drone.getId());
                        }
                    } catch (Exception ignored) {}
                    break;
                case "maxMoves":
                    try {
                        int maxMovesVal = Integer.parseInt(value);
                        if (drone.getCapability().getMaxMoves() == maxMovesVal) {
                            result.add(drone.getId());
                        }
                    } catch (Exception ignored) {}
                    break;
                case "costPerMove":
                    try {
                        double cpmVal = Double.parseDouble(value);
                        if (drone.getCapability().getCostPerMove() == cpmVal) {
                            result.add(drone.getId());
                        }
                    } catch (Exception ignored) {}
                    break;
                case "costInitial":
                    try {
                        double ciVal = Double.parseDouble(value);
                        if (drone.getCapability().getCostInitial() == ciVal) {
                            result.add(drone.getId());
                        }
                    } catch (Exception ignored) {}
                    break;
                case "costFinal":
                    try {
                        double cfVal = Double.parseDouble(value);
                        if (drone.getCapability().getCostFinal() == cfVal) {
                            result.add(drone.getId());
                        }
                    } catch (Exception ignored) {}
                    break;
                case "name":
                    // Case-sensitive match
                    if (drone.getName().equals(value)) {
                        result.add(drone.getId());
                    }
                    break;
                case "id":
                    // Case-sensitive match
                    if (drone.getId().equals(value)) {
                        result.add(drone.getId());
                    }
                    break;
                default:
                    // Unknown attribute → empty result (general doc requirement)
                    break;
            }
        }

        return ResponseEntity.ok(result);
    }

    @PostMapping("/query")
    public ResponseEntity<List<String>> query(@RequestBody List<QueryFilter> filters) {

        Drone[] drones = ilpDataService.fetchDrones();
        List<String> result = new ArrayList<>();

        if (drones == null || filters == null) {
            return ResponseEntity.ok(result); // empty list
        }

        for (Drone drone : drones) {
            boolean allMatch = true;

            for (QueryFilter f : filters) {
                if (!matchesFilter(drone, f)) {
                    allMatch = false;
                    break;
                }
            }

            if (allMatch) {
                result.add(drone.getId());
            }
        }

        return ResponseEntity.ok(result);
    }

    // helper function for /query endpoint
    private boolean matchesFilter(Drone d, QueryFilter f) {

        String attr = f.getAttribute();
        String op   = f.getOperator();
        String val  = f.getValue();

        if (d.getCapability() == null) return false;

        try {
            switch (attr) {

                case "cooling": {
                    boolean droneVal = d.getCapability().isCooling();
                    boolean filterVal = Boolean.parseBoolean(val);
                    return compareBoolean(droneVal, filterVal, op);
                }

                case "heating": {
                    boolean droneVal = d.getCapability().isHeating();
                    boolean filterVal = Boolean.parseBoolean(val);
                    return compareBoolean(droneVal, filterVal, op);
                }

                case "capacity": {
                    double droneVal = d.getCapability().getCapacity();
                    double filterVal = Double.parseDouble(val);
                    return compareDouble(droneVal, filterVal, op);
                }

                case "maxMoves": {
                    int droneVal = d.getCapability().getMaxMoves();
                    int filterVal = Integer.parseInt(val);
                    return compareInt(droneVal, filterVal, op);
                }

                case "costPerMove": {
                    double droneVal = d.getCapability().getCostPerMove();
                    double filterVal = Double.parseDouble(val);
                    return compareDouble(droneVal, filterVal, op);
                }

                case "costInitial": {
                    double droneVal = d.getCapability().getCostInitial();
                    double filterVal = Double.parseDouble(val);
                    return compareDouble(droneVal, filterVal, op);
                }

                case "costFinal": {
                    double droneVal = d.getCapability().getCostFinal();
                    double filterVal = Double.parseDouble(val);
                    return compareDouble(droneVal, filterVal, op);
                }

                case "name": {
                    return compareString(d.getName(), val, op);
                }

                case "id": {
                    return compareString(d.getId(), val, op);
                }

                default:
                    return false; // unknown attribute → ignore (general doc)
            }

        } catch (Exception e) {
            return false; // parsing failure → condition fails
        }
    }

    //helper functions for comparisons
    //compare boolean
    private boolean compareBoolean(boolean droneVal, boolean filterVal, String op) {
        switch (op) {
            case "=":  return droneVal == filterVal;
            case "!=": return droneVal != filterVal;
            default:   return false; // < or > not valid
        }
    }
    //compare int
    private boolean compareInt(int droneVal, int filterVal, String op) {
        switch (op) {
            case "=":  return droneVal == filterVal;
            case "!=": return droneVal != filterVal;
            case "<":  return droneVal < filterVal;
            case ">":  return droneVal > filterVal;
            default:   return false;
        }
    }
//compare double
    private boolean compareDouble(double droneVal, double filterVal, String op) {
        switch (op) {
            case "=":  return droneVal == filterVal;
            case "!=": return droneVal != filterVal;
            case "<":  return droneVal < filterVal;
            case ">":  return droneVal > filterVal;
            default:   return false;
        }
    }

    //compare string
    private boolean compareString(String droneVal, String filterVal, String op) {
        switch (op) {
            case "=":  return droneVal.equals(filterVal);   // strict, case-sensitive
            case "!=": return !droneVal.equals(filterVal);
            default:   return false; 
        }
    }

    @PostMapping("/queryAvailableDrones")
    public ResponseEntity<List<String>> queryAvailableDrones(
            @RequestBody List<MedDispatchRec> dispatches) {

        List<String> result = new ArrayList<>();

        // Empty or null input → empty list (spec doesn’t say 400)
        if (dispatches == null || dispatches.isEmpty()) {
            return ResponseEntity.ok(result);
        }

        Drone[] drones = ilpDataService.fetchDrones();
        DroneForServicePoint[] dfsps = ilpDataService.fetchDronesForServicePoints();

        if (drones == null || dfsps == null) {
            return ResponseEntity.ok(result);
        }

        // Build availability map: droneId -> list of time windows
        Map<String, List<AvailabilityWindow>> availabilityMap = buildAvailabilityMap(dfsps);

        // For each drone, check if it can handle ALL dispatches (AND-joined)
        outer:
        for (Drone drone : drones) {

            List<AvailabilityWindow> windows = availabilityMap.get(drone.getId());
            if (windows == null || windows.isEmpty()) {
                continue; // no availability at all
            }

            for (MedDispatchRec rec : dispatches) {
                if (!canHandleDispatch(drone, windows, rec)) {
                    // if it fails for ANY record, this drone is not acceptable
                    continue outer;
                }
            }

            // Passed all records → add ID to result (case-sensitive)
            result.add(drone.getId());
        }

        return ResponseEntity.ok(result);
    }

    // Small helper class for easier time comparisons
    private static class AvailabilityWindow {
        private final DayOfWeek dayOfWeek;
        private final LocalTime from;
        private final LocalTime until;

        private AvailabilityWindow(DayOfWeek dayOfWeek, LocalTime from, LocalTime until) {
            this.dayOfWeek = dayOfWeek;
            this.from = from;
            this.until = until;
        }
    }

    // Build map droneId -> list of availability windows (ignoring servicePointId)
    private Map<String, List<AvailabilityWindow>> buildAvailabilityMap(DroneForServicePoint[] dfsps) {
        Map<String, List<AvailabilityWindow>> map = new HashMap<>();

        if (dfsps == null) {
            return map;
        }

        for (DroneForServicePoint dfsp : dfsps) {
            if (dfsp == null || dfsp.getDrones() == null) continue;

            for (DronesAvailability da : dfsp.getDrones()) {
                if (da == null || da.getId() == null || da.getAvailability() == null) continue;

                List<AvailabilityWindow> list =
                        map.computeIfAbsent(da.getId(), k -> new ArrayList<>());

                for (Availability av : da.getAvailability()) {
                    if (av == null) continue;
                    try {
                        DayOfWeek dow = DayOfWeek.valueOf(av.getDayOfWeek());
                        LocalTime from = LocalTime.parse(av.getFrom());
                        LocalTime until = LocalTime.parse(av.getUntil());
                        list.add(new AvailabilityWindow(dow, from, until));
                    } catch (Exception e) {
                        // Ignore malformed availability entries
                    }
                }
            }
        }

        return map;
    }

    // Check if a specific drone can handle ONE MedDispatchRec
    private boolean canHandleDispatch(Drone drone,
                                      List<AvailabilityWindow> windows,
                                      MedDispatchRec rec) {

        if (drone == null || drone.getCapability() == null ||
                rec == null || rec.getRequirements() == null) {
            return false;
        }

        DispatchRequirements req = rec.getRequirements();

        // ----- capability checks -----

        // capacity is required in the requirements
        if (req.getCapacity() == null) {
            return false;
        }
        if (drone.getCapability().getCapacity() < req.getCapacity()) {
            return false;
        }

        // cooling/heating: optional, default false
        boolean needCooling = Boolean.TRUE.equals(req.getCooling());
        boolean needHeating = Boolean.TRUE.equals(req.getHeating());

        if (needCooling && !drone.getCapability().isCooling()) {
            return false;
        }
        if (needHeating && !drone.getCapability().isHeating()) {
            return false;
        }

        // “Either/or" rule: if both requested, require both features
        if (needCooling && needHeating) {
            if (!(drone.getCapability().isCooling() && drone.getCapability().isHeating())) {
                return false;
            }
        }

        // ----- very simple maxCost check -----
        // Assumption: for this filtering step, it is enough to ensure that
        // even the *minimum* possible cost (initial + final) does not
        // already exceed maxCost. Detailed path costs are for later CW parts.
        if (req.getMaxCost() != null) {
            double minCostPerDelivery =
                    drone.getCapability().getCostInitial() + drone.getCapability().getCostFinal(); // costInitial + costFinal <= maxCost
            if (minCostPerDelivery > req.getMaxCost()) { // costInitial + costFinal <= maxCost
                return false;
            }
        }

        // ----- availability check -----

        if (rec.getDate() == null || rec.getTime() == null) {
            return false;
        }

        DayOfWeek dow;
        LocalTime dispatchTime;

        try {
            dow = LocalDate.parse(rec.getDate()).getDayOfWeek();

            // Supports both "HH:mm" and "HH:mm:ss"
            String timeStr = rec.getTime();
            if (timeStr.length() == 5) { // "HH:mm"
                timeStr = timeStr + ":00";
            }
            dispatchTime = LocalTime.parse(timeStr);
        } catch (DateTimeParseException e) {
            return false;
        }

        for (AvailabilityWindow w : windows) {
            if (w.dayOfWeek == dow &&
                !dispatchTime.isBefore(w.from) &&
                !dispatchTime.isAfter(w.until)) {
                // Found an availability window that covers this dispatch
                return true;
            }
        }

        // No matching availability
        return false;
    }

   // --- calcDeliveryPath ---

    @PostMapping("/calcDeliveryPath")
    public ResponseEntity<CalcDeliveryPathResponse> calcDeliveryPath(
            @RequestBody List<MedDispatchRec> dispatches) {

        // Empty input → valid but produces empty output
        if (dispatches == null || dispatches.isEmpty()) {
            CalcDeliveryPathResponse empty = new CalcDeliveryPathResponse();
            empty.setTotalCost(0.0);
            empty.setTotalMoves(0);
            empty.setDronePaths(new ArrayList<>());
            return ResponseEntity.ok(empty);
        }

        // Convert MedDispatchRec → MedDelivery (including delivery coordinates)
        List<MedDelivery> deliveries = new ArrayList<>();
        for (MedDispatchRec rec : dispatches) {
            if (rec == null) continue;

            MedDelivery d = new MedDelivery();
            d.setId(rec.getId());
            d.setDate(rec.getDate());
            d.setTime(rec.getTime());
            d.setRequirements(rec.getRequirements());
            d.setLocation(rec.getDelivery());   // <-- IMPORTANT: use the "delivery" field

            deliveries.add(d);
        }

        // Call path planner
        CalcDeliveryPathResponse response = pathPlannerService.planDeliveries(deliveries);

        return ResponseEntity.ok(response);
    }

    @PostMapping({"/calcDeliveryPathAsGeoJson", "/calcDeliveryPathForGeoJson"})
    public ResponseEntity<Map<String, Object>> calcDeliveryPathAsGeoJson(
            @RequestBody List<MedDispatchRec> dispatches) {

        // Convert MedDispatchRec -> MedDelivery (same as calcDeliveryPath)
        List<MedDelivery> deliveries = new ArrayList<>();
        if (dispatches != null) {
            for (MedDispatchRec rec : dispatches) {
                if (rec == null) continue;

                MedDelivery d = new MedDelivery();
                d.setId(rec.getId());
                d.setDate(rec.getDate());
                d.setTime(rec.getTime());
                d.setRequirements(rec.getRequirements());
                d.setLocation(rec.getDelivery());   // use "delivery" coordinates

                deliveries.add(d);
            }
        }

        // Get the detailed paths from the planner
        CalcDeliveryPathResponse pathResponse = pathPlannerService.planDeliveries(deliveries);

        // Base GeoJSON FeatureCollection
        Map<String, Object> featureCollection = new HashMap<>();
        featureCollection.put("type", "FeatureCollection");
        List<Map<String, Object>> features = new ArrayList<>();
        featureCollection.put("features", features);

        if (pathResponse == null || pathResponse.getDronePaths() == null) {
            // No paths → empty FeatureCollection
            return ResponseEntity.ok(featureCollection);
        }

        //Build a lookup of droneId -> Drone to compute costs
        Drone[] drones = ilpDataService.fetchDrones();
        Map<String, Drone> droneById = new HashMap<>();
        if (drones != null) {
            for (Drone d : drones) {
                if (d != null && d.getId() != null) {
                    droneById.put(d.getId(), d);
                }
            }
        }

        //For each drone, build one GeoJSON Feature
        for (DroneFlightPath dfp : pathResponse.getDronePaths()) {
            if (dfp == null || dfp.getDroneId() == null || dfp.getDeliveries() == null) {
                continue;
            }

            List<List<Double>> coordinates = new ArrayList<>();
            List<String> deliveryIds = new ArrayList<>();
            int totalMoves = 0;
            double totalDistance = 0.0;

            Position lastPos = null;

            for (SingleDeliveryPath sdp : dfp.getDeliveries()) {
                if (sdp == null || sdp.getFlightPath() == null || sdp.getFlightPath().isEmpty()) {
                    continue;
                }

                // Collect delivery ids (ignore null → return flights)
                if (sdp.getDeliveryId() != null) {
                    deliveryIds.add(String.valueOf(sdp.getDeliveryId()));
                }

                List<Position> pts = sdp.getFlightPath();

                // Moves for this segment = positions - 1
                if (pts.size() > 1) {
                    totalMoves += pts.size() - 1;
                }

                // Flatten all coordinates and accumulate distance
                for (Position p : pts) {
                    if (p == null || p.getLng() == null || p.getLat() == null) {
                        continue;
                    }

                    if (lastPos != null) {
                        // uses same Calculation as CW1 (0.00015 step length)
                        totalDistance += calc.distance(lastPos, p);
                    }

                    List<Double> coord = new ArrayList<>(2);
                    coord.add(p.getLng()); // [lng, lat] as required by GeoJSON
                    coord.add(p.getLat());
                    coordinates.add(coord);

                    lastPos = p;
                }
            }

            // Compute total cost for this drone
            double totalCost = 0.0;
            Drone drone = droneById.get(dfp.getDroneId());
            if (drone != null && drone.getCapability() != null) {
                int numDeliveriesForDrone = deliveryIds.size();
                double costInitial = drone.getCapability().getCostInitial();
                double costFinal = drone.getCapability().getCostFinal();
                double costPerMove = drone.getCapability().getCostPerMove();

                // Same model as PathPlannerService: init+final per delivery, costPerMove per move
                totalCost = numDeliveriesForDrone * (costInitial + costFinal)
                        + totalMoves * costPerMove;
            }

            //Build GeoJSON feature for this drone
            Map<String, Object> geometry = new HashMap<>();
            geometry.put("type", "LineString");
            geometry.put("coordinates", coordinates);

            Map<String, Object> props = new HashMap<>();
            props.put("droneId", dfp.getDroneId());
            props.put("totalDistance", totalDistance);
            props.put("totalMoves", totalMoves);
            props.put("totalCost", totalCost);
            props.put("deliveryIds", deliveryIds);

            Map<String, Object> feature = new HashMap<>();
            feature.put("type", "Feature");
            feature.put("geometry", geometry);
            feature.put("properties", props);

            features.add(feature);
        }

        // Add restricted areas as polygons
        RestrictedArea[] restrictedAreas = ilpDataService.fetchRestrictedAreas();

        if (restrictedAreas != null) {
            for (RestrictedArea ra : restrictedAreas) {

                if (ra == null || ra.getVertices() == null || ra.getVertices().isEmpty())
                    continue;

                List<List<Double>> ring = new ArrayList<>();

                for (Position v : ra.getVertices()) {
                    if (v != null && v.getLng() != null && v.getLat() != null) {
                        ring.add(Arrays.asList(v.getLng(), v.getLat()));
                    }
                }

                // close polygon if needed
                if (!ring.isEmpty() &&
                    !ring.get(0).equals(ring.get(ring.size() - 1))) {
                    ring.add(ring.get(0));
                }

                List<Object> polygonCoords = new ArrayList<>();
                polygonCoords.add(ring);

                Map<String, Object> geom = new HashMap<>();
                geom.put("type", "Polygon");
                geom.put("coordinates", polygonCoords);

                Map<String, Object> props = new HashMap<>();
                props.put("type", "restrictedArea");
                props.put("id", ra.getId());

                Map<String, Object> f = new HashMap<>();
                f.put("type", "Feature");
                f.put("geometry", geom);
                f.put("properties", props);

                features.add(f);
            }
        }

        return ResponseEntity.ok(featureCollection);
    }
}



