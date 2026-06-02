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
  onClickProfile: () => void;
}

function Header({ pageName, onClickProfile }: HeaderProps) {
  return (
    <header>
      <strong>{pageName}</strong>
      <span>Score: {SCORE}</span>
      <button type="button" onClick={onClickProfile}>Profil</button>
    </header>
  );
}

function App() {
  const [path, setPath] = useState<string>(getPath);
  const pageName = routes[path] ?? 'DOventure';

  const navigate = (to: string) => setPath(to);

  const goToProfile = () => {
    window.history.pushState({}, '', '/profile');
    setPath('/profile');
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh' }}>
      <Header pageName={pageName} onClickProfile={goToProfile} />
      <div style={{ flex: 1 }}>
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
