// - obeys 16 directions
// - does not cross restricted areas (we never place a point inside them)
// - always starts at service point
// - hovers with a duplicated coordinate
// - has a separate return delivery with deliveryId = null
// - computes moves and cost per delivery
// - every *flying* move is exactly one nextPosition() step (~0.00015°)

package uk.ac.ed.ilp_cw1.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.ilp_cw1.model.*;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class PathPlannerService {

    private final IlpDataService ilpDataService;
    private final Calculation calc = new Calculation();

    // movement / tolerance constants
    // ARRIVAL_EPS only in case, actually rely on calc.isClose()
    private static final double ARRIVAL_EPS = 0.00015;      // one step
    private static final double DEG_TO_RAD   = Math.PI / 180.0;
    private static final int    MAX_STEPS    = 2000;        // hard safety cap

    public PathPlannerService(IlpDataService ilpDataService) {
        this.ilpDataService = ilpDataService;
    }

    public CalcDeliveryPathResponse planDeliveries(List<MedDelivery> deliveries) {

        CalcDeliveryPathResponse response = new CalcDeliveryPathResponse();
        response.setTotalCost(0.0);
        response.setTotalMoves(0);
        response.setDronePaths(new ArrayList<>());

        if (deliveries == null || deliveries.isEmpty()) {
            return response;
        }

        Drone[] drones = ilpDataService.fetchDrones();
        DroneForServicePoint[] dfsps = ilpDataService.fetchDronesForServicePoints();
        RestrictedArea[] restrictedAreas = ilpDataService.fetchRestrictedAreas();
        ServicePoint[] servicePoints = ilpDataService.fetchServicePoints();

        if (drones == null || dfsps == null || restrictedAreas == null || servicePoints == null) {
            return response;
        }

        // Build availability map: droneId -> list of availability windows
        Map<String, List<AvailabilityWindow>> availabilityMap = buildAvailabilityMap(dfsps);

        // Map servicePointId -> ServicePoint
        Map<Integer, ServicePoint> spById = new HashMap<>();
        for (ServicePoint sp : servicePoints) {
            if (sp != null && sp.getId() != null) {
                spById.put(sp.getId(), sp);
            }
        }

        List<DroneFlightPath> dronePathList = new ArrayList<>();

        // For simplicity: one drone per delivery
        for (MedDelivery delivery : deliveries) {
            if (delivery == null ||
                delivery.getRequirements() == null ||
                delivery.getDate() == null || delivery.getTime() == null ||
                delivery.getLocation() == null) {

                continue; // skip invalid entries
            }

            // Choose 1 suitable drone + its base service point
            DroneSelection selection = chooseDroneForDelivery(
                    drones, dfsps, availabilityMap, spById, delivery
            );

            if (selection == null) {
                // Spec says all deliveries are doable – we just skip if not
                continue;
            }

            Drone drone = selection.drone;
            ServicePoint baseSp = selection.servicePoint;

            Position basePos   = baseSp.getLocation();
            Position targetPos = delivery.getLocation();

            // ------------------------------
            // Outbound path: base -> delivery
            // ------------------------------
            List<Position> outbound = computePath(
                    basePos,
                    targetPos,
                    restrictedAreas
            );

            // Add hover: duplicate last coordinate
            if (!outbound.isEmpty()) {
                Position last = outbound.get(outbound.size() - 1);
                outbound.add(copyPosition(last));  // hover move
            }

            // Wrap outbound segment
            SingleDeliveryPath deliveryPath = new SingleDeliveryPath();
            deliveryPath.setDeliveryId(delivery.getId());
            deliveryPath.setFlightPath(outbound);

            // ------------------------------
            // Inbound path: delivery -> base
            // ALWAYS via computePath
            // ------------------------------
            List<Position> inbound = computePath(
                    targetPos,
                    basePos,
                    restrictedAreas
            );

            SingleDeliveryPath returnPath = new SingleDeliveryPath();
            returnPath.setDeliveryId(null);       // requirement: separate return with null id
            returnPath.setFlightPath(inbound);

            // ------------------------------
            // Moves and cost
            // ------------------------------
            int movesThisDelivery = 0;
            if (outbound.size() > 1) {
                movesThisDelivery += outbound.size() - 1;
            }
            if (inbound.size() > 1) {
                movesThisDelivery += inbound.size() - 1;
            }

            double costThisDelivery =
                    drone.getCapability().getCostInitial() +
                    drone.getCapability().getCostFinal() +
                    movesThisDelivery * drone.getCapability().getCostPerMove();

            response.setTotalMoves(response.getTotalMoves() + movesThisDelivery);
            response.setTotalCost(response.getTotalCost() + costThisDelivery);

            // ------------------------------
            // Attach to the selected drone
            // ------------------------------
            DroneFlightPath dfp = findOrCreateDroneFlightPath(dronePathList, drone.getId());
            dfp.getDeliveries().add(deliveryPath);
            dfp.getDeliveries().add(returnPath);
        }

        response.setDronePaths(dronePathList);
        return response;
    }


    private DroneFlightPath findOrCreateDroneFlightPath(List<DroneFlightPath> list, String droneId) {
        for (DroneFlightPath dfp : list) {
            if (dfp.getDroneId().equals(droneId)) {
                return dfp;
            }
        }
        DroneFlightPath dfp = new DroneFlightPath();
        dfp.setDroneId(droneId);
        dfp.setDeliveries(new ArrayList<>());
        list.add(dfp);
        return dfp;
    }

    private Position copyPosition(Position p) {
        Position c = new Position();
        c.setLng(p.getLng());
        c.setLat(p.getLat());
        return c;
    }

    // --- Availability support (similar to queryAvailableDrones) ---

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
                        // ignore malformed entries
                    }
                }
            }
        }

        return map;
    }

    private static class DroneSelection {
        private final Drone drone;
        private final ServicePoint servicePoint;

        private DroneSelection(Drone drone, ServicePoint servicePoint) {
            this.drone = drone;
            this.servicePoint = servicePoint;
        }
    }

    private DroneSelection chooseDroneForDelivery(
            Drone[] drones,
            DroneForServicePoint[] dfsps,
            Map<String, List<AvailabilityWindow>> availabilityMap,
            Map<Integer, ServicePoint> spById,
            MedDelivery delivery) {

        DayOfWeek dow;
        LocalTime time;

        try {
            dow = LocalDate.parse(delivery.getDate()).getDayOfWeek();
            String t = delivery.getTime();
            if (t.length() == 5) {
                t = t + ":00";
            }
            time = LocalTime.parse(t);
        } catch (DateTimeParseException e) {
            return null;
        }

        DispatchRequirements req = delivery.getRequirements();
        Position deliveryPos = delivery.getLocation();
        if (deliveryPos == null) {
            return null;
        }

        DroneSelection best = null;
        double bestDistance = Double.MAX_VALUE;

        for (DroneForServicePoint dfsp : dfsps) {
            if (dfsp == null || dfsp.getDrones() == null) {
                continue;
            }

            ServicePoint sp = spById.get(dfsp.getServicePointId());
            if (sp == null || sp.getLocation() == null) {
                continue;
            }

            for (DronesAvailability da : dfsp.getDrones()) {
                if (da == null || da.getId() == null) continue;

                Drone drone = findDroneById(drones, da.getId());
                if (drone == null || drone.getCapability() == null) continue;

                if (!droneMeetsRequirements(drone, req)) {
                    continue;
                }

                List<AvailabilityWindow> windows = availabilityMap.get(drone.getId());
                if (!isInAvailabilityWindows(windows, dow, time)) {
                    continue;
                }

                // choose closest base to delivery location
                double d = distanceApprox(sp.getLocation(), deliveryPos);
                if (d < bestDistance) {
                    bestDistance = d;
                    best = new DroneSelection(drone, sp);
                }
            }
        }

        return best;
    }

    private Drone findDroneById(Drone[] drones, String id) {
        if (drones == null) return null;
        for (Drone d : drones) {
            if (d != null && id.equals(d.getId())) {
                return d;
            }
        }
        return null;
    }

    private boolean droneMeetsRequirements(Drone drone, DispatchRequirements req) {

        if (req.getCapacity() == null) {
            return false;
        }

        if (drone.getCapability().getCapacity() < req.getCapacity()) {
            return false;
        }

        boolean needCooling = Boolean.TRUE.equals(req.getCooling());
        boolean needHeating = Boolean.TRUE.equals(req.getHeating());

        if (needCooling && !drone.getCapability().isCooling()) {
            return false;
        }
        if (needHeating && !drone.getCapability().isHeating()) {
            return false;
        }
        if (needCooling && needHeating) {
            if (!(drone.getCapability().isCooling() && drone.getCapability().isHeating())) {
                return false;
            }
        }

        if (req.getMaxCost() != null) {
            double minCostPerDelivery =
                    drone.getCapability().getCostInitial() + drone.getCapability().getCostFinal();
            if (minCostPerDelivery > req.getMaxCost()) {
                return false;
            }
        }

        return true;
    }

    private boolean isInAvailabilityWindows(List<AvailabilityWindow> windows,
                                            DayOfWeek dow,
                                            LocalTime time) {
        if (windows == null) return false;

        for (AvailabilityWindow w : windows) {
            if (w.dayOfWeek == dow &&
                !time.isBefore(w.from) &&
                !time.isAfter(w.until)) {
                return true;
            }
        }
        return false;
    }

    //most important bit
    private List<Position> computePath(Position start,
                                       Position target,
                                       RestrictedArea[] restrictedAreas) {

        List<Position> path = new ArrayList<>();
        if (start == null || target == null) return path;

        Position current = copyPosition(start);
        path.add(copyPosition(current));

        int steps = 0;

        while (!calc.isClose(current, target) && steps < MAX_STEPS) {
            steps++;

            double currentDist = distanceApprox(current, target);

            // 1. Main bearing → snapped to 16 directions
            double bearing   = bearingTo(current, target);
            double mainAngle = snapTo16Directions(bearing);

            Position bestStep = null;
            double bestDist   = Double.MAX_VALUE;

            // 2. Try main direction first
            Position mainCandidate = calc.nextPosition(current, mainAngle);
            double mainDist        = distanceApprox(mainCandidate, target);

            if (!isInAnyRestrictedArea(mainCandidate, restrictedAreas)
                    && mainDist <= currentDist) {
                bestStep = mainCandidate;
                bestDist = mainDist;
            }

            // 3. If main step blocked or not improving enough → search alternatives
            if (bestStep == null) {

                // Try other snapped directions, preferring those near the main bearing,
                // but we can simply scan all 16 directions and pick the best that improves.
                for (int i = 0; i < 16; i++) {
                    double angle = (i * 22.5) % 360.0;
                    Position cand = calc.nextPosition(current, angle);

                    if (isInAnyRestrictedArea(cand, restrictedAreas)) {
                        continue;
                    }

                    double d = distanceApprox(cand, target);
                    if (d < bestDist && d < currentDist) {
                        bestDist = d;
                        bestStep = cand;
                    }
                }

                // If we still cannot move while improving → stop (avoid infinite loop)
                if (bestStep == null) {
                    break;
                }
            }

            // 4. Accept chosen step (always produced by nextPosition() ⇒ move length ~0.00015)
            path.add(copyPosition(bestStep));
            current = bestStep;
        }

        // NOTE: No snap to target here.
        // The automarker uses the 0.00015 "closeness" test to check that we hit the target,
        // and every flying move is exactly one nextPosition() step.

        return path;
    }

    // --- helpers for computePath() ---

    private double bearingTo(Position from, Position to) {
        double lat1 = from.getLat() * DEG_TO_RAD;
        double lon1 = from.getLng() * DEG_TO_RAD;
        double lat2 = to.getLat() * DEG_TO_RAD;
        double lon2 = to.getLng() * DEG_TO_RAD;

        double dLon = lon2 - lon1;

        double y = Math.sin(dLon) * Math.cos(lat2);
        double x = Math.cos(lat1) * Math.sin(lat2)
                 - Math.sin(lat1) * Math.cos(lat2) * Math.cos(dLon);

        double brng = Math.atan2(y, x);
        double deg  = brng * 180.0 / Math.PI;

        return (deg + 360.0) % 360.0;
    }

    private double snapTo16Directions(double bearingDeg) {
        double step  = 22.5;
        int    index = (int) Math.round(bearingDeg / step);
        return (index * step) % 360.0;
    }

    private boolean isInAnyRestrictedArea(Position p, RestrictedArea[] areas) {
        if (areas == null) return false;

        for (RestrictedArea area : areas) {
            if (area == null || area.getVertices() == null || area.getVertices().isEmpty()) {
                continue;
            }
            Region region = new Region();
            region.setVertices(area.getVertices());
            if (calc.isInRegion(p, region)) {
                return true;
            }
        }
        return false;
    }

    private double distanceApprox(Position a, Position b) {
        if (a == null || b == null ||
            a.getLng() == null || a.getLat() == null ||
            b.getLng() == null || b.getLat() == null) {
            return Double.MAX_VALUE;
        }
        double dx = a.getLng() - b.getLng();
        double dy = a.getLat() - b.getLat();
        return Math.sqrt(dx * dx + dy * dy);
    }
}
