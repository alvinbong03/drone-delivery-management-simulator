// src/components/charts/CostPerDeliveryChart.js
import React from "react";
import { Bar } from "react-chartjs-2";
import {
  Chart as ChartJS,
  BarElement,
  CategoryScale,
  LinearScale,
  Tooltip,
  Legend,
  Title,
} from "chart.js";

ChartJS.register(BarElement, CategoryScale, LinearScale, Tooltip, Legend, Title);

function CostPerDeliveryChart({ result }) {
  if (!result || !result.globalBaseline || !result.globalScenario) {
    return null;
  }

  const baselineCost = result.globalBaseline.costPerDelivery ?? 0;
  const scenarioCost = result.globalScenario.costPerDelivery ?? 0;

  const data = {
    labels: ["Baseline", "Scenario"],
    datasets: [
      {
        label: "Cost Per Delivery (£)",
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
        labels: {
          color: "#ffffff",
          font: { size: 14 },
        },
      },
      title: {
        display: true,
        text: "Cost Per Delivery Comparison",
        color: "#ffffff",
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
        ticks: {
          color: "white",
          callback: (value) => `£${value}`,
        },
        grid: { color: "rgba(255,255,255,0.1)" },
        title: {
          display: true,
          text: "Cost (£)",
          color: "white",
        },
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

export default CostPerDeliveryChart;
