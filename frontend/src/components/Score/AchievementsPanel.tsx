import {CategorySection} from './CategorySection';
import type {Achievement} from './types';

type AchievementsPanelProps = {
    achievements: Achievement[];
    loading: boolean;
};

export function AchievementsPanel({achievements, loading}: AchievementsPanelProps) {
    const categories = [...new Set(achievements.map(a => a.category))];

    return (
        <div className="achievements-panel">
            <div className="score-panel-title">Achievements</div>
            <div className="score-panel-body">
                {loading ? (
                    <div className="score-panel-empty">Lädt…</div>
                ) : achievements.length === 0 ? (
                    <div className="score-panel-empty">Keine Achievements verfügbar</div>
                ) : (
                    categories.map(cat => (
                        <CategorySection
                            key={cat}
                            category={cat}
                            achievements={achievements.filter(a => a.category === cat)}
                        />
                    ))
                )}
            </div>
        </div>
    );
}
