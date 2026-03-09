// src/components/SimulationForm.js
import React, { useState } from "react";
import ResultPanel from "./results/ResultPanel";

import ServiceLevelChart from "./charts/ServiceLevelChart";
import TotalCostChart from "./charts/TotalCostChart";
import CostPerDeliveryChart from "./charts/CostPerDeliveryChart";
import MapView from "./maps/MapView";

// Trend helper
const trend = (baseline, scenario, isHigherBetter) => {
  if (baseline === scenario) {
    return { arrow: "➖", color: "gray", percent: "0%" };
  }

  const isBetter = isHigherBetter
    ? scenario > baseline
    : scenario < baseline;

  const change =
    baseline === 0
      ? "∞"
      : (((scenario - baseline) / baseline) * 100).toFixed(1) + "%";

  return {
    arrow: isBetter ? "▲" : "▼",
    color: isBetter ? "green" : "red",
    percent: change,
  };
};

function SimulationForm() {
  // Form state
  const [scenarioType, setScenarioType] = useState("OUTAGE");
  const [numberOfDeliveries, setNumberOfDeliveries] = useState(3);
  const [pattern, setPattern] = useState("CLUSTERED");
  const [timeSlot, setTimeSlot] = useState("MORNING");

  const [offlineDroneIds, setOfflineDroneIds] = useState("");
  const [demandMultiplier, setDemandMultiplier] = useState(1.0);
  const [weatherSeverity, setWeatherSeverity] = useState(0.5);

  const [result, setResult] = useState(null);

  // Scenario descriptions
  const scenarioDescriptions = {
    OUTAGE:
      "Simulates drones going offline. Remaining drones must handle deliveries.",
    HIGH_DEMAND:
      "Increases number of deliveries using a multiplier to test peak workload.",
    WEATHER:
      "Bad weather increases delivery costs using a severity multiplier. Weather severity above 1 increases delivery cost (e.g., 1.5 = 50% increase).",
    PEAK_TIME:
      "Simulates peak-time congestion by increasing workload and moves.",
  };

  // Run simulation call
  const runSimulation = async () => {
    const payload = {
      scenarioType,
      numberOfDeliveries,
      pattern,
      timeSlot,
    };

    if (scenarioType === "OUTAGE") {
      payload.offlineDroneIds = offlineDroneIds
        .split(",")
        .map((id) => id.trim())
        .filter((id) => id !== "");
    }
    if (scenarioType === "HIGH_DEMAND") {
      payload.demandMultiplier = parseFloat(demandMultiplier);
    }
    if (scenarioType === "WEATHER") {
      payload.weatherSeverity = parseFloat(weatherSeverity);
    }

    try {
      const response = await fetch("http://localhost:8080/api/simulation/run", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(payload),
      });

      if (!response.ok) throw new Error("Backend error");

      const data = await response.json();
      setResult(data);
    } catch (e) {
      alert("Simulation failed.");
      console.error(e);
    }
  };

  // Submit handler
  const handleSubmit = (e) => {
    e.preventDefault();
    runSimulation();
  };

  // ====================================================
  // RENDER
  // ====================================================

  return (
    <form onSubmit={handleSubmit} style={{ paddingBottom: "60px" }}>
      {/* Scenario Type */}
      <label>Scenario Type:</label><br />
      <select
        value={scenarioType}
        onChange={(e) => setScenarioType(e.target.value)}
      >
        <option value="OUTAGE">OUTAGE</option>
        <option value="HIGH_DEMAND">HIGH_DEMAND</option>
        <option value="WEATHER">WEATHER</option>
        <option value="PEAK_TIME">PEAK_TIME</option>
      </select>

      {/* Scenario description */}
      <div
        style={{
          marginTop: "10px",
          background: "#eef5ff",
          padding: "15px",
          borderRadius: "8px",
          width: "70%",
        }}
      >
        <b>Scenario Description:</b>
        <p>{scenarioDescriptions[scenarioType]}</p>
      </div>

      <br />

      {/* Remaining form fields */}
      <label>Number of Deliveries:</label><br />
      <input
        type="number"
        value={numberOfDeliveries}
        onChange={(e) => setNumberOfDeliveries(parseInt(e.target.value))}
      />
      <br /><br />

      <label>Pattern:</label><br />
      <select value={pattern} onChange={(e) => setPattern(e.target.value)}>
        <option value="CLUSTERED">CLUSTERED</option>
        <option value="SPREAD">SPREAD</option>
        <option value="SHORT">SHORT</option>
        <option value="MEDIUM">MEDIUM</option>
        <option value="LONG">LONG</option>
      </select>
      <br /><br />

      <label>Time Slot:</label><br />
      <select value={timeSlot} onChange={(e) => setTimeSlot(e.target.value)}>
        <option value="MORNING">MORNING</option>
        <option value="MIDDAY">MIDDAY</option>
        <option value="EVENING">EVENING</option>
      </select>
      <br /><br />

      {scenarioType === "OUTAGE" && (
        <>
          <label>Offline Drone IDs:</label><br />
          <input
            type="text"
            value={offlineDroneIds}
            onChange={(e) => setOfflineDroneIds(e.target.value)}
            placeholder="e.g. 1,3,5"
          />
          <br /><br />
        </>
      )}

      {scenarioType === "HIGH_DEMAND" && (
        <>
          <label>Demand Multiplier:</label><br />
          <input
            type="number"
            step="0.1"
            value={demandMultiplier}
            onChange={(e) => setDemandMultiplier(e.target.value)}
          />
          <br /><br />
        </>
      )}

      {scenarioType === "WEATHER" && (
        <>
          <label>Weather Severity:</label><br />
          <input
            type="number"
            step="0.1"
            min="0"
            value={weatherSeverity}
            onChange={(e) => setWeatherSeverity(e.target.value)}
          />
          <br /><br />
        </>
      )}

      <button type="submit">Run Simulation</button>

      {/* ====================== RESULTS ========================= */}
      {result && (
        <div style={{ marginTop: "40px" }}>

          {/* ================================================== */}
          {/* RESILIENCE SCORE PANEL                             */}
          {/* ================================================== */}
          {result.deltas && (
            <div
              style={{
                background: "#f0f7ff",
                padding: "15px",
                borderRadius: "10px",
                border: "1px solid #bcd7ff",
                marginBottom: "25px",
                width: "60%",
              }}
            >
              <h2 style={{ marginTop: 0 }}>Resilience Score</h2>
              <p><b>Baseline:</b> {result.deltas.resilienceScoreBaseline?.toFixed(1)}</p>
              <p><b>Scenario:</b> {result.deltas.resilienceScoreScenario?.toFixed(1)}</p>
              <p style={{ fontSize: "0.9rem", color: "#555" }}>
                Higher scores indicate better robustness under changing conditions.
              </p>
            </div>
          )}

          {/* ================================================== */}
          {/* NEW: GLOBAL METRICS OVERVIEW (Baseline + Scenario + Delta) */}
          {/* ================================================== */}
          <div
            style={{
              background: "#fafafa",
              padding: "15px",
              borderRadius: "10px",
              border: "1px solid #ddd",
              marginBottom: "25px",
              width: "85%",
            }}
          >
            <h2>Global Metrics Overview</h2>

            {/* Offline Drones (OUTAGE only) */}
            {scenarioType === "OUTAGE" && result.deltas && (
              <p>
                <b>Drones Offline:</b>{" "}
                {offlineDroneIds ? offlineDroneIds.split(",").length : 0}
              </p>
            )}

            <div style={{ display: "flex", gap: "30px" }}>
              {/* Baseline */}
              <div style={{ flex: 1 }}>
                <h3>Baseline</h3>
                <p><b>Service Level:</b> {result.globalBaseline.serviceLevel}</p>
                <p><b>Total Cost:</b> £{result.globalBaseline.totalCost.toFixed(2)}</p>
                <p><b>Cost per Delivery:</b> £{result.globalBaseline.costPerDelivery.toFixed(2)}</p>
                <p><b>Failed Deliveries:</b> {result.globalBaseline.failedDeliveries}</p>
                <p><b>Total Moves:</b> {result.globalBaseline.totalMoves}</p>
              </div>

              {/* Scenario */}
              <div style={{ flex: 1 }}>
                <h3>Scenario</h3>
                <p><b>Service Level:</b> {result.globalScenario.serviceLevel}</p>
                <p><b>Total Cost:</b> £{result.globalScenario.totalCost.toFixed(2)}</p>
                <p><b>Cost per Delivery:</b> £{result.globalScenario.costPerDelivery.toFixed(2)}</p>
                <p><b>Failed Deliveries:</b> {result.globalScenario.failedDeliveries}</p>
                <p><b>Total Moves:</b> {result.globalScenario.totalMoves}</p>
              </div>

              {/* Delta */}
              <div style={{ flex: 1 }}>
                <h3>Difference</h3>
                <p><b>Δ Service Level:</b> {result.deltas.deltaServiceLevel}</p>
                <p><b>Δ Total Cost:</b> {result.deltas.deltaTotalCost.toFixed(2)}</p>
                <p><b>Δ Cost per Delivery:</b> {result.deltas.deltaCostPerDelivery.toFixed(2)}</p>
                <p><b>Δ Failure Rate:</b> {result.deltas.deltaFailureRate}</p>
                <p><b>Δ Max Utilisation:</b> {result.deltas.deltaMaxUtilisation.toFixed(3)}</p>
              </div>
            </div>
          </div>

          {/* ================================================== */}
          {/* BASELINE VS SCENARIO (existing panel unchanged)    */}
          {/* ================================================== */}
          
          <h2>Baseline vs Scenario Comparison</h2>

          <div
            style={{
              display: "flex",
              gap: "20px",
              justifyContent: "space-between",
              marginTop: "10px",
            }}
          >
            {/* Baseline Panel */}
            <div
              style={{
                flex: 1,
                background: "#f7f7f7",
                padding: "15px",
                borderRadius: "10px",
                border: "1px solid #ccc",
              }}
            >
              <h3>Baseline</h3>
              <p><b>Service Level:</b> {result.globalBaseline.serviceLevel}</p>
              <p><b>Total Cost:</b> £{result.globalBaseline.totalCost.toFixed(2)}</p>
              <p><b>Cost per Delivery:</b> £{result.globalBaseline.costPerDelivery.toFixed(2)}</p>
              <p><b>Failed Deliveries:</b> {result.globalBaseline.failedDeliveries}</p>
              <p><b>Total Moves:</b> {result.globalBaseline.totalMoves}</p>
            </div>

            {/* Scenario Panel */}
            <div
              style={{
                flex: 1,
                background: "#eef5ff",
                padding: "15px",
                borderRadius: "10px",
                border: "1px solid #b6d4fe",
              }}
            >
              <h3>Scenario</h3>

              {/* Service Level */}
              {(() => {
                const t = trend(
                  result.globalBaseline.serviceLevel,
                  result.globalScenario.serviceLevel,
                  true
                );
                return (
                  <p>
                    <b>Service Level:</b>{" "}
                    <span style={{ color: t.color }}>
                      {result.globalScenario.serviceLevel} {t.arrow} ({t.percent})
                    </span>
                  </p>
                );
              })()}

              {/* Total Cost */}
              {(() => {
                const t = trend(
                  result.globalBaseline.totalCost,
                  result.globalScenario.totalCost,
                  false
                );
                return (
                  <p>
                    <b>Total Cost:</b>{" "}
                    <span style={{ color: t.color }}>
                      £{result.globalScenario.totalCost.toFixed(2)} {t.arrow} ({t.percent})
                    </span>
                  </p>
                );
              })()}

              {/* Cost per Delivery */}
              {(() => {
                const t = trend(
                  result.globalBaseline.costPerDelivery,
                  result.globalScenario.costPerDelivery,
                  false
                );
                return (
                  <p>
                    <b>Cost per Delivery:</b>{" "}
                    <span style={{ color: t.color }}>
                      £{result.globalScenario.costPerDelivery.toFixed(2)} {t.arrow} ({t.percent})
                    </span>
                  </p>
                );
              })()}

              {/* Failed Deliveries */}
              {(() => {
                const t = trend(
                  result.globalBaseline.failedDeliveries,
                  result.globalScenario.failedDeliveries,
                  false
                );
                return (
                  <p>
                    <b>Failed Deliveries:</b>{" "}
                    <span style={{ color: t.color }}>
                      {result.globalScenario.failedDeliveries} {t.arrow} ({t.percent})
                    </span>
                  </p>
                );
              })()}

              {/* Moves */}
              {(() => {
                const t = trend(
                  result.globalBaseline.totalMoves,
                  result.globalScenario.totalMoves,
                  false
                );
                return (
                  <p>
                    <b>Total Moves:</b>{" "}
                    <span style={{ color: t.color }}>
                      {result.globalScenario.totalMoves} {t.arrow} ({t.percent})
                    </span>
                  </p>
                );
              })()}
            </div>
          </div>

          {/* ================================================== */}
          {/* PER-DRONE COMPARISON (unchanged except labels)     */}
          {/* ================================================== */}
          <h2 style={{ marginTop: "35px" }}>Per-Drone Comparison</h2>

          <div style={{ display: "flex", flexDirection: "column", gap: "20px" }}>
            {result.perDroneBaseline.map((base, idx) => {
              const scenario = result.perDroneScenario.find(
                (d) => d.droneId === base.droneId
              );

              if (!scenario) return null;

              return (
                <div
                  key={idx}
                  style={{
                    display: "flex",
                    gap: "20px",
                    border: "1px solid #ccc",
                    padding: "15px",
                    borderRadius: "10px",
                    background: "#fafafa",
                  }}
                >
                  {/* Baseline */}
                  <div style={{ flex: 1 }}>
                    <h3>Drone {base.droneId} — Baseline</h3>
                    <p><b>Deliveries:</b> {base.deliveriesHandled}</p>
                    <p><b>Moves:</b> {base.movesUsed}</p>
                    <p><b>Utilisation:</b> {base.utilisation}</p>
                    <p><b>Average Cost:</b> £{base.averageCost.toFixed(2)}</p>
                  </div>

                  {/* Scenario */}
                  <div style={{ flex: 1 }}>
                    <h3>Drone {base.droneId} — Scenario</h3>

                    {/* Deliveries */}
                    {(() => {
                      const t = trend(base.deliveriesHandled, scenario.deliveriesHandled, true);
                      return (
                        <p><b>Deliveries:</b>{" "}
                          <span style={{ color: t.color }}>
                            {scenario.deliveriesHandled} {t.arrow} ({t.percent})
                          </span>
                        </p>
                      );
                    })()}

                    {/* Moves */}
                    {(() => {
                      const t = trend(base.movesUsed, scenario.movesUsed, false);
                      return (
                        <p><b>Moves:</b>{" "}
                          <span style={{ color: t.color }}>
                            {scenario.movesUsed} {t.arrow} ({t.percent})
                          </span>
                        </p>
                      );
                    })()}

                    {/* Utilisation */}
                    {(() => {
                      const t = trend(base.utilisation, scenario.utilisation, true);
                      return (
                        <p><b>Utilisation:</b>{" "}
                          <span style={{ color: t.color }}>
                            {scenario.utilisation} {t.arrow} ({t.percent})
                          </span>
                        </p>
                      );
                    })()}

                    {/* Cost */}
                    {(() => {
                      const t = trend(base.averageCost, scenario.averageCost, false);
                      return (
                        <p><b>Average Cost:</b>{" "}
                          <span style={{ color: t.color }}>
                            £{scenario.averageCost.toFixed(2)} {t.arrow} ({t.percent})
                          </span>
                        </p>
                      );
                    })()}
                  </div>
                </div>
              );
            })}
          </div>

          {/* MAP */}
          <MapView mapData={result.mapData} />

          {/* CHARTS */}
          <div
            style={{
              display: "flex",
              gap: "20px",
              marginTop: "40px",
              justifyContent: "space-between",
            }}
          >
            <div style={{ flex: 1 }}>
              <ServiceLevelChart result={result} />
            </div>

            <div style={{ flex: 1 }}>
              <TotalCostChart result={result} />
            </div>

            <div style={{ flex: 1 }}>
              <CostPerDeliveryChart result={result} />
            </div>
          </div>

          {/* RAW JSON */}
          <ResultPanel title="Raw JSON (Debug)">
            <pre
              style={{
                background: "#111",
                padding: "10px",
                color: "white",
                overflowX: "auto",
              }}
            >
              {JSON.stringify(result, null, 2)}
            </pre>
          </ResultPanel>
        </div>
      )}
    </form>
  );
}

export default SimulationForm;
