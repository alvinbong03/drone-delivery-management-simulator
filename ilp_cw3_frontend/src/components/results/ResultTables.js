import React from "react";
import ResultPanel from "./ResultPanel";

function ResultTables({ result }) {
  if (!result) return null;

  const { perDroneBaseline, perDroneScenario, perDeliveryMetrics } = result;

  return (
    <>
      {/* Per-Drone Baseline */}
      <ResultPanel title="Per-Drone Metrics (Baseline)">
        <table style={{ width: "100%", borderCollapse: "collapse", color: "white" }}>
          <thead>
            <tr>
              <th>Drone</th>
              <th>Deliveries</th>
              <th>Moves</th>
              <th>Utilisation</th>
              <th>Avg Cost</th>
            </tr>
          </thead>
          <tbody>
            {perDroneBaseline.map((d, i) => (
              <tr key={i}>
                <td>{d.droneId}</td>
                <td>{d.deliveriesHandled}</td>
                <td>{d.movesUsed}</td>
                <td>{d.utilisation}</td>
                <td>{d.averageCost}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </ResultPanel>

      {/* Per-Drone Scenario */}
      <ResultPanel title="Per-Drone Metrics (Scenario)">
        <table style={{ width: "100%", borderCollapse: "collapse", color: "white" }}>
          <thead>
            <tr>
              <th>Drone</th>
              <th>Deliveries</th>
              <th>Moves</th>
              <th>Utilisation</th>
              <th>Avg Cost</th>
            </tr>
          </thead>
          <tbody>
            {perDroneScenario.map((d, i) => (
              <tr key={i}>
                <td>{d.droneId}</td>
                <td>{d.deliveriesHandled}</td>
                <td>{d.movesUsed}</td>
                <td>{d.utilisation}</td>
                <td>{d.averageCost}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </ResultPanel>

      {/* Per-Delivery Metrics */}
      <ResultPanel title="Per-Delivery Metrics">
        <table style={{ width: "100%", borderCollapse: "collapse", color: "white" }}>
          <thead>
            <tr>
              <th>ID</th>
              <th>Baseline Drone</th>
              <th>Scenario Drone</th>
              <th>Δ Moves</th>
              <th>Δ Cost</th>
            </tr>
          </thead>
          <tbody>
            {perDeliveryMetrics.map((p, i) => (
              <tr key={i}>
                <td>{p.deliveryId}</td>
                <td>{p.baselineDroneId}</td>
                <td>{p.scenarioDroneId}</td>
                <td>{p.deltaMoves}</td>
                <td>{p.deltaCost}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </ResultPanel>
    </>
  );
}

export default ResultTables;
