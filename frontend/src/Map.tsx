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
  imageUrl?: string | null;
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
            {obj.imageUrl && (
              <img
                src={obj.imageUrl}
                alt={obj.name}
                style={{ width: '100%', maxWidth: '200px', height: '120px', objectFit: 'cover', borderRadius: '4px', marginBottom: '6px', display: 'block' }}
              />
            )}
            <strong>{obj.name}</strong>
            {obj.isAchievement && <div>Achievement</div>}
            {obj.type && <div>Typ: {BUILDING_TYPE_LABELS[obj.type] ?? obj.type}</div>}
            {obj.description && <div>{obj.description}</div>}
            {obj.openingHours && <div>Öffnungszeiten: {obj.openingHours}</div>}
            {obj.rating != null && <div>Bewertung: {obj.rating} / 5</div>}
            {obj.scorePoints > 0 && <div>Punkte: {obj.scorePoints}</div>}
            {obj.menu && <div>Menü: {obj.menu}</div>}
            {obj.dogsLeashed != null && (
                <div>Hunde: {obj.dogsLeashed ? 'Leinenpflicht' : 'Frei laufen erlaubt'}</div>
            )}
            {obj.areaSize != null && <div>Fläche: {obj.areaSize} m²</div>}
            {obj.events && obj.events.length > 0 && (
                <div>
                  <div>Veranstaltungen:</div>
                  <ul style={{ margin: 0, paddingLeft: '1.2em' }}>
                    {obj.events.map((e, i) => <li key={i}>{e}</li>)}
                  </ul>
                </div>
            )}
            {obj.link && (
                <div>
                  <a href={obj.link} target="_blank" rel="noopener noreferrer">Zur Website</a>
                </div>
            )}
          </Popup>
        </Marker>
      ))}
    </MapContainer>
  );
}

export default Map;
