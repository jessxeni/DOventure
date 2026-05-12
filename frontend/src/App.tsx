import { BrowserRouter, Routes, Route, Link, useLocation, useNavigate } from "react-router-dom";
import Map from './Map';
import './index.css';
import {Profile} from "./Profile";

const SCORE = 0;

function Header () {
    const navigate = useNavigate();
    const location = useLocation();
    const pageName = location.pathname === '/' ? 'Karte' : 'Profil';
    return (
        <header>
            <strong>{pageName}</strong>
            <nav>
                <Link to='/'>Karte</Link>
                <Link to='profile'>Profil</Link>
            </nav>
            <span>Score: {SCORE}</span>
            <button type="button" onClick={() => navigate('/profile')}>Profil</button>
        </header>
    );
}

function App() {
    return (
        <BrowserRouter>
            <Header/>

            <Routes>
                <Route path="/" element={<Map />} />
                <Route path="/profile" element={<Profile />} />
            </Routes>
        </BrowserRouter>
    );
}

export default App;