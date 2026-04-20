import React, { useEffect, useState } from "react";

import { MapContainer, TileLayer, Marker, Popup } from "react-leaflet";
import "leaflet/dist/leaflet.css";
import L from "leaflet";
import { detectedListApiCall, lostListApiCall } from "./ApiCalls";
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: require("leaflet/dist/images/marker-icon-2x.png"),
  iconUrl: require("leaflet/dist/images/marker-icon.png"),
  shadowUrl: require("leaflet/dist/images/marker-shadow.png"),
});

var lostIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-red.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png",
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});

var detectedIcon = new L.Icon({
  iconUrl:
    "https://raw.githubusercontent.com/pointhi/leaflet-color-markers/master/img/marker-icon-2x-blue.png",
  shadowUrl:
    "https://cdnjs.cloudflare.com/ajax/libs/leaflet/0.7.7/images/marker-shadow.png",
  iconSize: [25, 41],
  iconAnchor: [12, 41],
  popupAnchor: [1, -34],
  shadowSize: [41, 41],
});
const position = [42.1421398, 24.7253872];

function Map() {
  const [pageLost, setPageLost] = useState({
    page: 0,
    size: 1000,
    empty: true,
    status: "NEW",
  });
  const [pageDetected, setPageDetected] = useState({
    page: 0,
    size: 1000,
    empty: true,
  });

  useEffect(() => {
    lostListApiCall(pageLost)
      .then((response) => setPageLost(response.data))
      .catch((error) => console.error("Error fetching data:", error));
  }, []);

  useEffect(() => {
    detectedListApiCall(pageDetected)
      .then((response) => setPageDetected(response.data))
      .catch((error) => console.error("Error fetching data:", error));
  }, []);

  return (
    <MapContainer
      center={position}
      zoom={13}
      style={{ height: "100vh", width: "100%" }}
    >
      <TileLayer
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
      />
      {pageLost != null &&
        !pageLost.empty &&
        pageLost["content"].map((item) => (
          <Marker
            position={item.lat !== null ? [item.lat, item.lon] : position}
            icon={lostIcon}
          >
            <Popup>
              <img src={item.thumbnail} alt="..." />
              <p />
              <div>{item.reported_at}</div>
              <p />
              <a href={item.origin}>Source</a>
            </Popup>
          </Marker>
        ))}
      {pageDetected != null &&
        !pageDetected.empty &&
        pageDetected["content"].map((item) => (
          <Marker
            position={item.lat !== null ? [item.lat, item.lon] : position}
            icon={detectedIcon}
          >
            <Popup>
              <img src={item.thumbnail} alt="..." />
              <p />
              <div>{item.reported_at}</div>
              <p />
              <a href={item.origin}>Source</a>
            </Popup>
          </Marker>
        ))}
    </MapContainer>
  );
}

export default Map;
