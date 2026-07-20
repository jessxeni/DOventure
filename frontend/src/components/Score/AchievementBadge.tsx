import {ProgressBar} from './ProgressBar';
import type {Achievement} from './types';

export function AchievementBadge({a}: {a: Achievement}) {
    return (
        <div className={`achievement-badge ${a.achieved ? 'achievement-badge--achieved' : ''}`}>
            <div className="achievement-badge-icon">{a.achieved ? '★' : '○'}</div>
            <div className="achievement-badge-body">
                <div className="achievement-badge-name">{a.name}</div>
                <div className="achievement-badge-description">{a.description}</div>
                {!a.achieved && (
                    <>
                        <ProgressBar value={a.progress} max={a.requiredCount}/>
                        <div className="achievement-badge-progress-label">
                            {a.progress} / {a.requiredCount}
                        </div>
                    </>
                )}
            </div>
        </div>
    );
}
