import React from "react";
import { Bar } from "react-chartjs-2";
import {
  Chart as ChartJS,
  CategoryScale,
  LinearScale,
  BarElement,
  Title,
  Tooltip,
  Legend,
} from "chart.js";

ChartJS.register(CategoryScale, LinearScale, BarElement, Title, Tooltip, Legend);

function TotalCostChart({ result }) {
  if (!result || !result.globalBaseline || !result.globalScenario) {
    return null;
  }

  const baselineCost = result.globalBaseline.totalCost ?? 0;
  const scenarioCost = result.globalScenario.totalCost ?? 0;

  const data = {
    labels: ["Baseline", "Scenario"],
    datasets: [
      {
        label: "Total Cost (£)",
        data: [baselineCost, scenarioCost],
        backgroundColor: ["#4e79a7", "#f28e2c"],
        borderColor: ["#3b5c82", "#b5671f"],
        borderWidth: 2,
        borderRadius: 8,
      },
    ],
  };

  const options = {
    responsive: true,
    plugins: {
      legend: {
        position: "top",
        labels: { color: "white" },
      },
      title: {
        display: true,
        text: "Total Cost Comparison",
        color: "white",
        font: { size: 20, weight: "bold" },
      },
      tooltip: {
        callbacks: {
          label: (context) => `£${context.parsed.y.toFixed(2)}`,
        },
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        ticks: { color: "white" },
        grid: { color: "rgba(255,255,255,0.1)" },
      },
      x: {
        ticks: { color: "white" },
        grid: { color: "rgba(255,255,255,0.1)" },
      },
    },
  };

  return (
    <div
      style={{
        marginTop: "30px",
        background: "#1e1e1e",
        padding: "15px",
        borderRadius: "10px",
      }}
    >
      <Bar data={data} options={options} />
    </div>
  );
}

export default TotalCostChart;
