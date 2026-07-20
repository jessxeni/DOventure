import { Marker, Popup } from 'react-leaflet';
import L from 'leaflet';
import VisitButton from './VisitButton.tsx';
import {MapObject} from "../../types-and-constants/MapObject.ts";
import {BUILDING_TYPE_LABELS} from "../../types-and-constants/BuildingTypeLabels.ts";

interface MapMarkerProps {
    mapObject: MapObject;
    color: string;
}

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

function MapMarker({ mapObject: obj, color }: MapMarkerProps) {
    return (
        <Marker
            position={[obj.latitude, obj.longitude] as [number, number]}
            icon={createMarkerIcon(color)}
        >
            <Popup>
                {obj.imageUrl && (
                    <img
                        src={obj.imageUrl}
                        alt={obj.name}
                        style={{
                            width: '100%',
                            maxWidth: '200px',
                            height: '120px',
                            objectFit: 'cover',
                            borderRadius: '4px',
                            marginBottom: '6px',
                            display: 'block',
                        }}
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
                            {obj.events.map((e, i) => (
                                <li key={i}>{e}</li>
                            ))}
                        </ul>
                    </div>
                )}
                {obj.link && (
                    <div>
                        <a href={obj.link} target="_blank" rel="noopener noreferrer">
                            Zur Website
                        </a>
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
}

export default MapMarker;