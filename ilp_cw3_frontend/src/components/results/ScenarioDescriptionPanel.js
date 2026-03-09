import React from "react";

function ScenarioDescriptionPanel({ request }) {
  if (!request) return null;

  return (
    <div
      style={{
        background: "#222",
        padding: "15px",
        borderRadius: "10px",
        marginTop: "20px",
        color: "white",
      }}
    >
      <h3 style={{ marginTop: 0 }}>Scenario Configuration</h3>

      <p><b>Scenario Type:</b> {request.scenarioType}</p>
      <p><b>Number of Deliveries:</b> {request.numberOfDeliveries}</p>
      <p><b>Pattern:</b> {request.pattern}</p>
      <p><b>Time Slot:</b> {request.timeSlot}</p>

      {request.scenarioType === "OUTAGE" && (
        <p><b>Offline Drone IDs:</b> {request.offlineDroneIds?.join(", ") || "None"}</p>
      )}

      {request.scenarioType === "HIGH_DEMAND" && (
        <p><b>Demand Multiplier:</b> {request.demandMultiplier}</p>
      )}

      {request.scenarioType === "WEATHER" && (
        <p><b>Weather Severity:</b> {request.weatherSeverity}</p>
      )}

      {request.scenarioType === "PEAK_TIME" && (
        <p><b>Peak-Time Adjustment Active</b></p>
      )}
    </div>
  );
}

export default ScenarioDescriptionPanel;
