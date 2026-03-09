import React from "react";

function ResultsPanel({ result }) {
  if (!result) return null;

  return (
    <div style={{ marginTop: "20px", padding: "10px", border: "1px solid #ccc" }}>
      <h2>Simulation Results</h2>

      {/* Scenario Type */}
      <h3>Scenario: {result.scenarioType}</h3>

      {/* Global Baseline */}
      <h4>Global Baseline</h4>
      <pre>{JSON.stringify(result.globalBaseline, null, 2)}</pre>

      {/* Global Scenario */}
      <h4>Global Scenario</h4>
      <pre>{JSON.stringify(result.globalScenario, null, 2)}</pre>

      {/* Deltas */}
      <h4>Deltas</h4>
      <pre>{JSON.stringify(result.deltas, null, 2)}</pre>

      {/* Per-Drone Baseline */}
      <h4>Per-Drone (Baseline)</h4>
      <pre>{JSON.stringify(result.perDroneBaseline, null, 2)}</pre>

      {/* Per-Drone Scenario */}
      <h4>Per-Drone (Scenario)</h4>
      <pre>{JSON.stringify(result.perDroneScenario, null, 2)}</pre>

      {/* Per-Delivery Metrics */}
      <h4>Per-Delivery Metrics</h4>
      <pre>{JSON.stringify(result.perDeliveryMetrics, null, 2)}</pre>

      {/* Map Data */}
      <h4>Map Data</h4>
      <pre>{JSON.stringify(result.mapData, null, 2)}</pre>
    </div>
  );
}

export default ResultsPanel;
