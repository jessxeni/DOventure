import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';

const MAP_CENTER = [51.1, 10.4];
const MAP_ZOOM = 6;

function Map() {
  const [mapObjects, setMapObjects] = useState([]);

  useEffect(() => {
    fetch('/map')
      .then(res => res.json())
      .then(data => setMapObjects(data))
      .catch(console.error);
  }, []);

  return (
    <MapContainer
      center={MAP_CENTER}
      zoom={MAP_ZOOM}
      style={{ width: '50vw', height: '50vh' }}
    >
      <TileLayer
        url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
        attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
      />
      {mapObjects.map(obj => (
        <Marker key={obj.id} position={[obj.latitude, obj.longitude]}>
          <Popup>
            <strong>{obj.name}</strong>
            {obj.openingHours && <div>Öffnungszeiten: {obj.openingHours}</div>}
            {obj.rating != null && <div>Bewertung: {obj.rating}</div>}
            {obj.link && <div><a href={obj.link} target="_blank" rel="noopener noreferrer">Mehr Info</a></div>}
          </Popup>
        </Marker>
      ))}
    </MapContainer>
  );
}

export default Map;
