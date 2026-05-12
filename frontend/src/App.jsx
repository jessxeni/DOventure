import {useState} from 'react';
import Map from './Map';
import './index.css';
import {Profile} from "./Profile";

const SCORE = 0;

const routes = {
  '/': 'Karte',
  '/profile': 'Profil',
};

function getPath() {
  return window.location.pathname === '/profile' ? '/profile' : '/';
}

function Header({ pageName, onClickProfile }) {
  return (
    <header>
      <strong>{pageName}</strong>
      <span>Score: {SCORE}</span>
      <button type="button" onClick={onClickProfile}>Profil</button>
    </header>
  );
}

function App() {
  const [path, setPath] = useState(getPath);
  const pageName = routes[path];

  const goToProfile = () => {
    window.history.pushState({}, '', '/profile');
    setPath('/profile');
  };

  return (
    <>
      <Header pageName={pageName} onClickProfile={goToProfile} />
      {path !== '/profile' && <Map />}
      {path === '/profile' && <Profile />}
    </>
  );
}

export default App;
