package uk.ac.ed.ilp_cw1.simulation.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import uk.ac.ed.ilp_cw1.simulation.model.SimulationRequest;
import uk.ac.ed.ilp_cw1.simulation.model.SimulationResult;
import uk.ac.ed.ilp_cw1.simulation.service.SimulationService;

@RestController
@RequestMapping("/api/simulation")
@CrossOrigin(origins = "*")
public class SimulationController {

    private final SimulationService simulationService;

    public SimulationController(SimulationService simulationService) {
        this.simulationService = simulationService;
    }

    /**
     * Runs the CW3 simulation (baseline vs scenario) and returns a SimulationResult.
     * This will be called by the React UI via POST request.
     */
    @PostMapping("/run")
    public ResponseEntity<SimulationResult> runSimulation(@RequestBody SimulationRequest request) {

        if (request == null || request.getScenarioType() == null) {
            return ResponseEntity.badRequest().build();
        }

        SimulationResult result = simulationService.runSimulation(request);

        return ResponseEntity.ok(result);
    }
}
