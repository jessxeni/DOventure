import {useEffect, useState} from 'react';
import {authFetch, getUsername} from '../utils/auth';
import {AchievementsPanel} from '../components/Score/AchievementsPanel';
import {LeaderboardPanel} from '../components/Score/LeaderboardPanel';
import type {Achievement, LeaderboardEntry, MyScore, Tab} from '../components/Score/types';
import '../components/Score/Score.css';

export default function Score() {
    const [tab, setTab] = useState<Tab>('achievements');
    const [myScore, setMyScore] = useState<MyScore | null>(null);
    const [achievements, setAchievements] = useState<Achievement[]>([]);
    const [leaderboard, setLeaderboard] = useState<LeaderboardEntry[]>([]);
    const [topLeaderboard, setTopLeaderboard] = useState<LeaderboardEntry[]>([]);
    const [loading, setLoading] = useState(true);
    const currentUsername = getUsername() ?? '';

    useEffect(() => {
        async function load() {
            setLoading(true);
            try {
                const [scoreRes, achRes, lbRes, top10Res] = await Promise.all([
                    authFetch('/api/score/me'),
                    authFetch('/api/score/achievements'),
                    fetch('/api/score/leaderboard'),
                    fetch('/api/score/leaderboard/top10'),
                ]);
                if (scoreRes.ok) setMyScore(await scoreRes.json());
                if (achRes.ok) setAchievements(await achRes.json());
                if (lbRes.ok) setLeaderboard(await lbRes.json());
                if (top10Res.ok) setTopLeaderboard(await top10Res.json());
            } finally {
                setLoading(false);
            }
        }
        load();
    }, []);

    return (
        <div className="score-page">
            <div className="score-banner">
                <div>
                    <div className="score-banner-label">Dein Score</div>
                    <div className="score-banner-value">{myScore?.score ?? '—'}</div>
                </div>
                {myScore && (
                    <div className="score-banner-rank">
                        <div className="score-banner-label">Platz</div>
                        <div className="score-banner-rank-value">#{myScore.rank}</div>
                        <div className="score-banner-rank-total">von {myScore.totalUsers} Spielern</div>
                    </div>
                )}
            </div>

            <div className="score-body">
                <div className="score-tab-bar">
                    {(['achievements', 'leaderboard'] as Tab[]).map(t => (
                        <button
                            key={t}
                            type="button"
                            onClick={() => setTab(t)}
                            className={`score-tab-button ${tab === t ? 'active' : ''}`}
                        >
                            {t === 'achievements' ? 'Achievements' : 'Leaderboard'}
                        </button>
                    ))}
                </div>

                <div className="score-panels">
                    <div className={`score-panel ${tab === 'achievements' ? 'active' : ''}`}>
                        <AchievementsPanel achievements={achievements} loading={loading}/>
                    </div>
                    <div className={`score-panel ${tab === 'leaderboard' ? 'active' : ''}`}>
                        <LeaderboardPanel weeklyLeaderboard={leaderboard} topLeaderboard={topLeaderboard} loading={loading} currentUsername={currentUsername}/>
                    </div>
                </div>
            </div>
        </div>
    );
}
