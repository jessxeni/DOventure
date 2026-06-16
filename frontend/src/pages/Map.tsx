import { useEffect, useState } from 'react';
import { MapContainer, TileLayer, Marker, Popup, useMap } from 'react-leaflet';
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

interface SearchPanelProps {
  mapObjects: MapObject[];
}

function SearchPanel({ mapObjects }: SearchPanelProps) {
  const map = useMap();
  const [searchTerm, setSearchTerm] = useState('');
  const [showDropdown, setShowDropdown] = useState(false);
  const [highlightedIndex, setHighlightedIndex] = useState<number>(-1);

  const normalizedTerm = searchTerm.trim().toLowerCase();
  const suggestions = normalizedTerm === '' ? [] : mapObjects.filter(o => o.name.toLowerCase().includes(normalizedTerm)).slice(0, 8);

  const selectSuggestion = (obj: MapObject) => {
    setSearchTerm(obj.name);
    setShowDropdown(false);
    if (!map) return;
    const latlng: [number, number] = [obj.latitude, obj.longitude];
    try { map.closePopup(); } catch (e) {}
    const escapeHtml = (value: string) =>
      value.replace(/[&<>"']/g, (c) => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;',
      }[c]!));

    const safeHttpUrl = (url: string) => {
      try {
        const u = new URL(url, window.location.origin);
        return (u.protocol === 'http:' || u.protocol === 'https:') ? u.toString() : null;
      } catch {
        return null;
      }
    };

    const buildPopupHtml = (o: MapObject) => {
      const parts: string[] = [];
      const name = escapeHtml(o.name);

      const safeImg = o.imageUrl ? safeHttpUrl(o.imageUrl) : null;
      if (safeImg) {
        parts.push(
          `<div style="margin-bottom:6px"><img src="${escapeHtml(safeImg)}" style="width:100%;max-width:200px;height:120px;object-fit:cover;border-radius:4px;display:block;" alt="${name}"></div>`,
        );
      }

      parts.push(`<div style="font-weight:700;margin-bottom:6px">${name}</div>`);
      if (o.isAchievement) parts.push('<div style="color:green;font-weight:600;margin-bottom:4px">Achievement</div>');
      if (o.type) parts.push(`<div>Typ: ${escapeHtml(BUILDING_TYPE_LABELS[o.type] ?? o.type)}</div>`);
      if (o.description) parts.push(`<div style="margin-top:6px">${escapeHtml(o.description)}</div>`);
      if (o.openingHours) parts.push(`<div>Öffnungszeiten: ${escapeHtml(o.openingHours)}</div>`);
      if (o.rating != null) parts.push(`<div>Bewertung: ${o.rating} / 5</div>`);
      if (o.scorePoints > 0) parts.push(`<div>Punkte: ${o.scorePoints}</div>`);
      if (o.menu) parts.push(`<div>Menü: ${escapeHtml(o.menu)}</div>`);
      if (o.dogsLeashed != null) parts.push(`<div>Hunde: ${o.dogsLeashed ? 'Leinenpflicht' : 'Frei laufen erlaubt'}</div>`);
      if (o.areaSize != null) parts.push(`<div>Fläche: ${o.areaSize} m²</div>`);
      if (o.events && o.events.length > 0) {
        const eventsHtml = o.events.map(e => `<li>${escapeHtml(e)}</li>`).join('');
        parts.push(`<div>Veranstaltungen:<ul style="margin:0;padding-left:1.2em">${eventsHtml}</ul></div>`);
      }

      const safeLink = o.link ? safeHttpUrl(o.link) : null;
      if (safeLink) {
        parts.push(`<div><a href="${escapeHtml(safeLink)}" target="_blank" rel="noopener noreferrer">Zur Website</a></div>`);
      }

      return parts.join('');
    };

    const html = buildPopupHtml(obj);
    try {
      L.popup({ maxWidth: 320 }).setLatLng(latlng).setContent(html).openOn(map);
      map.flyTo(latlng, 16, { duration: 1 });
    } catch (e) { console.error(e); }
  };

  return (
    <div style={{ position: 'absolute', top: '16px', right: '16px', zIndex: 1100, width: '25%', minWidth: 220, maxWidth: 380 }}>
      <div style={{ background: 'white', padding: '10px', borderRadius: 8, boxShadow: '0 2px 10px rgba(0,0,0,0.18)' }}>
        <label style={{ display: 'block', fontSize: 12, color: '#333', marginBottom: 6 }}>Ort suchen</label>
        <input
          type="search"
          value={searchTerm}
          onChange={(e) => { setSearchTerm(e.target.value); setShowDropdown(true); setHighlightedIndex(-1); }}
          onKeyDown={(e) => {
            if (!showDropdown || suggestions.length === 0) return;
            if (e.key === 'ArrowDown') { e.preventDefault(); setHighlightedIndex(i => Math.min(i + 1, suggestions.length - 1)); }
            else if (e.key === 'ArrowUp') { e.preventDefault(); setHighlightedIndex(i => Math.max(i - 1, -1)); }
            else if (e.key === 'Enter') { e.preventDefault(); if (highlightedIndex >= 0) selectSuggestion(suggestions[highlightedIndex]); }
            else if (e.key === 'Escape') { setShowDropdown(false); setHighlightedIndex(-1); }
          }}
          onFocus={() => setShowDropdown(true)}
          onBlur={() => setTimeout(() => setShowDropdown(false), 150)}
          placeholder="Name eingeben..."
          style={{ width: '100%', padding: '8px 10px', borderRadius: 6, border: '1px solid #ddd', boxSizing: 'border-box' }}
        />
        {showDropdown && suggestions.length > 0 && (
          <div style={{ marginTop: 8, maxHeight: 260, overflow: 'auto', borderTop: '1px solid #eee' }}>
            {suggestions.map((s, idx) => (
              <div key={s.id} onMouseDown={(ev) => { ev.preventDefault(); selectSuggestion(s); }} onMouseEnter={() => setHighlightedIndex(idx)} style={{ padding: '8px 6px', cursor: 'pointer', borderBottom: '1px solid #f3f3f3', background: highlightedIndex === idx ? '#e3f2fd' : 'transparent' }}>
                <div style={{ fontWeight: 600 }}>{s.name}</div>
                <div style={{ fontSize: 12, color: '#666' }}>{s.openingHours ?? ''}</div>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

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
        <SearchPanel mapObjects={mapObjects} />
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
