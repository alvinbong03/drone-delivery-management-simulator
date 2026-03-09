package uk.ac.ed.ilp_cw1.simulation.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse;
import uk.ac.ed.ilp_cw1.model.Drone;
import uk.ac.ed.ilp_cw1.model.DroneForServicePoint;
import uk.ac.ed.ilp_cw1.model.DronesAvailability;
import uk.ac.ed.ilp_cw1.model.MedDelivery;
import uk.ac.ed.ilp_cw1.model.RestrictedArea;
import uk.ac.ed.ilp_cw1.model.ServicePoint;
import uk.ac.ed.ilp_cw1.service.IlpDataService;
import uk.ac.ed.ilp_cw1.service.PathPlannerService;

import java.util.*;

/**
 * Adapter around the existing CW2 PathPlannerService.
 *
 * - Baseline run: uses the normal Spring-injected PathPlannerService (no changes).
 * - Outage scenario: wraps IlpDataService with a scenario-specific copy
 *   where selected drones are removed from Drone[] and DroneForServicePoint[].
 */
@Service
public class Cw2RoutingAdapter {

    private final IlpDataService ilpDataService;
    private final PathPlannerService baselinePlanner;

    public Cw2RoutingAdapter(IlpDataService ilpDataService,
                             PathPlannerService baselinePlanner) {
        this.ilpDataService = ilpDataService;
        this.baselinePlanner = baselinePlanner;
    }

    /**
     * Run the baseline CW2 planner with the unmodified ILP data.
     */
    public CalcDeliveryPathResponse runBaseline(List<MedDelivery> deliveries) {
        return baselinePlanner.planDeliveries(deliveries);
    }

    /**
     * Run a scenario where some drones are offline (outage).
     *
     * We:
     *  - fetch current ILP data (drones, dfsps, restrictedAreas, servicePoints)
     *  - build filtered copies that exclude offline drones
     *  - construct a dedicated PathPlannerService using a scenario-specific IlpDataService
     *  - run the planner and return the result
     */
    public CalcDeliveryPathResponse runOutageScenario(List<MedDelivery> deliveries,
                                                      Collection<String> offlineDroneIds) {

        // If no offline drones are specified, just run baseline
        if (offlineDroneIds == null || offlineDroneIds.isEmpty()) {
            return runBaseline(deliveries);
        }

        // Fetch original data
        Drone[] drones = ilpDataService.fetchDrones();
        DroneForServicePoint[] dfsps = ilpDataService.fetchDronesForServicePoints();
        RestrictedArea[] restrictedAreas = ilpDataService.fetchRestrictedAreas();
        ServicePoint[] servicePoints = ilpDataService.fetchServicePoints();

        // If any crucial data is missing, fall back to baseline behaviour
        if (drones == null || dfsps == null || restrictedAreas == null || servicePoints == null) {
            return runBaseline(deliveries);
        }

        Set<String> offlineSet = new HashSet<>(offlineDroneIds);

        // --- Filter drones ----------------------------------------------------

        List<Drone> filteredDroneList = new ArrayList<>();
        for (Drone d : drones) {
            if (d == null) continue;
            if (!offlineSet.contains(d.getId())) {
                filteredDroneList.add(d);
            }
        }
        Drone[] filteredDrones = filteredDroneList.toArray(new Drone[0]);

        // --- Filter DroneForServicePoint entries ------------------------------

        List<DroneForServicePoint> filteredDfspList = new ArrayList<>();
        for (DroneForServicePoint dfsp : dfsps) {
            if (dfsp == null) continue;

            List<DronesAvailability> originalDrones = dfsp.getDrones();
            if (originalDrones == null) {
                // Keep the service point with an empty list (per Option A)
                DroneForServicePoint copy = new DroneForServicePoint();
                copy.setServicePointId(dfsp.getServicePointId());
                copy.setDrones(new ArrayList<>());
                filteredDfspList.add(copy);
                continue;
            }

            List<DronesAvailability> newDronesForSp = new ArrayList<>();
            for (DronesAvailability da : originalDrones) {
                if (da == null) continue;
                if (!offlineSet.contains(da.getId())) {
                    newDronesForSp.add(da);
                }
            }

            // Per Option A: keep the service point even if no drones remain
            DroneForServicePoint copy = new DroneForServicePoint();
            copy.setServicePointId(dfsp.getServicePointId());
            copy.setDrones(newDronesForSp);
            filteredDfspList.add(copy);
        }

        DroneForServicePoint[] filteredDfsp =
                filteredDfspList.toArray(new DroneForServicePoint[0]);

        // --- Build scenario-specific IlpDataService ---------------------------

        ScenarioIlpDataService scenarioDataService = new ScenarioIlpDataService(
                filteredDrones,
                filteredDfsp,
                restrictedAreas,
                servicePoints
        );

        // Use a dedicated PathPlannerService that sees only scenario data
        PathPlannerService scenarioPlanner = new PathPlannerService(scenarioDataService);

        return scenarioPlanner.planDeliveries(deliveries);
    }

    /**
     * Scenario-specific IlpDataService that returns pre-filtered data arrays
     * instead of hitting the remote ILP endpoint.
     *
     * We subclass the existing IlpDataService to reuse the type but override
     * all fetch methods.
     */
    private static class ScenarioIlpDataService extends IlpDataService {

        private final Drone[] drones;
        private final DroneForServicePoint[] dfsps;
        private final RestrictedArea[] restrictedAreas;
        private final ServicePoint[] servicePoints;

        ScenarioIlpDataService(Drone[] drones,
                               DroneForServicePoint[] dfsps,
                               RestrictedArea[] restrictedAreas,
                               ServicePoint[] servicePoints) {
            this.drones = drones;
            this.dfsps = dfsps;
            this.restrictedAreas = restrictedAreas;
            this.servicePoints = servicePoints;
        }

        @Override
        public Drone[] fetchDrones() {
            return drones;
        }

        @Override
        public DroneForServicePoint[] fetchDronesForServicePoints() {
            return dfsps;
        }

        @Override
        public RestrictedArea[] fetchRestrictedAreas() {
            return restrictedAreas;
        }

        @Override
        public ServicePoint[] fetchServicePoints() {
            return servicePoints;
        }
    }
}
