import {BrowserRouter,
    Link,
    Navigate,
    Route,
    Routes,
    useLocation,
    useNavigate,
} from 'react-router-dom';
import {useEffect, useState} from 'react';
import './index.css';
import {Footer} from './components/Footer';
import {Datenschutz} from './pages/Datenschutz';
import {Impressum} from './pages/Impressum';
import LoginPage from './pages/LoginPage';
import Map from './pages/Map';
import {Profile} from './pages/Profile';
import Score from './pages/Score';
import {authFetch, isAuthenticated, logout} from './utils/auth';
import type {JSX} from 'react';

const PAGE_TITLES: Record<string, string> = {
    '/': 'Karte',
    '/datenschutz': 'Datenschutz',
    '/impressum': 'Impressum',
    '/score': 'Score',
    '/profile': 'Profil',
};

function Header() {
    const navigate = useNavigate();
    const {pathname} = useLocation();
    const [score, setScore] = useState<number | null>(null);

    useEffect(() => {
        if (pathname === '/login' || !isAuthenticated()) {
            return;
        }
        authFetch('/api/score/me')
            .then(res => (res.ok ? res.json() : null))
            .then(data => setScore(data?.score ?? null))
            .catch(() => setScore(null));
    }, [pathname]);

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
                <Link to='/score'>Score</Link>
                <Link to='/profile'>Profil</Link>
            </nav>

            <span>Score: {score ?? '—'}</span>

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

                        <Route path='/score' element={
                            <RequireAuth>
                                <Score/>
                            </RequireAuth>
                        }/>

                        <Route path='/impressum' element={<Impressum/>}/>
                        <Route path='/datenschutz' element={<Datenschutz/>}/>
                        <Route path='*' element={<Navigate to='/' replace/>}/>
                    </Routes>
                </div>

                <AppFooter/>
            </div>
        </BrowserRouter>
    );
}

export default App;
