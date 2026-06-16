import { useEffect, useState } from 'react';
import './Scoreboard.css';

interface User {
  id: number;
  username: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  totalScore: number;
}

export function Scoreboard() {
  const [topUsers, setTopUsers] = useState<User[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetchTopScores();
  }, []);

  const fetchTopScores = async () => {
    try {
      setLoading(true);
      const response = await fetch('/api/users/scoreboard/top10');
      if (!response.ok) {
        throw new Error(`HTTP error! status: ${response.status}`);
      }
      const data = await response.json();
      setTopUsers(data);
      setError(null);
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Fehler beim Laden der Bestenliste');
      console.error('Fehler beim Laden der Bestenliste:', err);
    } finally {
      setLoading(false);
    }
  };

  if (loading) {
    return <div className="scoreboard-container"><p>Bestenliste wird geladen...</p></div>;
  }

  if (error) {
    return (
      <div className="scoreboard-container">
        <p className="error">Fehler: {error}</p>
        <button onClick={fetchTopScores}>Erneut versuchen</button>
      </div>
    );
  }

  return (
    <div className="scoreboard-container">
      <h2>🏆 Top 10 Spieler</h2>
      {topUsers.length === 0 ? (
        <p>Noch keine Spieler vorhanden.</p>
      ) : (
        <table className="scoreboard-table">
          <thead>
            <tr>
              <th className="rank">Rang</th>
              <th className="username">Spieler</th>
              <th className="score">Punkte</th>
            </tr>
          </thead>
          <tbody>
            {topUsers.map((user, index) => (
              <tr key={user.id} className={index === 0 ? 'first-place' : index === 1 ? 'second-place' : index === 2 ? 'third-place' : ''}>
                <td className="rank">
                  {index === 0 && '🥇'}
                  {index === 1 && '🥈'}
                  {index === 2 && '🥉'}
                  {index > 2 && `#${index + 1}`}
                </td>
                <td className="username">{user.username}</td>
                <td className="score">{user.totalScore}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
      <button onClick={fetchTopScores} className="refresh-button">🔄 Aktualisieren</button>
    </div>
  );
}

