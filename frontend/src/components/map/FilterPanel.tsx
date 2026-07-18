import {useEffect, useRef, useState} from 'react';
import {useMap} from 'react-leaflet';
import L from 'leaflet';
import {authFetch} from "../../utils/auth.ts";

interface FilterState {
    category: string;
    isOpen: boolean;
    minRating: number;
    visited: 'any' | 'visited' | 'not_visited';
}

interface FilterPanelProps {
    onChange: (filters: FilterState) => void;
}

function FilterPanel({onChange}: FilterPanelProps) {
    const map = useMap();
    const containerRef = useRef<HTMLDivElement | null>(null);

    const [categories, setCategories] = useState<string[]>([]);

    const [filters, setFilters] = useState<FilterState>({
        category: '',
        isOpen: false,
        minRating: 0,
        visited: 'any',
    });

    useEffect(() => {
        authFetch('/map/filter-options')
            .then(res => res.json())
            .then(data => setCategories(data.categories))
            .catch(console.error);
    }, []);

    useEffect(() => {
        if (!containerRef.current) return;
        const container = containerRef.current;

        L.DomEvent.disableClickPropagation(container);
        L.DomEvent.disableScrollPropagation(container);

        const FilterControl = L.Control.extend({
            onAdd: function() {
                return container;
            }
        });

        const control = new FilterControl({position: 'topright'});
        control.addTo(map);

        return () => {
            control.remove();
        };
    }, [map]);

    const update = (newFilters: Partial<FilterState>) => {
        const updated = {...filters, ...newFilters};
        setFilters(updated);
        onChange(updated);
    };

    return (
        <div
            ref={containerRef}
            style={{
                background: 'white',
                padding: 12,
                borderRadius: 8,
                boxShadow: '0 2px 10px rgba(0,0,0,0.2)',
                width: 220,
                fontSize: 13,
                marginTop: 100,
                marginRight: 15,
            }}
        >
            <div style={{fontWeight: 600, marginBottom: 8}}>Filter</div>

            {/* Category */}
            <select
                value={filters.category}
                onChange={e => update({category: e.target.value})}
                style={{width: '100%', marginBottom: 8}}
            >
                <option value="">Alle Kategorien</option>
                {categories.map(c => (
                    <option key={c} value={c}>
                        {c}
                    </option>
                ))}
            </select>

            {/* Open */}
            <label style={{display: 'block', marginBottom: 6}}>
                <input
                    type="checkbox"
                    checked={filters.isOpen}
                    onChange={e => update({isOpen: e.target.checked})}
                />{' '}
                Ist geöffnet
            </label>

            {/* Rating */}
            <label style={{display: 'block', marginBottom: 6}}>
                Min. Bewertung: {filters.minRating}
            </label>

            <input
                type="range"
                min={0}
                max={5}
                step={0.5}
                value={filters.minRating}
                onChange={e => update({minRating: Number(e.target.value)})}
            />

            {/* Visited (3-state) */}
            <label style={{display: 'block', marginTop: 8, marginBottom: 6}}>
                Besuchsstatus
            </label>

            <select
                value={filters.visited}
                onChange={e => update({visited: e.target.value as any})}
                style={{width: '100%'}}
            >
                <option value="any">Keine Auswahl</option>
                <option value="visited">Bereits besucht</option>
                <option value="not_visited">Noch nicht besucht</option>
            </select>
        </div>
    );
}

export default FilterPanel;