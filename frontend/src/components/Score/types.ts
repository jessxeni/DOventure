export type Achievement = {
    id: string;
    name: string;
    description: string;
    category: string;
    requiredCount: number;
    progress: number;
    achieved: boolean;
};

export type LeaderboardEntry = {
    rank: number;
    username: string;
    score: number;
};

export type MyScore = {
    score: number;
    rank: number;
    totalUsers: number;
};

export type Tab = 'achievements' | 'leaderboard';
export type LeaderboardView = 'weekly' | 'top10';
