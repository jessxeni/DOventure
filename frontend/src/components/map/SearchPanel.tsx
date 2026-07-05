import {useMap} from "react-leaflet";
import {useState} from "react";
import L from "leaflet";
import {MapObject} from "../../types-and-constants/MapObject.ts";
import {BUILDING_TYPE_LABELS} from "../../types-and-constants/BuildingTypeLabels.ts";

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

export default SearchPanel;