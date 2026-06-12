import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import 'leaflet/dist/leaflet.css';
import { authFetch, getUserId } from '../utils/auth';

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
  category?: string | null;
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

const CATEGORY_CONFIG: Record<string, { color: string; label: string }> = {
  SIGHTS:            { color: '#8B5CF6', label: 'Sehenswürdigkeit' },
  OFFICIAL_BUILDING: { color: '#3B82F6', label: 'Öffentliches Gebäude' },
  RESTAURANT:        { color: '#F97316', label: 'Restaurant' },
  PARK:              { color: '#22C55E', label: 'Park' },
};

const DEFAULT_COLOR = '#6B7280';

function pinSvg(color: string): string {
  return `<svg width="24" height="36" viewBox="0 0 24 36" xmlns="http://www.w3.org/2000/svg">
    <path d="M12 0C5.4 0 0 5.4 0 12c0 9 12 24 12 24s12-15 12-24C24 5.4 18.6 0 12 0z" fill="${color}" stroke="white" stroke-width="1.5"/>
    <circle cx="12" cy="12" r="4.5" fill="white"/>
  </svg>`;
}

function createMarkerIcon(color: string) {
  return L.divIcon({
    html: pinSvg(color),
    iconSize: [24, 36],
    iconAnchor: [12, 36],
    popupAnchor: [0, -38],
    className: '',
  });
}

const MAP_CENTER: [number, number] = [51.5140256031405, 7.463006133242843];
const MAP_ZOOM = 13;

type VisitStatus = 'idle' | 'loading' | 'success' | 'error';

interface VisitButtonProps {
  mapObjectId: number;
  mapObjectType: string;
  points: number;
}

function VisitButton({ mapObjectId, mapObjectType, points }: VisitButtonProps) {
  const [status, setStatus] = useState<VisitStatus>('idle');

  const handleClick = () => {
    const userId = getUserId();
    if (!userId) {
      setStatus('error');
      return;
    }
    setStatus('loading');
    authFetch('/api/visit', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ userId, mapObjectId, mapObjectType, points }),
    })
      .then(res => {
        if (!res.ok) throw new Error('non-ok response');
        setStatus('success');
      })
      .catch(() => setStatus('error'));
  };

  if (status === 'success') {
    return <div style={{ color: 'green', marginTop: '6px' }}>Besucht! (+{points} Punkte)</div>;
  }
  if (status === 'error') {
    return <div style={{ color: 'red', marginTop: '6px' }}>Fehler</div>;
  }

  return (
    <button
      type="button"
      disabled={status === 'loading'}
      onClick={handleClick}
      style={{ marginTop: '6px', cursor: status === 'loading' ? 'wait' : 'pointer' }}
    >
      {status === 'loading' ? 'Lädt ...' : 'Besuchen'}
    </button>
  );
}

function Map() {
  const [mapObjects, setMapObjects] = useState<MapObject[]>([]);

  useEffect(() => {
    authFetch('/map')
      .then<MapObject[]>(res => res.json())
      .then(data => setMapObjects(data))
      .catch(console.error);
  }, []);

  return (
    <div style={{ position: 'relative', flex: 1, minWidth: 0, minHeight: 0 }}>
      <MapContainer
        center={MAP_CENTER}
        zoom={MAP_ZOOM}
        style={{ width: '100%', height: '100%' }}
      >
        <TileLayer
          url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
          attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
        />
        {mapObjects.map(obj => {
          const color = obj.category ? (CATEGORY_CONFIG[obj.category]?.color ?? DEFAULT_COLOR) : DEFAULT_COLOR;
          return (
            <Marker key={obj.id} position={[obj.latitude, obj.longitude] as [number, number]} icon={createMarkerIcon(color)}>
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
                {obj.category && (
                  <VisitButton
                    mapObjectId={obj.id}
                    mapObjectType={obj.category}
                    points={obj.scorePoints}
                  />
                )}
              </Popup>
            </Marker>
          );
        })}
      </MapContainer>

      <div style={{
        position: 'absolute',
        bottom: '24px',
        right: '10px',
        zIndex: 1000,
        background: 'white',
        padding: '10px 14px',
        borderRadius: '8px',
        boxShadow: '0 2px 8px rgba(0,0,0,0.25)',
        fontSize: '13px',
        lineHeight: '1.5',
      }}>
        {Object.entries(CATEGORY_CONFIG).map(([key, { color, label }]) => (
          <div key={key} style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '2px' }}>
            <svg width="14" height="21" viewBox="0 0 24 36" xmlns="http://www.w3.org/2000/svg" style={{ flexShrink: 0 }}>
              <path d="M12 0C5.4 0 0 5.4 0 12c0 9 12 24 12 24s12-15 12-24C24 5.4 18.6 0 12 0z" fill={color} stroke="white" strokeWidth="1.5"/>
              <circle cx="12" cy="12" r="4.5" fill="white"/>
            </svg>
            <span>{label}</span>
          </div>
        ))}
      </div>
    </div>
  );
}

export default Map;
