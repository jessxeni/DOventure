import {useEffect, useState} from 'react';
import {MapContainer, TileLayer} from 'react-leaflet';
import 'leaflet/dist/leaflet.css';
import {authFetch} from '../utils/auth';
import {MapObject} from "../types-and-constants/MapObject.ts";
import {CATEGORY_CONFIG, DEFAULT_COLOR} from "../types-and-constants/CategoryConfig.ts";
import {MAP_CENTER, MAP_ZOOM} from "../types-and-constants/MapConfig.ts";
import SearchPanel from "../components/map/SearchPanel.tsx";
import MapMarker from "../components/map/MapMarker.tsx";
import Legend from "../components/map/Legend.tsx";
import FilterPanel from "../components/map/FilterPanel.tsx";

function Map() {
    const [mapObjects, setMapObjects] = useState<MapObject[]>([]);
    const [filters, setFilters] = useState({
        category: '',
        isOpen: false,
        minRating: 0,
        visited: 'any',
    });

    useEffect(() => {
        authFetch('/map')
            .then<MapObject[]>(res => res.json())
            .then(data => setMapObjects(data))
            .catch(console.error);
    }, []);

    useEffect(() => {
        const params = new URLSearchParams();

        if (filters.category) params.append('category', filters.category);
        if (filters.isOpen) params.append('isOpen', 'true');
        if (filters.minRating > 0) params.append('rating', String(filters.minRating));
        if (filters.visited === 'visited') {
            params.append('visited', 'true');
        }
        if (filters.visited === 'not_visited') {
            params.append('visited', 'false');
        }
        authFetch(`/map?${params.toString()}`)
            .then(res => res.json())
            .then(data => setMapObjects(data))
            .catch(console.error);
    }, [filters]);

    return (
        <div style={{position: 'relative', flex: 1, minWidth: 0, minHeight: 0}}>
            <MapContainer
                center={MAP_CENTER}
                zoom={MAP_ZOOM}
                style={{width: '100%', height: '100%'}}
            >
                <TileLayer
                    url="https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png"
                    attribution='&copy; <a href="https://www.openstreetmap.org/copyright">OpenStreetMap</a> contributors'
                />
                <SearchPanel mapObjects={mapObjects}/>
                {mapObjects.map(obj => {
                    const color = obj.category ? (CATEGORY_CONFIG[obj.category]?.color ?? DEFAULT_COLOR) : DEFAULT_COLOR;
                    return (
                        <MapMarker key={obj.id} mapObject={obj} color={color}/>
                    );
                })}
                <FilterPanel onChange={setFilters}/>
            </MapContainer>

            <Legend/>
        </div>
    );
}

export default Map;
