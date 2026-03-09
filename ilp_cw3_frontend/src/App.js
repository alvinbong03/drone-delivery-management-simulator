import React, { useState } from "react";
import SimulationForm from "./components/SimulationForm";
import ResultsPanel from "./ResultsPanel";

function App() {
  const [result, setResult] = useState(null);

  return (
    <div style={{ padding: "20px" }}>
      <h1>Drone Simulation UI</h1>

      <SimulationForm onResult={setResult} />

      <ResultsPanel result={result} />
    </div>
  );
}

export default App;
