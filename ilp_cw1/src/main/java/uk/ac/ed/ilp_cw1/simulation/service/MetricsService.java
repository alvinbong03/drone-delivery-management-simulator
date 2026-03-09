package uk.ac.ed.ilp_cw1.simulation.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse;
import uk.ac.ed.ilp_cw1.model.Capability;
import uk.ac.ed.ilp_cw1.model.Drone;
import uk.ac.ed.ilp_cw1.model.DroneFlightPath;
import uk.ac.ed.ilp_cw1.model.MedDelivery;
import uk.ac.ed.ilp_cw1.model.SingleDeliveryPath;
import uk.ac.ed.ilp_cw1.service.IlpDataService;
import uk.ac.ed.ilp_cw1.simulation.model.*;

import java.util.*;

/**
 * Computes all metrics used by the CW3 What-If Simulation:
 *  - GlobalMetrics for each run
 *  - PerDroneMetrics for each run
 *  - Per-delivery deltas between baseline and scenario
 *  - Overall DeltaMetrics (service level, cost, utilisation, resilience)
 */
@Service
public class MetricsService {

    // Weights for resilience score
    private static final double RES_ALPHA = 0.4;
    private static final double RES_BETA  = 0.3;
    private static final double RES_GAMMA = 0.3;

    private final IlpDataService ilpDataService;

    public MetricsService(IlpDataService ilpDataService) {
        this.ilpDataService = ilpDataService;
    }

    // ========================================================================
    // Global Metrics
    // ========================================================================

    public GlobalMetrics computeGlobalMetrics(SimulationRun run) {
        GlobalMetrics gm = new GlobalMetrics();

        List<MedDelivery> deliveries = run.getDeliveries();
        int totalDeliveries = (deliveries == null) ? 0 : deliveries.size();
        gm.setTotalDeliveries(totalDeliveries);

        Set<Integer> successfulIds = extractSuccessfulDeliveryIds(run);
        int successful = successfulIds.size();

        gm.setSuccessfulDeliveries(successful);
        gm.setFailedDeliveries(Math.max(0, totalDeliveries - successful));

        double serviceLevel = totalDeliveries > 0
                ? (double) successful / totalDeliveries
                : 0.0;
        gm.setServiceLevel(serviceLevel);

        CalcDeliveryPathResponse cw2 = run.getCw2Result();
        if (cw2 != null) {
            gm.setTotalCost(cw2.getTotalCost());
            gm.setTotalMoves(cw2.getTotalMoves());
        } else {
            gm.setTotalCost(0.0);
            gm.setTotalMoves(0);
        }

        double costPerDelivery = (successful > 0)
                ? gm.getTotalCost() / successful
                : 0.0;
        gm.setCostPerDelivery(costPerDelivery);

        return gm;
    }

    // ========================================================================
    // Per-Drone Metrics
    // ========================================================================

    public List<PerDroneMetrics> computePerDroneMetrics(SimulationRun run) {
        Map<String, Drone> droneMap = loadDroneMapById();
        Aggregates aggregates = buildAggregates(run, droneMap);

        List<PerDroneMetrics> list = new ArrayList<>();

        for (DroneAggregate da : aggregates.drones.values()) {
            PerDroneMetrics pdm = new PerDroneMetrics();

            pdm.setDroneId(da.droneId);
            pdm.setDeliveriesHandled(da.deliveries);
            pdm.setMovesUsed(da.moves);

            Drone drone = droneMap.get(da.droneId);
            int maxMoves = (drone != null && drone.getCapability() != null)
                    ? drone.getCapability().getMaxMoves()
                    : 0;

            pdm.setMaxMoves(maxMoves);

            double utilisation = (maxMoves > 0)
                    ? (double) da.moves / maxMoves
                    : 0.0;
            pdm.setUtilisation(utilisation);

            double averageCost = (da.deliveries > 0)
                    ? da.cost / da.deliveries
                    : 0.0;
            pdm.setAverageCost(averageCost);

            pdm.setOverloaded(utilisation > 0.8);

            list.add(pdm);
        }

        return list;
    }

    // ========================================================================
    // Per-Delivery Delta Metrics
    // ========================================================================

    public List<DeltaDeliveryMetrics> computePerDeliveryDeltas(
            SimulationRun baselineRun,
            SimulationRun scenarioRun) {

        Map<String, Drone> droneMap = loadDroneMapById();

        Aggregates baselineAgg = buildAggregates(baselineRun, droneMap);
        Aggregates scenarioAgg = buildAggregates(scenarioRun, droneMap);

        Map<Integer, DeliveryAggregate> bmap = baselineAgg.deliveries;
        Map<Integer, DeliveryAggregate> smap = scenarioAgg.deliveries;

        // Union of delivery IDs
        Set<Integer> allIds = new LinkedHashSet<>();
        collectDeliveryIdsFromRun(baselineRun, allIds);
        collectDeliveryIdsFromRun(scenarioRun, allIds);

        List<DeltaDeliveryMetrics> result = new ArrayList<>();

        for (Integer id : allIds) {
            DeliveryAggregate b = bmap.get(id);
            DeliveryAggregate s = smap.get(id);

            DeltaDeliveryMetrics ddm = new DeltaDeliveryMetrics();
            ddm.setDeliveryId(id);

            boolean bOK = (b != null);
            boolean sOK = (s != null);

            ddm.setBaselineSuccessful(bOK);
            ddm.setScenarioSuccessful(sOK);

            ddm.setBaselineDroneId(bOK ? b.droneId : null);
            ddm.setScenarioDroneId(sOK ? s.droneId : null);

            ddm.setBaselineMoves(bOK ? b.moves : 0);
            ddm.setScenarioMoves(sOK ? s.moves : 0);

            ddm.setBaselineCost(bOK ? b.cost : 0.0);
            ddm.setScenarioCost(sOK ? s.cost : 0.0);
            
            result.add(ddm);
        }

        return result;
    }

    // ========================================================================
    // Delta Metrics + Resilience
    // ========================================================================

    public DeltaMetrics computeDeltaMetrics(
            GlobalMetrics baseline,
            GlobalMetrics scenario,
            List<PerDroneMetrics> perDroneBaseline,
            List<PerDroneMetrics> perDroneScenario) {

        DeltaMetrics dm = new DeltaMetrics();

        dm.setDeltaServiceLevel(scenario.getServiceLevel() - baseline.getServiceLevel());
        dm.setDeltaCostPerDelivery(scenario.getCostPerDelivery() - baseline.getCostPerDelivery());
        dm.setDeltaTotalCost(scenario.getTotalCost() - baseline.getTotalCost());

        double bFail = computeFailureRate(baseline);
        double sFail = computeFailureRate(scenario);
        dm.setDeltaFailureRate(sFail - bFail);

        double bUtil = maxUtilisation(perDroneBaseline);
        double sUtil = maxUtilisation(perDroneScenario);
        dm.setDeltaMaxUtilisation(sUtil - bUtil);

        double bScore = computeResilienceScoreInternal(bFail, 0.0, bUtil);

        double costIncrease = (baseline.getCostPerDelivery() > 0)
                ? (scenario.getCostPerDelivery() / baseline.getCostPerDelivery()) - 1.0
                : 0.0;

        double sScore = computeResilienceScoreInternal(sFail, costIncrease, sUtil);

        dm.setResilienceScoreBaseline(bScore);
        dm.setResilienceScoreScenario(sScore);

        return dm;
    }

    private double computeFailureRate(GlobalMetrics gm) {
        return (gm.getTotalDeliveries() > 0)
                ? (double) gm.getFailedDeliveries() / gm.getTotalDeliveries()
                : 0.0;
    }

    private double maxUtilisation(List<PerDroneMetrics> list) {
        double max = 0.0;
        if (list == null) return 0;
        for (PerDroneMetrics p : list) {
            if (p.getUtilisation() > max) max = p.getUtilisation();
        }
        return max;
    }

    private double computeResilienceScoreInternal(
            double failureRate,
            double costIncrease,
            double maxUtilisation) {

        double score = 100.0
                - RES_ALPHA * (failureRate * 100.0)
                - RES_BETA  * (costIncrease * 100.0)
                - RES_GAMMA * (maxUtilisation * 100.0);

        if (score < 0) score = 0;
        if (score > 100) score = 100;
        return score;
    }

    // ========================================================================
    // Aggregation
    // ========================================================================

    private Map<String, Drone> loadDroneMapById() {
        Map<String, Drone> map = new HashMap<>();
        Drone[] drones = ilpDataService.fetchDrones();
        if (drones != null) {
            for (Drone d : drones) {
                if (d != null && d.getId() != null) map.put(d.getId(), d);
            }
        }
        return map;
    }

    private Set<Integer> extractSuccessfulDeliveryIds(SimulationRun run) {
        Set<Integer> ids = new HashSet<>();

        CalcDeliveryPathResponse cw2 = run.getCw2Result();
        if (cw2 == null || cw2.getDronePaths() == null) return ids;

        for (DroneFlightPath dfp : cw2.getDronePaths()) {
            if (dfp == null) continue;
            if (dfp.getDeliveries() == null) continue;

            for (SingleDeliveryPath sdp : dfp.getDeliveries()) {
                if (sdp == null) continue;
                if (sdp.getDeliveryId() != null) ids.add(sdp.getDeliveryId());
            }
        }
        return ids;
    }

    private void collectDeliveryIdsFromRun(SimulationRun run, Set<Integer> target) {
        List<MedDelivery> list = run.getDeliveries();
        if (list == null) return;
        for (MedDelivery d : list) {
            if (d != null && d.getId() != null) target.add(d.getId());
        }
    }

    private Aggregates buildAggregates(SimulationRun run, Map<String, Drone> droneMap) {
        Aggregates agg = new Aggregates();

        CalcDeliveryPathResponse cw2 = run.getCw2Result();
        if (cw2 == null || cw2.getDronePaths() == null) return agg;

        for (DroneFlightPath dfp : cw2.getDronePaths()) {
            if (dfp == null) continue;

            String droneId = dfp.getDroneId();
            Drone drone = droneMap.get(droneId);
            Capability cap = (drone != null) ? drone.getCapability() : null;

            List<SingleDeliveryPath> segments = dfp.getDeliveries();
            if (segments == null) continue;

            for (int i = 0; i < segments.size(); i++) {
                SingleDeliveryPath seg = segments.get(i);
                if (seg == null) continue;

                Integer deliveryId = seg.getDeliveryId();
                if (deliveryId != null) {

                    int outbound = countMoves(seg);
                    int inbound = 0;

                    if (i + 1 < segments.size()) {
                        SingleDeliveryPath next = segments.get(i + 1);
                        if (next != null && next.getDeliveryId() == null) {
                            inbound = countMoves(next);
                        }
                    }

                    int totalMoves = outbound + inbound;

                    double cost = 0.0;
                    if (cap != null) {
                        cost = cap.getCostInitial()
                                + cap.getCostFinal()
                                + totalMoves * cap.getCostPerMove();
                    }

                    DeliveryAggregate da = agg.deliveries.get(deliveryId);
                    if (da == null) {
                        da = new DeliveryAggregate();
                        da.deliveryId = deliveryId;
                        da.droneId = droneId;
                        da.moves = totalMoves;
                        da.cost = cost;
                        agg.deliveries.put(deliveryId, da);
                    } else {
                        da.moves += totalMoves;
                        da.cost += cost;
                    }

                    DroneAggregate dra = agg.drones.get(droneId);
                    if (dra == null) {
                        dra = new DroneAggregate();
                        dra.droneId = droneId;
                        agg.drones.put(droneId, dra);
                    }
                    dra.moves += totalMoves;
                    dra.cost += cost;
                    dra.deliveries += 1;
                }
            }
        }

        return agg;
    }

    private int countMoves(SingleDeliveryPath path) {
        if (path == null || path.getFlightPath() == null) return 0;
        return Math.max(0, path.getFlightPath().size() - 1);
    }

    // Internal struct holders
    private static class DeliveryAggregate {
        Integer deliveryId;
        String droneId;
        int moves;
        double cost;
    }

    private static class DroneAggregate {
        String droneId;
        int moves;
        double cost;
        int deliveries;
    }

    private static class Aggregates {
        Map<Integer, DeliveryAggregate> deliveries = new HashMap<>();
        Map<String, DroneAggregate> drones = new HashMap<>();
    }
}
