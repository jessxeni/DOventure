import {useState} from 'react';
import {AchievementBadge} from './AchievementBadge';
import type {Achievement} from './types';

type CategorySectionProps = {
    category: string;
    achievements: Achievement[];
};

export function CategorySection({category, achievements}: CategorySectionProps) {
    const [open, setOpen] = useState(true);
    const achieved = achievements.filter(a => a.achieved).length;

    return (
        <div className="category-section">
            <button type="button" onClick={() => setOpen(o => !o)} className="category-section-header">
                <span>{category}</span>
                <span className="category-section-count">
                    {achieved}/{achievements.length} {open ? '▲' : '▼'}
                </span>
            </button>

            {open && (
                <div className="category-section-list">
                    {achievements.map(a => <AchievementBadge key={a.id} a={a}/>)}
                </div>
            )}
        </div>
    );
}
