import { useState } from 'react';
import Map from './Map';
import './index.css';
import { Profile } from './Profile';
import { Impressum } from './Impressum';
import { Datenschutz } from './Datenschutz';
import { Footer } from './Footer';

const SCORE = 0;

const routes: Record<string, string> = {
  '/': 'Karte',
  '/profile': 'Profil',
  '/impressum': 'Impressum',
  '/datenschutz': 'Datenschutz',
};

function getPath(): string {
  const p = window.location.pathname;
  return routes[p] ? p : '/';
}

interface HeaderProps {
  pageName: string;
  onClickHome: () => void;
  onClickProfile: () => void;
}

function Header({ pageName, onClickHome, onClickProfile }: HeaderProps) {
  return (
    <header>
      <button type="button" onClick={onClickHome} style={{ background: 'none', border: 'none', cursor: 'pointer', padding: 0, font: 'inherit' }}>
        <strong style={{color: "blue", textDecoration: "underline"}}>DOventure</strong>
      </button>
      <span>{pageName}</span>
      <span>Score: {SCORE}</span>
      <button type="button" onClick={onClickProfile}>Profil</button>
    </header>
  );
}

function App() {
  const [path, setPath] = useState<string>(getPath);
  const pageName = routes[path] ?? 'DOventure';

  const navigate = (to: string) => {
    window.history.pushState({}, '', to);
    setPath(to);
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Header pageName={pageName} onClickHome={() => navigate('/')} onClickProfile={() => navigate('/profile')} />
      <div style={{ flex: 1, display: 'flex', minHeight: 0 }}>
        {path === '/'           && <Map />}
        {path === '/profile'    && <Profile />}
        {path === '/impressum'  && <Impressum />}
        {path === '/datenschutz' && <Datenschutz />}
      </div>
      <Footer onNavigate={navigate} />
    </div>
  );
}

export default App;
