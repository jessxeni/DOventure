import {useEffect, useState} from 'react';
import {authFetch, getUsername} from '../utils/auth';

type Achievement = {
    id: string;
    name: string;
    description: string;
    category: string;
    requiredCount: number;
    progress: number;
    achieved: boolean;
};

type LeaderboardEntry = {
    rank: number;
    username: string;
    score: number;
};

type MyScore = {
    score: number;
    rank: number;
    totalUsers: number;
};

type Tab = 'achievements' | 'leaderboard';
type LeaderboardView = 'weekly' | 'top10';

function ProgressBar({value, max}: {value: number; max: number}) {
    const pct = Math.min(100, Math.round((value / max) * 100));
    return (
        <div style={{background: '#d1d5db', borderRadius: 4, height: 6, marginTop: 4}}>
            <div style={{width: `${pct}%`, background: '#111827', borderRadius: 4, height: 6, transition: 'width 0.3s'}}/>
        </div>
    );
}

function AchievementBadge({a}: {a: Achievement}) {
    return (
        <div style={{
            display: 'flex',
            alignItems: 'center',
            gap: 12,
            padding: '12px 14px',
            borderRadius: 8,
            background: a.achieved ? '#f3f4f6' : '#fff',
            border: `1px solid ${a.achieved ? '#111827' : '#d1d5db'}`,
            opacity: a.achieved ? 1 : 0.6,
        }}>
            <div style={{
                fontSize: 20,
                minWidth: 32,
                textAlign: 'center',
                fontWeight: 700,
                color: '#111827',
            }}>
                {a.achieved ? '★' : '○'}
            </div>
            <div style={{flex: 1, minWidth: 0}}>
                <div style={{fontWeight: 700, fontSize: 14, color: '#111827'}}>{a.name}</div>
                <div style={{fontSize: 12, color: '#6b7280', marginTop: 1}}>{a.description}</div>
                {!a.achieved && (
                    <>
                        <ProgressBar value={a.progress} max={a.requiredCount}/>
                        <div style={{fontSize: 11, color: '#9ca3af', marginTop: 2}}>
                            {a.progress} / {a.requiredCount}
                        </div>
                    </>
                )}
            </div>
        </div>
    );
}

function CategorySection({category, achievements}: {category: string; achievements: Achievement[]}) {
    const [open, setOpen] = useState(true);
    const achieved = achievements.filter(a => a.achieved).length;

    return (
        <div style={{marginBottom: 20}}>
            <button
                type="button"
                onClick={() => setOpen(o => !o)}
                style={{
                    width: '100%',
                    display: 'flex',
                    justifyContent: 'space-between',
                    alignItems: 'center',
                    background: 'none',
                    border: 'none',
                    borderBottom: '2px solid #111827',
                    cursor: 'pointer',
                    padding: '6px 0',
                    fontWeight: 800,
                    fontSize: 13,
                    letterSpacing: '0.08em',
                    textTransform: 'uppercase',
                    color: '#111827',
                }}
            >
                <span>{category}</span>
                <span style={{fontSize: 12, fontWeight: 400, letterSpacing: 0}}>
                    {achieved}/{achievements.length} {open ? '▲' : '▼'}
                </span>
            </button>

            {open && (
                <div style={{display: 'flex', flexDirection: 'column', gap: 8, marginTop: 10}}>
                    {achievements.map(a => <AchievementBadge key={a.id} a={a}/>)}
                </div>
            )}
        </div>
    );
}

function AchievementsPanel({achievements, loading}: {achievements: Achievement[]; loading: boolean}) {
    const categories = [...new Set(achievements.map(a => a.category))];
    return (
        <div style={{flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, height: '100%'}}>
            <div style={{
                padding: '14px 20px',
                borderBottom: '2px solid #111827',
                fontWeight: 800,
                fontSize: 16,
                letterSpacing: '0.05em',
                textTransform: 'uppercase',
            }}>
                Achievements
            </div>
            <div style={{flex: 1, overflowY: 'auto', padding: '16px 20px'}}>
                {loading ? (
                    <div style={{color: '#9ca3af', textAlign: 'center', marginTop: 32}}>Lädt…</div>
                ) : achievements.length === 0 ? (
                    <div style={{color: '#9ca3af', textAlign: 'center', marginTop: 32}}>Keine Achievements verfügbar</div>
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

function LeaderboardPanel({weeklyLeaderboard, topLeaderboard, loading, currentUsername}: {
    weeklyLeaderboard: LeaderboardEntry[];
    topLeaderboard: LeaderboardEntry[];
    loading: boolean;
    currentUsername: string;
}) {
    const [view, setView] = useState<LeaderboardView>('weekly');
    const leaderboard = view === 'weekly' ? weeklyLeaderboard : topLeaderboard;
    const myEntry = leaderboard.find(e => e.username === currentUsername);
    const medals = ['1.', '2.', '3.'];

    return (
        <div style={{flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0, height: '100%', borderLeft: '2px solid #111827'}}>
            <div style={{
                padding: '14px 20px',
                borderBottom: '2px solid #111827',
                fontWeight: 800,
                fontSize: 16,
                letterSpacing: '0.05em',
                textTransform: 'uppercase',
            }}>
                Leaderboard
            </div>
            <div style={{display: 'flex', borderBottom: '1px solid #d1d5db', flexShrink: 0}}>
                {(['weekly', 'top10'] as LeaderboardView[]).map(v => (
                    <button
                        key={v}
                        type="button"
                        onClick={() => setView(v)}
                        style={{
                            flex: 1,
                            padding: '8px 0',
                            border: 'none',
                            borderBottom: `2px solid ${view === v ? '#111827' : 'transparent'}`,
                            background: 'none',
                            cursor: 'pointer',
                            fontWeight: view === v ? 700 : 400,
                            color: '#111827',
                            fontSize: 12,
                            letterSpacing: '0.05em',
                            textTransform: 'uppercase' as const,
                            marginBottom: -1,
                        }}
                    >
                        {v === 'weekly' ? 'Diese Woche' : 'Top 10 Gesamt'}
                    </button>
                ))}
            </div>
            <div style={{flex: 1, overflowY: 'auto', padding: '16px 20px', display: 'flex', flexDirection: 'column', gap: 0}}>
                {loading ? (
                    <div style={{color: '#9ca3af', textAlign: 'center', marginTop: 32}}>Lädt…</div>
                ) : leaderboard.length === 0 ? (
                    <div style={{color: '#9ca3af', textAlign: 'center', marginTop: 32}}>
                        {view === 'weekly' ? 'Noch keine Einträge diese Woche' : 'Noch keine Einträge'}
                    </div>
                ) : (
                    <>
                        <div style={{display: 'flex', flexDirection: 'column', gap: 8, flex: 1}}>
                            {leaderboard.slice(0, 10).map(entry => (
                                <div
                                    key={entry.rank}
                                    style={{
                                        display: 'flex',
                                        alignItems: 'center',
                                        gap: 14,
                                        padding: '12px 14px',
                                        borderRadius: 8,
                                        background: entry.username === currentUsername ? '#f3f4f6' : '#fff',
                                        border: `1px solid ${entry.username === currentUsername ? '#111827' : '#d1d5db'}`,
                                        fontWeight: entry.username === currentUsername ? 700 : 400,
                                    }}
                                >
                                    <div style={{
                                        minWidth: 28,
                                        fontWeight: 800,
                                        fontSize: entry.rank <= 3 ? 15 : 13,
                                        color: '#111827',
                                    }}>
                                        {entry.rank <= 3 ? medals[entry.rank - 1] : `${entry.rank}.`}
                                    </div>
                                    <div style={{flex: 1, color: '#111827'}}>{entry.username}</div>
                                    <div style={{fontWeight: 700, color: '#111827'}}>{entry.score} Pkt.</div>
                                </div>
                            ))}
                        </div>

                        {myEntry && (
                            <div style={{
                                marginTop: 16,
                                padding: '12px 14px',
                                borderRadius: 8,
                                background: '#111827',
                                color: '#fff',
                                textAlign: 'center',
                                fontWeight: 700,
                                fontSize: 14,
                            }}>
                                Dein Platz: #{myEntry.rank} · {myEntry.score} Punkte
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
}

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
        <div style={{display: 'flex', flexDirection: 'column', height: '100%', width: '100%', overflow: 'hidden', color: '#111827'}}>
            {/* Score banner */}
            <div style={{
                background: '#111827',
                color: '#fff',
                padding: '20px 24px',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: 24,
                flexShrink: 0,
            }}>
                <div>
                    <div style={{fontSize: 11, letterSpacing: '0.1em', textTransform: 'uppercase', opacity: 0.6, marginBottom: 2}}>
                        Dein Score
                    </div>
                    <div style={{fontSize: 52, fontWeight: 800, lineHeight: 1}}>
                        {myScore?.score ?? '—'}
                    </div>
                </div>
                {myScore && (
                    <div style={{textAlign: 'right'}}>
                        <div style={{fontSize: 11, letterSpacing: '0.1em', textTransform: 'uppercase', opacity: 0.6, marginBottom: 2}}>
                            Platz
                        </div>
                        <div style={{fontSize: 36, fontWeight: 800, lineHeight: 1}}>
                            #{myScore.rank}
                        </div>
                        <div style={{fontSize: 12, opacity: 0.5, marginTop: 4}}>
                            von {myScore.totalUsers} Spielern
                        </div>
                    </div>
                )}
            </div>

            {/* Mobile: tabs; Desktop: side-by-side */}
            <style>{`
                .score-tab-bar { display: none; }
                .score-achievements { display: flex; flex: 1; flex-direction: column; min-width: 0; overflow: hidden; }
                .score-leaderboard { display: flex; flex: 1; flex-direction: column; min-width: 0; overflow: hidden; }
                @media (max-width: 767px) {
                    .score-tab-bar { display: flex; border-bottom: 2px solid #111827; flex-shrink: 0; }
                    .score-achievements { display: ${tab === 'achievements' ? 'flex' : 'none'}; }
                    .score-leaderboard { display: ${tab === 'leaderboard' ? 'flex' : 'none'}; }
                }
            `}</style>

            <div style={{flex: 1, display: 'flex', flexDirection: 'column', minHeight: 0, overflow: 'hidden'}}>
                {/* Mobile tab bar */}
                <div className="score-tab-bar">
                    {(['achievements', 'leaderboard'] as Tab[]).map(t => (
                        <button
                            key={t}
                            type="button"
                            onClick={() => setTab(t)}
                            style={{
                                flex: 1,
                                padding: '10px 0',
                                border: 'none',
                                borderBottom: `3px solid ${tab === t ? '#111827' : 'transparent'}`,
                                background: 'none',
                                cursor: 'pointer',
                                fontWeight: tab === t ? 700 : 400,
                                color: '#111827',
                                fontSize: 13,
                                letterSpacing: '0.05em',
                                textTransform: 'uppercase' as const,
                                marginBottom: -2,
                            }}
                        >
                            {t === 'achievements' ? 'Achievements' : 'Leaderboard'}
                        </button>
                    ))}
                </div>

                <div style={{flex: 1, display: 'flex', flexDirection: 'row', minHeight: 0, overflow: 'hidden'}}>
                    <div className="score-achievements">
                        <AchievementsPanel achievements={achievements} loading={loading}/>
                    </div>
                    <div className="score-leaderboard">
                        <LeaderboardPanel weeklyLeaderboard={leaderboard} topLeaderboard={topLeaderboard} loading={loading} currentUsername={currentUsername}/>
                    </div>
                </div>
            </div>
        </div>
    );
}
