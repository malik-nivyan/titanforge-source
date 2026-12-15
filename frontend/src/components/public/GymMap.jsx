import { useEffect, useMemo } from "react";
import { MapContainer, TileLayer, Marker, Popup, useMap } from "react-leaflet";
import { Link } from "react-router-dom";
import L from "leaflet";
import "leaflet/dist/leaflet.css";
import markerIcon2x from "leaflet/dist/images/marker-icon-2x.png";
import markerIcon from "leaflet/dist/images/marker-icon.png";
import markerShadow from "leaflet/dist/images/marker-shadow.png";
delete L.Icon.Default.prototype._getIconUrl;
L.Icon.Default.mergeOptions({
  iconRetinaUrl: markerIcon2x,
  iconUrl: markerIcon,
  shadowUrl: markerShadow,
});
const PAKISTAN_CENTER = [30.3753, 69.3451];
function MapViewport({ gyms }) {
  const map = useMap();
  useEffect(() => {
    map.invalidateSize();
    if (gyms.length === 1)
      map.setView([gyms[0].latitude, gyms[0].longitude], 14, {
        animate: false,
      });
    else if (gyms.length > 1)
      map.fitBounds(
        L.latLngBounds(gyms.map((g) => [g.latitude, g.longitude])),
        { padding: [28, 28], maxZoom: 13, animate: false },
      );
    else map.setView(PAKISTAN_CENTER, 5, { animate: false });
    if (!("ResizeObserver" in window)) return;
    const observer = new ResizeObserver(() =>
      map.invalidateSize({ animate: false }),
    );
    observer.observe(map.getContainer());
    return () => observer.disconnect();
  }, [gyms, map]);
  return null;
}
export default function GymMap({ gyms, height = 420 }) {
  const withCoords = useMemo(
    () =>
      gyms.filter(
        (g) =>
          g.latitude != null &&
          g.longitude != null &&
          Number.isFinite(Number(g.latitude)) &&
          Number.isFinite(Number(g.longitude)) &&
          Math.abs(Number(g.latitude)) <= 90 &&
          Math.abs(Number(g.longitude)) <= 180,
      ),
    [gyms],
  );
  return (
    <div className="plate map-wrap" style={{ overflow: "hidden", height }}>
      <MapContainer
        center={PAKISTAN_CENTER}
        zoom={5}
        style={{ height: "100%", width: "100%" }}
      >
        <MapViewport gyms={withCoords} />
        <TileLayer
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap contributors</a>'
          url="https://tile.openstreetmap.org/{z}/{x}/{y}.png"
        />
        {withCoords.map((gym) => (
          <Marker key={gym.gymId} position={[gym.latitude, gym.longitude]}>
            <Popup>
              <strong>{gym.name}</strong>
              <br />
              {gym.city}
              <br />
              <Link to={"/gyms/" + gym.gymId}>View details →</Link>
            </Popup>
          </Marker>
        ))}
      </MapContainer>
    </div>
  );
}
