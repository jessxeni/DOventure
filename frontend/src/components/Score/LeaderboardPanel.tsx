import {useState} from 'react';
import type {LeaderboardEntry, LeaderboardView} from './types';

const MEDALS = ['1.', '2.', '3.'];

type LeaderboardPanelProps = {
    weeklyLeaderboard: LeaderboardEntry[];
    topLeaderboard: LeaderboardEntry[];
    loading: boolean;
    currentUsername: string;
};

export function LeaderboardPanel({weeklyLeaderboard, topLeaderboard, loading, currentUsername}: LeaderboardPanelProps) {
    const [view, setView] = useState<LeaderboardView>('weekly');
    const leaderboard = view === 'weekly' ? weeklyLeaderboard : topLeaderboard;
    const myEntry = leaderboard.find(e => e.username === currentUsername);

    return (
        <div className="leaderboard-panel">
            <div className="score-panel-title">Leaderboard</div>
            <div className="leaderboard-view-toggle">
                {(['weekly', 'top10'] as LeaderboardView[]).map(v => (
                    <button
                        key={v}
                        type="button"
                        onClick={() => setView(v)}
                        className={view === v ? 'active' : ''}
                    >
                        {v === 'weekly' ? 'Diese Woche' : 'Top 10 Gesamt'}
                    </button>
                ))}
            </div>
            <div className="leaderboard-body">
                {loading ? (
                    <div className="score-panel-empty">Lädt…</div>
                ) : leaderboard.length === 0 ? (
                    <div className="score-panel-empty">
                        {view === 'weekly' ? 'Noch keine Einträge diese Woche' : 'Noch keine Einträge'}
                    </div>
                ) : (
                    <>
                        <div className="leaderboard-list">
                            {leaderboard.slice(0, 10).map(entry => (
                                <div
                                    key={entry.rank}
                                    className={`leaderboard-row ${entry.username === currentUsername ? 'leaderboard-row--me' : ''}`}
                                >
                                    <div className={`leaderboard-rank ${entry.rank <= 3 ? 'leaderboard-rank--top3' : ''}`}>
                                        {entry.rank <= 3 ? MEDALS[entry.rank - 1] : `${entry.rank}.`}
                                    </div>
                                    <div className="leaderboard-username">{entry.username}</div>
                                    <div className="leaderboard-score">{entry.score} Pkt.</div>
                                </div>
                            ))}
                        </div>

                        {myEntry && (
                            <div className="leaderboard-my-place">
                                Dein Platz: #{myEntry.rank} · {myEntry.score} Punkte
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
}
