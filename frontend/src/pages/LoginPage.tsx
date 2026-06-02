import {FormEvent, useState} from 'react';
import {Navigate, useLocation, useNavigate} from 'react-router-dom';
import {isAuthenticated, login} from '../utils/auth';
import './LoginPage.css';

type LocationState = {
    from?: {
        pathname?: string;
    };
};

export default function LoginPage() {
    const navigate = useNavigate();
    const location = useLocation();
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [errorMessage, setErrorMessage] = useState('');
    const [isSubmitting, setIsSubmitting] = useState(false);

    const locationState = location.state as LocationState | null;
    const fromPath = locationState?.from?.pathname;
    const redirectPath = fromPath || '/';

    if (isAuthenticated()) {
        return <Navigate to={redirectPath} replace/>;
    }

    const handleSubmit = async (event: FormEvent<HTMLFormElement>) => {
        event.preventDefault();
        setErrorMessage('');
        setIsSubmitting(true);

        try {
            await login({username, password});
            navigate(redirectPath, {replace: true});
        } catch (error) {
            const message = error instanceof Error ? error.message : 'Login fehlgeschlagen.';
            setErrorMessage(message);
        } finally {
            setIsSubmitting(false);
        }
    };

    return (
        <main className='login-page'>
            <form className='login-card' onSubmit={handleSubmit}>
                <h1>DOventure</h1>

                <label className='login-field'>
                    Username
                    <input
                        type='text'
                        autoComplete='username'
                        value={username}
                        onChange={(event) => setUsername(event.target.value)}
                        required
                    />
                </label>

                <label className='login-field'>
                    Password
                    <input
                        type='password'
                        autoComplete='current-password'
                        value={password}
                        onChange={(event) => setPassword(event.target.value)}
                        required
                    />
                </label>

                {errorMessage && <p className='login-error'>{errorMessage}</p>}

                <button type='submit' disabled={isSubmitting}>
                    {isSubmitting ? 'Logging in...' : 'Login'}
                </button>
            </form>
        </main>
    );
}
