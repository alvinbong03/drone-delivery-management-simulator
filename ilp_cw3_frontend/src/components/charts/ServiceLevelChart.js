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

function ServiceLevelChart({ result }) {
  if (!result || !result.globalBaseline || !result.globalScenario) {
    return null;
  }

  const baseline = result.globalBaseline.serviceLevel ?? 0;
  const scenario = result.globalScenario.serviceLevel ?? 0;

  const data = {
    labels: ["Baseline", "Scenario"],
    datasets: [
      {
        label: "Service Level (%)",
        data: [baseline * 100, scenario * 100],  // convert to percentage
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
        labels: { color: "#ffffff" },
      },
      title: {
        display: true,
        text: "Service Level Comparison",
        color: "#ffffff",
        font: { size: 20, weight: "bold" },
      },
      tooltip: {
        callbacks: {
          label: (context) => `${context.parsed.y.toFixed(1)}%`,
        },
      },
    },
    scales: {
      y: {
        beginAtZero: true,
        max: 100,
        ticks: {
          color: "white",
          callback: (value) => `${value}%`,
        },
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

export default ServiceLevelChart;
