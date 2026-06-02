import {useState} from 'react';
import Map from './Map';
import './index.css';
import { Profile } from './Profile';
import { Impressum } from './Impressum';
import { Datenschutz } from './Datenschutz';
import { Footer } from './Footer';
import {Scoreboard} from "./Scoreboard";

const SCORE = 0;

const routes: Record<string, string> = {
  '/': 'Karte',
  '/profile': 'Profil',
  '/impressum': 'Impressum',
  '/datenschutz': 'Datenschutz',
  '/scoreboard': 'Bestenliste',
};

function getPath(): string {
  const p = window.location.pathname;
  return routes[p] ? p : '/';
}

interface HeaderProps {
  pageName: string;
  onClickHome: () => void;
  onClickProfile: () => void;
  onClickScoreboard: () => void;
}

function Header({ pageName, onClickHome, onClickProfile, onClickScoreboard }: HeaderProps) {
  return (
    <header>
      <button type="button" onClick={onClickHome} style={{ background: 'none', border: 'none', cursor: 'pointer', padding: 0, font: 'inherit' }}>
        <strong style={{color: "blue", textDecoration: "underline"}}>DOventure</strong>
      </button>
      <span>{pageName}</span>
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
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Header pageName={pageName} onClickHome={() => navigate('/')} onClickProfile={() => navigate('/profile')} />
      <div style={{ flex: 1, display: 'flex', minHeight: 0 }}>
        {path === '/'           && <Map />}
        {path === '/profile'    && <Profile />}
        {path === '/impressum'  && <Impressum />}
        {path === '/datenschutz' && <Datenschutz />}
          {path === '/scoreboard' && <Scoreboard />}
      </div>
      <Footer onNavigate={navigate} />
    </div>
  );
}

export default App;
