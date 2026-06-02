import {useState} from 'react';
import Map from './Map';
import './index.css';
import {Profile} from "./Profile";
import {Scoreboard} from "./Scoreboard";

const SCORE = 0;

const routes: Record<string, string> = {
  '/': 'Karte',
  '/profile': 'Profil',
  '/scoreboard': 'Bestenliste',
};

function getPath(): string {
  const pathname = window.location.pathname;
  if (pathname === '/profile') return '/profile';
  if (pathname === '/scoreboard') return '/scoreboard';
  return '/';
}

interface HeaderProps {
  pageName: string;
  onClickProfile: () => void;
  onClickScoreboard: () => void;
}

function Header({ pageName, onClickProfile, onClickScoreboard }: HeaderProps) {
  return (
    <header>
      <strong>{pageName}</strong>
      <span>Score: {SCORE}</span>
      <button type="button" onClick={onClickScoreboard}>🏆 Bestenliste</button>
      <button type="button" onClick={onClickProfile}>Profil</button>
    </header>
  );
}

function App() {
  const [path, setPath] = useState<string>(getPath);
  const pageName = routes[path];

  const goToProfile = () => {
    window.history.pushState({}, '', '/profile');
    setPath('/profile');
  };

  const goToScoreboard = () => {
    window.history.pushState({}, '', '/scoreboard');
    setPath('/scoreboard');
  };

  return (
    <>
      <Header pageName={pageName} onClickProfile={goToProfile} onClickScoreboard={goToScoreboard} />
      {path === '/' && <Map />}
      {path === '/profile' && <Profile />}
      {path === '/scoreboard' && <Scoreboard />}
    </>
  );
}

export default App;
