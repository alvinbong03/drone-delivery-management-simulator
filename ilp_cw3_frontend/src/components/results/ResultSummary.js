import React from "react";
import ResultPanel from "./ResultPanel";

function ResultSummary({ result }) {
  if (!result) return null;

  const { globalBaseline, globalScenario, deltas } = result;

  return (
    <ResultPanel title="Global Summary">
      <h3 style={{ color: "#4fc3f7" }}>Baseline</h3>
      <ul>
        <li>Total Deliveries: {globalBaseline.totalDeliveries}</li>
        <li>Successful Deliveries: {globalBaseline.successfulDeliveries}</li>
        <li>Failed Deliveries: {globalBaseline.failedDeliveries}</li>
        <li>Service Level: {globalBaseline.serviceLevel}</li>
        <li>Total Cost: {globalBaseline.totalCost}</li>
        <li>Cost/Delivery: {globalBaseline.costPerDelivery}</li>
        <li>Total Moves: {globalBaseline.totalMoves}</li>
      </ul>

      <h3 style={{ color: "#81c784" }}>Scenario</h3>
      <ul>
        <li>Total Deliveries: {globalScenario.totalDeliveries}</li>
        <li>Successful Deliveries: {globalScenario.successfulDeliveries}</li>
        <li>Failed Deliveries: {globalScenario.failedDeliveries}</li>
        <li>Service Level: {globalScenario.serviceLevel}</li>
        <li>Total Cost: {globalScenario.totalCost}</li>
        <li>Cost/Delivery: {globalScenario.costPerDelivery}</li>
        <li>Total Moves: {globalScenario.totalMoves}</li>
      </ul>

      <h3 style={{ color: "#ffb74d" }}>Deltas</h3>
      <ul>
        <li>Δ Service Level: {deltas.deltaServiceLevel}</li>
        <li>Δ Cost per Delivery: {deltas.deltaCostPerDelivery}</li>
        <li>Δ Total Cost: {deltas.deltaTotalCost}</li>
        <li>Δ Failure Rate: {deltas.deltaFailureRate}</li>
        <li>Δ Max Utilisation: {deltas.deltaMaxUtilisation}</li>
        <li>Resilience (Baseline): {deltas.resilienceScoreBaseline}</li>
        <li>Resilience (Scenario): {deltas.resilienceScoreScenario}</li>
      </ul>
    </ResultPanel>
  );
}

export default ResultSummary;
