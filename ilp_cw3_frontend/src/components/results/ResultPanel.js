import React, { useState } from "react";

function ResultPanel({ title, children }) {
  const [open, setOpen] = useState(true);

  return (
    <div style={{
      border: "1px solid #444",
      borderRadius: "6px",
      marginBottom: "15px",
      padding: "10px",
      background: "#1e1e1e",
      color: "white"
    }}>
      <div 
        onClick={() => setOpen(!open)}
        style={{
          cursor: "pointer",
          fontSize: "18px",
          fontWeight: "bold",
          marginBottom: "10px"
        }}
      >
        {open ? "▼ " : "► "} {title}
      </div>

      {open && <div>{children}</div>}
    </div>
  );
}

export default ResultPanel;
