package uk.ac.ed.ilp_cw1.simulation.service;

import org.springframework.stereotype.Service;
import uk.ac.ed.ilp_cw1.model.CalcDeliveryPathResponse;
import uk.ac.ed.ilp_cw1.model.DroneForServicePoint;
import uk.ac.ed.ilp_cw1.model.MedDelivery;
import uk.ac.ed.ilp_cw1.model.Position;
import uk.ac.ed.ilp_cw1.model.RestrictedArea;
import uk.ac.ed.ilp_cw1.model.ServicePoint;
import uk.ac.ed.ilp_cw1.model.SingleDeliveryPath;
import uk.ac.ed.ilp_cw1.model.DroneFlightPath;
import uk.ac.ed.ilp_cw1.service.IlpDataService;
import uk.ac.ed.ilp_cw1.simulation.model.*;

import java.util.*;

/**
 * Orchestrates the full CW3 What-If Simulation:
 *  - generate deliveries from SimulationRequest
 *  - run baseline & scenario variants via Cw2RoutingAdapter
 *  - compute metrics via MetricsService
 *  - assemble SimulationResult including map data.
 */
@Service
public class SimulationService {

    private final DeliveryGenerator deliveryGenerator;
    private final Cw2RoutingAdapter cw2RoutingAdapter;
    private final MetricsService metricsService;
    private final IlpDataService ilpDataService;

    public SimulationService(DeliveryGenerator deliveryGenerator,
                             Cw2RoutingAdapter cw2RoutingAdapter,
                             MetricsService metricsService,
                             IlpDataService ilpDataService) {
        this.deliveryGenerator = deliveryGenerator;
        this.cw2RoutingAdapter = cw2RoutingAdapter;
        this.metricsService = metricsService;
        this.ilpDataService = ilpDataService;
    }

    /**
     * Main entry point called by the controller.
     */
    public SimulationResult runSimulation(SimulationRequest request) {
        SimulationResult result = new SimulationResult();

        if (request == null || request.getScenarioType() == null) {
            // Empty result for invalid input
            result.setScenarioType(null);
            return result;
        }

        SimulationScenarioType scenarioType = request.getScenarioType();
        result.setScenarioType(scenarioType);

        // 1) Generate deliveries: baseline vs scenario

        // Baseline deliveries always use the original request.
        List<MedDelivery> baselineDeliveries = deliveryGenerator.generateDeliveries(request);

        // Scenario deliveries may differ for HIGH_DEMAND / COMBINED.
        List<MedDelivery> scenarioDeliveries;

        if (scenarioType == SimulationScenarioType.HIGH_DEMAND
                || scenarioType == SimulationScenarioType.PEAK_TIME
                || scenarioType == SimulationScenarioType.COMBINED) {

            int baseN = request.getNumberOfDeliveries();
            double multiplier = request.getDemandMultiplier();
            if (multiplier <= 0.0) {
                multiplier = 1.0; // safe default
            }

            int scenarioN = (int) Math.ceil(baseN * multiplier);

            SimulationRequest scenarioReq = new SimulationRequest();
            scenarioReq.setScenarioType(scenarioType);
            scenarioReq.setTimeSlot(request.getTimeSlot());
            scenarioReq.setPattern(request.getPattern());
            scenarioReq.setNumberOfDeliveries(scenarioN);
            scenarioReq.setOfflineDroneIds(request.getOfflineDroneIds());
            scenarioReq.setNumberOfDronesOffline(request.getNumberOfDronesOffline());
            scenarioReq.setDemandMultiplier(multiplier);
            scenarioReq.setWeatherSeverity(request.getWeatherSeverity());

            scenarioDeliveries = deliveryGenerator.generateDeliveries(scenarioReq);
        } else {
            // OUTAGE, WEATHER, or any other type: same deliveries as baseline.
            scenarioDeliveries = baselineDeliveries;
        }

        // 2) Build baseline run

        SimulationRun baselineRun = new SimulationRun();
        baselineRun.setLabel("baseline");
        baselineRun.setDeliveries(baselineDeliveries);
        CalcDeliveryPathResponse baselineResp =
                cw2RoutingAdapter.runBaseline(baselineDeliveries);
        baselineRun.setCw2Result(baselineResp);

        // 3) Build scenario run (depends on scenario type)
        SimulationRun scenarioRun = new SimulationRun();
        scenarioRun.setDeliveries(scenarioDeliveries);

        CalcDeliveryPathResponse scenarioResp;

        switch (scenarioType) {
            case OUTAGE: {
                scenarioRun.setLabel("outage");
                List<String> offlineIds = request.getOfflineDroneIds();
                if (offlineIds == null) {
                    offlineIds = Collections.emptyList();
                }
                scenarioResp = cw2RoutingAdapter.runOutageScenario(scenarioDeliveries, offlineIds);
                break;
            }

            case HIGH_DEMAND:
            case PEAK_TIME: {
                scenarioRun.setLabel("highDemand");
                scenarioResp = cw2RoutingAdapter.runBaseline(scenarioDeliveries);
                break;
            }

            case WEATHER: {
                scenarioRun.setLabel("weather");
                // Weather affects costs, not routing paths themselves:
                // we reuse the baseline routing but will scale costs later.
                scenarioResp = cw2RoutingAdapter.runBaseline(scenarioDeliveries);
                break;
            }

            case COMBINED: {
                scenarioRun.setLabel("combined");
                // COMBINED = HIGH_DEMAND (already applied to deliveries)
                //           + OUTAGE     (offline drones)
                //           + WEATHER    (cost penalty applied later)
                List<String> offlineIds = request.getOfflineDroneIds();
                if (offlineIds == null) {
                    offlineIds = Collections.emptyList();
                }
                scenarioResp = cw2RoutingAdapter.runOutageScenario(scenarioDeliveries, offlineIds);
                break;
            }

            default: {
                scenarioRun.setLabel("scenario");
                scenarioResp = cw2RoutingAdapter.runBaseline(scenarioDeliveries);
                break;
            }
        }

        scenarioRun.setCw2Result(scenarioResp);

        // 4) Compute metrics
        GlobalMetrics globalBaseline = metricsService.computeGlobalMetrics(baselineRun);
        GlobalMetrics globalScenario = metricsService.computeGlobalMetrics(scenarioRun);

        List<PerDroneMetrics> perDroneBaseline = metricsService.computePerDroneMetrics(baselineRun);
        List<PerDroneMetrics> perDroneScenario = metricsService.computePerDroneMetrics(scenarioRun);

        List<DeltaDeliveryMetrics> perDeliveryMetrics =
                metricsService.computePerDeliveryDeltas(baselineRun, scenarioRun);

        // Apply weather penalty on scenario costs if needed (WEATHER or COMBINED)
        if (scenarioType == SimulationScenarioType.WEATHER
                || scenarioType == SimulationScenarioType.COMBINED) {

            double severity = request.getWeatherSeverity();
            if (severity <= 0.0) {
                severity = 1.0; // safe default
            }

            applyWeatherPenalty(globalScenario, perDroneScenario, perDeliveryMetrics, severity);
        }

        DeltaMetrics deltaMetrics =
                metricsService.computeDeltaMetrics(globalBaseline, globalScenario,
                        perDroneBaseline, perDroneScenario);

        // 5) Build map data (service points, drones, restricted areas, deliveries)
        //    Use SCENARIO deliveries so HIGH_DEMAND / COMBINED show extra points.

        MapData mapData = buildMapData(scenarioDeliveries, scenarioRun);

        // 6) Assemble final SimulationResult
        result.setGlobalBaseline(globalBaseline);
        result.setGlobalScenario(globalScenario);
        result.setDeltas(deltaMetrics);
        result.setPerDroneBaseline(perDroneBaseline);
        result.setPerDroneScenario(perDroneScenario);
        result.setPerDeliveryMetrics(perDeliveryMetrics);
        result.setMapData(mapData);

        return result;
    }


    // Weather penalty helpers

    /**
     * Apply a simple weather penalty to scenario costs:
     *  - Scales globalScenario.totalCost & costPerDelivery
     *  - Scales per-drone averageCost
     *  - Scales per-delivery scenarioCost
     *
     * Paths and move counts are unchanged; this models
     * worse conditions as “everything costs more”, with set weightage.
     */
    private void applyWeatherPenalty(GlobalMetrics globalScenario,
                                     List<PerDroneMetrics> perDroneScenario,
                                     List<DeltaDeliveryMetrics> perDeliveryMetrics,
                                     double severity) {

        if (severity == 1.0) {
            return; // no change
        }

        // Scale global scenario cost
        double originalTotalCost = globalScenario.getTotalCost();
        double newTotalCost = originalTotalCost * severity;
        globalScenario.setTotalCost(newTotalCost);

        if (globalScenario.getSuccessfulDeliveries() > 0) {
            double newCpd = newTotalCost / (double) globalScenario.getSuccessfulDeliveries();
            globalScenario.setCostPerDelivery(newCpd);
        }

        // Scale per-drone average cost
        if (perDroneScenario != null) {
            for (PerDroneMetrics pd : perDroneScenario) {
                pd.setAverageCost(pd.getAverageCost() * severity);
            }
        }

        // Scale per-delivery scenario cost
        if (perDeliveryMetrics != null) {
            for (DeltaDeliveryMetrics dd : perDeliveryMetrics) {
                dd.setScenarioCost(dd.getScenarioCost() * severity);
                // baselineCost is unchanged; deltaCost is computed as
                // scenarioCost - baselineCost in the getter.
            }
        }
    }

    // Map data construction
    private MapData buildMapData(List<MedDelivery> deliveries, SimulationRun scenarioRun) {
        MapData mapData = new MapData();

        // expose the scenario CW2 result so the frontend can draw paths
        if (scenarioRun != null) {
            mapData.setCw2Result(scenarioRun.getCw2Result());
        }

        // Service points
        ServicePoint[] servicePoints = ilpDataService.fetchServicePoints();
        if (servicePoints != null) {
            List<ServicePointDTO> spDtos = new ArrayList<>();
            for (ServicePoint sp : servicePoints) {
                if (sp == null || sp.getLocation() == null) continue;
                ServicePointDTO dto = new ServicePointDTO();
                dto.setId(sp.getId());
                dto.setName(sp.getName());
                dto.setLat(sp.getLocation().getLat());
                dto.setLng(sp.getLocation().getLng());
                spDtos.add(dto);
            }
            mapData.setServicePoints(spDtos);
        } else {
            mapData.setServicePoints(new ArrayList<>());
        }

        // Drone start positions inferred from DFSPS
        DroneForServicePoint[] dfsps = ilpDataService.fetchDronesForServicePoints();
        List<DroneStartDTO> droneStartDtos = new ArrayList<>();
        if (dfsps != null && servicePoints != null) {
            Map<Integer, ServicePoint> spById = new HashMap<>();
            for (ServicePoint sp : servicePoints) {
                if (sp != null && sp.getId() != null) {
                    spById.put(sp.getId(), sp);
                }
            }

            for (DroneForServicePoint dfsp : dfsps) {
                if (dfsp == null || dfsp.getDrones() == null) continue;

                ServicePoint sp = spById.get(dfsp.getServicePointId());
                if (sp == null || sp.getLocation() == null) continue;

                double lat = sp.getLocation().getLat();
                double lng = sp.getLocation().getLng();

                dfsp.getDrones().forEach(da -> {
                    if (da == null || da.getId() == null) return;
                    DroneStartDTO dto = new DroneStartDTO();
                    dto.setDroneId(da.getId());
                    dto.setServicePointId(dfsp.getServicePointId());
                    dto.setLat(lat);
                    dto.setLng(lng);
                    droneStartDtos.add(dto);
                });
            }
        }
        mapData.setDroneStartPositions(droneStartDtos);

        // Restricted areas
        RestrictedArea[] areas = ilpDataService.fetchRestrictedAreas();
        List<RestrictedAreaDTO> raDtos = new ArrayList<>();
        if (areas != null) {
            for (RestrictedArea area : areas) {
                if (area == null || area.getVertices() == null) continue;

                RestrictedAreaDTO dto = new RestrictedAreaDTO();
                dto.setId(area.getId());
                dto.setName(area.getName());

                List<PositionDTO> vertices = new ArrayList<>();
                for (Position v : area.getVertices()) {
                    if (v == null || v.getLat() == null || v.getLng() == null) continue;
                    PositionDTO p = new PositionDTO();
                    p.setLat(v.getLat());
                    p.setLng(v.getLng());
                    vertices.add(p);
                }
                dto.setVertices(vertices);
                raDtos.add(dto);
            }
        }
        mapData.setRestrictedAreas(raDtos);

        // Delivery points + success flag (scenario run)
        Set<Integer> successfulIds = extractSuccessfulDeliveryIds(scenarioRun);
        List<DeliveryPointDTO> delDtos = new ArrayList<>();
        if (deliveries != null) {
            for (MedDelivery md : deliveries) {
                if (md == null || md.getLocation() == null || md.getId() == null) continue;
                DeliveryPointDTO dto = new DeliveryPointDTO();
                dto.setDeliveryId(String.valueOf(md.getId()));
                dto.setLat(md.getLocation().getLat());
                dto.setLng(md.getLocation().getLng());
                dto.setSuccess(successfulIds.contains(md.getId()));
                delDtos.add(dto);
            }
        }
        mapData.setDeliveries(delDtos);

        return mapData;
    }

    /**
     * Extract successful delivery IDs from a SimulationRun
     * using the same rule as MetricsService: any path with non-null deliveryId is success.
     */
    private Set<Integer> extractSuccessfulDeliveryIds(SimulationRun run) {
        Set<Integer> ids = new HashSet<>();
        if (run == null || run.getCw2Result() == null) {
            return ids;
        }
        CalcDeliveryPathResponse cw2 = run.getCw2Result();
        if (cw2.getDronePaths() == null) {
            return ids;
        }

        for (DroneFlightPath dfp : cw2.getDronePaths()) {
            if (dfp == null || dfp.getDeliveries() == null) continue;
            for (SingleDeliveryPath sdp : dfp.getDeliveries()) {
                if (sdp == null) continue;
                Integer id = sdp.getDeliveryId();
                if (id != null) {
                    ids.add(id);
                }
            }
        }
        return ids;
    }
}
