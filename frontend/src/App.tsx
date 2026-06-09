import {BrowserRouter,
    Link,
    Navigate,
    Route,
    Routes,
    useLocation,
    useNavigate,
} from 'react-router-dom';
import './index.css';
import {Footer} from './components/Footer';
import {Datenschutz} from './pages/Datenschutz';
import {Impressum} from './pages/Impressum';
import LoginPage from './pages/LoginPage';
import Map from './pages/Map';
import {Profile} from './pages/Profile';
import {isAuthenticated, logout} from './utils/auth';
import type {JSX} from 'react';
import {Scoreboard} from "./Scoreboard";

const SCORE = 0;

const PAGE_TITLES: Record<string, string> = {
    '/': 'Karte',
    '/datenschutz': 'Datenschutz',
    '/impressum': 'Impressum',
    '/profile': 'Profil',
  '/scoreboard': 'Bestenliste',
};

function Header() {
    const navigate = useNavigate();
    const {pathname} = useLocation();

    if (pathname === '/login') {
        return null;
    }

    const pageName = PAGE_TITLES[pathname] ?? 'DOventure';

    const handleLogout = () => {
        logout();
        navigate('/login', {replace: true});
    };

    return (
        <header>
            <strong>{pageName}</strong>

            <nav>
                <Link to='/'>Karte</Link>
                <Link to='/profile'>Profil</Link>
                <Link to='/scoreboard' >Scoreboard</Link>
            </nav>

            <span>Score: {SCORE}</span>

            <button type='button' onClick={handleLogout}>
                Logout
            </button>
        </header>
    );
}

type GuardProps = {
    children: JSX.Element;
};

function RequireAuth({children}: GuardProps) {
    const location = useLocation();

    if (!isAuthenticated()) {
        return <Navigate to='/login' replace state={{from: location}}/>;
    }

    return children;
}

function RedirectIfAuthenticated({children}: GuardProps) {
    if (isAuthenticated()) {
        return <Navigate to='/' replace/>;
    }

    return children;
}

function AppFooter() {
    const navigate = useNavigate();

    return <Footer onNavigate={navigate}/>;
}

function App() {
    return (
        <BrowserRouter>
            <div style={{display: 'flex', flexDirection: 'column', height: '100vh'}}>
                <Header/>

                <div style={{flex: 1, display: 'flex', minHeight: 0}}>
                    <Routes>
                        <Route path='/login' element={
                            <RedirectIfAuthenticated>
                                <LoginPage/>
                            </RedirectIfAuthenticated>
                        }/>

                        <Route path='/' element={
                            <RequireAuth>
                                <Map/>
                            </RequireAuth>
                        }/>

                        <Route path='/profile' element={
                            <RequireAuth>
                                <Profile/>
                            </RequireAuth>
                        }/>

                        <Route path='/impressum' element={<Impressum/>}/>
                        <Route path='/datenschutz' element={<Datenschutz/>}/>
                        <Route path='/scoreboard' element={<Scoreboard/>}/>
                        <Route path='*' element={<Navigate to='/' replace/>}/>
                    </Routes>
                </div>

                <AppFooter/>
            </div>
        </BrowserRouter>
    );
}

export default App;
