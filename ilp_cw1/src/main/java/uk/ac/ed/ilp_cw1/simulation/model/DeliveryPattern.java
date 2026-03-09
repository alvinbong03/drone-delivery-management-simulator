package uk.ac.ed.ilp_cw1.simulation.model;

/**
 * Delivery pattern for synthetic generation.
 * CLUSTERED -> deliveries near service points
 * SPREAD    -> deliveries across city
 * SHORT/MEDIUM/LONG -> affects delivery distance in Peak Time scenario
 */
public enum DeliveryPattern {
    CLUSTERED,
    SPREAD,
    SHORT,
    MEDIUM,
    LONG
}
