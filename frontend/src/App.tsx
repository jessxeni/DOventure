import {
    BrowserRouter,
    Link,
    Navigate,
    Route,
    Routes,
    useLocation,
    useNavigate,
} from 'react-router-dom';
import './index.css';
import LoginPage from './pages/LoginPage';
import Map from './pages/Map';
import {Profile} from './pages/Profile';
import {isAuthenticated, logout} from './utils/auth';
import {JSX} from 'react';

const SCORE = 0;

const PAGE_TITLES: Record<string, string> = {
    '/': 'Karte',
    '/profile': 'Profil',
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
                <Link to='profile'>Profil</Link>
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

function App() {
    return (
        <BrowserRouter>
            <Header/>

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

                <Route path='*' element={<Navigate to='/' replace/>}/>
            </Routes>
        </BrowserRouter>
    );
}

export default App;