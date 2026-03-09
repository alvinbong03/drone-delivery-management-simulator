// src/components/maps/MapView.js
import React from "react";
import {
  MapContainer,
  TileLayer,
  Marker,
  Popup,
  Tooltip,
  Polygon,
  Polyline,
} from "react-leaflet";

import MarkerClusterGroup from "react-leaflet-cluster";
import L from "leaflet";

// Fix Leaflet default icon issue
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: require("leaflet/dist/images/marker-icon-2x.png"),
  iconUrl: require("leaflet/dist/images/marker-icon.png"),
  shadowUrl: require("leaflet/dist/images/marker-shadow.png"),
});

// Delivery icons
const greenIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-green.png",
  shadowUrl: require("leaflet/dist/images/marker-shadow.png"),
  iconSize: [25, 41],
  iconAnchor: [12, 41],
});

const redIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-red.png",
  shadowUrl: require("leaflet/dist/images/marker-shadow.png"),
  iconSize: [25, 41],
  iconAnchor: [12, 41],
});

// Drone colours
const droneColors = [
  "#00bfff",
  "#ff7f0e",
  "#2ca02c",
  "#d62728",
  "#9467bd",
  "#8c564b",
  "#e377c2",
  "#7f7f7f",
  "#bcbd22",
  "#17becf",
];

function MapView({ mapData }) {
  if (!mapData) return null;

  const {
    servicePoints = [],
    droneStartPositions = [],
    deliveries = [],
    restrictedAreas = [],
    cw2Result,
  } = mapData;

  return (
    <div style={{ height: "520px", marginTop: "30px", position: "relative" }}>
      <h2>Map View</h2>

      {/* Floating legend in top left corner */}
      {cw2Result?.dronePaths && (
        <div
          style={{
            position: "absolute",
            top: "80px",
            left: "15px",
            zIndex: 999,
            background: "white",
            padding: "10px",
            borderRadius: "8px",
            boxShadow: "0 0 6px rgba(0,0,0,0.2)",
            maxHeight: "300px",
            overflowY: "auto",
          }}
        >
          <h4 style={{ marginTop: 0 }}>Legend</h4>
          {cw2Result.dronePaths.map((dp, idx) => (
            <div
              key={idx}
              style={{ display: "flex", alignItems: "center", marginBottom: 4 }}
            >
              <div
                style={{
                  width: 22,
                  height: 6,
                  background: droneColors[idx % droneColors.length],
                  marginRight: 8,
                }}
              ></div>
              <span>Drone {dp.droneId}</span>
            </div>
          ))}
        </div>
      )}

      <MapContainer
        center={[55.944, -3.187]}
        zoom={13}
        style={{ height: "100%", width: "100%" }}
      >
        <TileLayer
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution="&copy; OpenStreetMap contributors"
        />

        {/* Service Points */}
        {servicePoints.map((sp) => (
          <Marker key={sp.id} position={[sp.lat, sp.lng]}>
            <Tooltip>{`Service Point: ${sp.name}`}</Tooltip>
            <Popup>
              <b>{sp.name}</b> <br />
              ID: {sp.id}
            </Popup>
          </Marker>
        ))}

        {/* Drone Start Positions */}
        {droneStartPositions.map((dr) => (
          <Marker key={dr.droneId} position={[dr.lat, dr.lng]}>
            <Tooltip>{`Drone ${dr.droneId}`}</Tooltip>
            <Popup>
              <b>Drone {dr.droneId}</b> <br />
              Service Point: {dr.servicePointId}
            </Popup>
          </Marker>
        ))}

        {/* Flight paths */}
        {cw2Result?.dronePaths?.map((dp, idx) => {
          const color = droneColors[idx % droneColors.length];

          const fullPath =
            dp.deliveries
              ?.flatMap((sdp) =>
                sdp.flightPath
                  ?.filter((p) => p.lat != null && p.lng != null)
                  .map((p) => [p.lat, p.lng])
              ) || [];

          if (fullPath.length < 2) return null;

          return (
            <Polyline
              key={idx}
              positions={fullPath}
              pathOptions={{
                color,
                weight: 4,
                opacity: 0.9,
              }}
            >
              <Tooltip sticky>{`Drone ${dp.droneId}`}</Tooltip>
              <Popup>
                <b>Drone {dp.droneId}</b>
                <br />
                Deliveries: {dp.deliveries.length}
              </Popup>
            </Polyline>
          );
        })}

        {/* Deliveries */}
        <MarkerClusterGroup chunkedLoading>
          {deliveries.map((d) => (
            <Marker
              key={d.deliveryId}
              position={[d.lat, d.lng]}
              icon={d.success ? greenIcon : redIcon}
            >
              <Tooltip>{`Delivery ${d.deliveryId}`}</Tooltip>
              <Popup>
                <b>Delivery {d.deliveryId}</b>
                <br />
                Status: {d.success ? "Successful" : "Failed"}
              </Popup>
            </Marker>
          ))}
        </MarkerClusterGroup>

        {/* Restricted Areas */}
        {restrictedAreas.map((area) => (
          <Polygon
            key={area.id}
            positions={area.vertices.map((v) => [v.lat, v.lng])}
            pathOptions={{ color: "red", opacity: 0.5, weight: 1 }}
          />
        ))}
      </MapContainer>
    </div>
  );
}

export default MapView;
