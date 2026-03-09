# ILP CW3 – What-If Simulation System

This project implements the full What-If Simulation required for CW3.  
The submission contains two folders:

- **`ilp_cw1/`** → Spring Boot backend  
- **`ilp_cw3_frontend/`** → React frontend  

Both folders must sit in the root of the submission zip exactly as provided.

---

## 1. Prerequisites

### **Backend**
- Java **21**
- Maven Wrapper (included) — *no global Maven installation required*

### **Frontend**
- Node.js **v24.11.1** (version used during development)
- npm **11.6.2**

---

## 2. Running the Backend

In a terminal, navigate to: **`ilp_cw1/`**
### **Windows** (recommended)
```.\mvnw.cmd clean spring-boot:run```

If the above fails (windows alternative):

```.\mvnw spring-boot:run ```


### **macOS / Linux**
```./mvnw spring-boot:run```

The backend starts on: http://localhost:8080

---
## 3. Running the Frontend

Open a second terminal and navigate to:
**`ilp_cw1_frontend/`**

### Install dependencies:

```npm install```

### Start the React app:

```npm start```

The backend starts on: http://localhost:3000


It automatically communicates with the backend on port **8080**.

---

## 4. Implemented Features

### **What-If Scenarios**

| Scenario | Description |
|---------|-------------|
| **OUTAGE** | Simulates one or more drones going offline. Remaining drones must compensate. |
| **HIGH_DEMAND** | Increases delivery count using a multiplier. Tests how system handles increased demand. |
| **WEATHER** | Severe weather increases delivery costs using a severity multiplier. |
| **PEAK_TIME** | Simulates rush-hour congestion with increased workload and move counts. |

---

## 5. Frontend Capabilities

### **Input Form**
- Scenario selector
- Scenario description panel (automatically updates)
- Number of deliveries
- Delivery pattern (CLUSTERED, SPREAD, SHORT, MEDIUM, LONG)
- Time slot (MORNING, MIDDAY, EVENING)

### **Scenario-specific fields**
- **OUTAGE:** Offline drone IDs  
- **HIGH_DEMAND:** Demand multiplier  
- **WEATHER:** Severity (0–1)

---

### **Output & Visualisation**

#### **Baseline vs Scenario Comparison**
- Two-column layout for side-by-side comparison 
- Trend arrows (`▲ ▼ ➖`)  
- Colour coding (`green = better`, `red = worse`)  
- Percentage change beside each metric  

#### **Per-Drone Comparison Table**
- Each drone data shown in its own row  
- Baseline vs Scenario values  
- Trend arrows + % change  

#### **Interactive Map**
- Leaflet map with:
  - Service points  
  - Drone start markers  
  - Restricted areas (polygons)  
  - Clickable, coloured flight paths  
  - Drone flight path legend (non-blocking UI)

#### **Charts**
- Service Level Chart  
- Total Cost Chart  
- Cost Per Delivery Chart  

#### **Raw JSON Output**
- Collapsible-style panel  
- Shows full backend response for debugging

---

## 6. Test Scenarios for Verification

### **Test 1 — OUTAGE**

> Scenario: OUTAGE <br>
Deliveries: 20 <br>
Pattern: SPREAD <br>
Offline Drones: 1 <br>

*Note: OUTAGE depends on ILP Endpoints JSON drone information input and may affect path computation and performance, so a few more tries may be needed for this scenario to obtain desired result.*

### **Test 2 — HIGH DEMAND**

> Scenario: HIGH_DEMAND <br>
Deliveries: 20 <br>
Pattern: SPREAD <br>
Multiplier: 2.0 <br>


### **Test 3 — WEATHER**

> Scenario: WEATHER <br>
Deliveries: 20 <br>
Pattern: MEDIUM <br>
Weather Severity: 2 <br>


### **Test 4 — PEAK TIME**

> Scenario: PEAK_TIME <br>
Deliveries: 20 <br>
Pattern: LONG <br>
Time Slot: EVENING <br>


---

## 7. Troubleshooting

### **PowerShell blocks npm commands**
If you see: ```running scripts is disabled on this system```

run:

```Set-ExecutionPolicy -Scope CurrentUser RemoteSigned```
