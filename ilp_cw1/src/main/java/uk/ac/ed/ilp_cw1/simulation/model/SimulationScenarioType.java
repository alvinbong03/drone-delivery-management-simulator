package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Supported what–if scenarios for CW3:
 *
 * OUTAGE
 *   – One or more drones are unavailable (offline).
 *
 * HIGH_DEMAND
 *   – Scenario run has more deliveries than the baseline
 *     (using a demandMultiplier > 1.0).
 *
 * WEATHER
 *   – Scenario run experiences worse weather: higher
 *     operational cost per move / per delivery (we model
 *     this by scaling costs with weatherSeverity).
 *
 * COMBINED (TBD)
 *   – Combination of:
 *       • HIGH_DEMAND (extra deliveries)
 *       • OUTAGE (offline drones)
 *       • WEATHER (higher costs)
 *     applied sequentially in that order.
 *
 * PEAK_TIME
 *   – Kept for backwards compatibility. Treated the same
 *     as HIGH_DEMAND in the service logic.
 */
public enum SimulationScenarioType {
    OUTAGE,
    HIGH_DEMAND,
    WEATHER,
    COMBINED,
    PEAK_TIME
}
