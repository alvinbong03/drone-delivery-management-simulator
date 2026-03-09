package uk.ac.ed.ilp_cw1.simulation.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.ilp_cw1.model.DispatchRequirements;
import uk.ac.ed.ilp_cw1.model.MedDelivery;
import uk.ac.ed.ilp_cw1.model.Position;
import uk.ac.ed.ilp_cw1.model.ServicePoint;
import uk.ac.ed.ilp_cw1.service.IlpDataService;
import uk.ac.ed.ilp_cw1.simulation.model.DeliveryPattern;
import uk.ac.ed.ilp_cw1.simulation.model.SimulationRequest;
import uk.ac.ed.ilp_cw1.simulation.model.TimeSlot;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Generates synthetic deliveries for CW3 simulations from a SimulationRequest.
 *
 * We:
 *  - choose positions around existing service points
 *  - set simple, permissive DispatchRequirements
 *  - choose time-of-day from TimeSlot
 */
@Service
public class DeliveryGenerator {

    private final IlpDataService ilpDataService;
    private final Random random = new Random(42); // deterministic for repeatability

    public DeliveryGenerator(IlpDataService ilpDataService) {
        this.ilpDataService = ilpDataService;
    }

    /**
     * Main entry point: create a list of MedDelivery for the given request.
     */
    public List<MedDelivery> generateDeliveries(SimulationRequest request) {

        List<MedDelivery> result = new ArrayList<>();

        if (request == null || request.getNumberOfDeliveries() <= 0) {
            return result;
        }

        ServicePoint[] servicePoints = ilpDataService.fetchServicePoints();
        if (servicePoints == null || servicePoints.length == 0) {
            // If we have no service points, we cannot generate realistic deliveries.
            return result;
        }

        int n = request.getNumberOfDeliveries();
        DeliveryPattern pattern = request.getPattern();
        if (pattern == null) {
            pattern = DeliveryPattern.CLUSTERED;
        }

        TimeSlot slot = request.getTimeSlot();
        if (slot == null) {
            slot = TimeSlot.MIDDAY;
        }

        String dateStr = LocalDate.now().toString();
        String timeStr = timeFromSlot(slot);

        for (int i = 0; i < n; i++) {
            // Round-robin over service points as base
            ServicePoint baseSp = servicePoints[i % servicePoints.length];
            Position basePos = baseSp.getLocation();
            if (basePos == null || basePos.getLat() == null || basePos.getLng() == null) {
                continue; // skip invalid base
            }

            Position deliveryPos = generatePositionAround(basePos, pattern, i, n);

            MedDelivery md = new MedDelivery();
            md.setId(i + 1);
            md.setDate(dateStr);
            md.setTime(timeStr);
            md.setLocation(deliveryPos);

            DispatchRequirements req = new DispatchRequirements();
            // Capacity 0.0 means "any drone with non-negative capacity is fine" (your CW2 logic).
            req.setCapacity(0.0);
            req.setCooling(null);  // no cooling requirement
            req.setHeating(null);  // no heating requirement
            req.setMaxCost(null);  // no max cost constraint
            md.setRequirements(req);

            result.add(md);
        }

        return result;
    }

    /**
     * Map TimeSlot to a representative time-of-day.
     */
    private String timeFromSlot(TimeSlot slot) {
        switch (slot) {
            case MORNING:
                return "09:00:00";
            case MIDDAY:
                return "13:00:00";
            case EVENING:
                return "18:00:00";
            default:
                return "12:00:00";
        }
    }

    /**
     * Generate a delivery position around a base position, depending on pattern.
     */
    private Position generatePositionAround(Position base,
                                            DeliveryPattern pattern,
                                            int index,
                                            int total) {

        double baseLat = base.getLat();
        double baseLng = base.getLng();

        // We use small deltas in degrees; rough proportional to distance.
        double maxRadius;
        switch (pattern) {
            case CLUSTERED:
                maxRadius = 0.001;  // ~100m
                break;
            case SPREAD:
                maxRadius = 0.01;   // ~1km
                break;
            case SHORT:
                maxRadius = 0.002;  // short hops
                break;
            case MEDIUM:
                maxRadius = 0.004;
                break;
            case LONG:
                maxRadius = 0.008;
                break;
            default:
                maxRadius = 0.002;
                break;
        }

        // Deterministic but "randomised" using index and RNG
        double angle = 2.0 * Math.PI * (index / (double) Math.max(1, total));
        double radius = random.nextDouble() * maxRadius;

        double offsetLat = radius * Math.sin(angle);
        double offsetLng = radius * Math.cos(angle);

        Position p = new Position();
        p.setLat(baseLat + offsetLat);
        p.setLng(baseLng + offsetLng);
        return p;
    }
}
