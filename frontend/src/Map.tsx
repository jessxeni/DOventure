import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';

interface MapObject {
  id: number;
  name: string;
  openingHours: string | null;
  link: string | null;
  latitude: number;
  longitude: number;
  rating: number | null;
  scorePoints: number;
  isAchievement: boolean | null;
  // OfficialBuilding
  type?: string | null;
  // Restaurant
  menu?: string | null;
  // Park & Sights
  description?: string | null;
  // Park
  dogsLeashed?: boolean | null;
  areaSize?: number | null;
  events?: string[] | null;
}

const BUILDING_TYPE_LABELS: Record<string, string> = {
  TRAIN_STATION: 'Bahnhof',
  OFFICE: 'Büro',
  EDUCATIONAL_INSTITUTION: 'Bildungseinrichtung',
  MUSEUM: 'Museum',
  HOSPITAL: 'Krankenhaus',
  LIBRARY: 'Bibliothek',
};

const MAP_CENTER: [number, number] = [51.5140256031405, 7.463006133242843];
const MAP_ZOOM = 13;

function Map() {
  const [mapObjects, setMapObjects] = useState<MapObject[]>([]);

  useEffect(() => {
    fetch('/map')
      .then<MapObject[]>(res => res.json())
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
        <Marker key={obj.id} position={[obj.latitude, obj.longitude] as [number, number]}>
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
