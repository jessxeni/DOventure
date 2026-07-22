import Cookies from 'js-cookie';
import {jwtDecode} from 'jwt-decode';

export interface LoginRequest {
    username: string;
    password: string;
}

type LoginResponse = {
    token?: string;
    userId?: number;
    username?: string;
    email?: string;
};

const LOGIN_ENDPOINT = '/api/users/login';
const AUTH_TOKEN_COOKIE = 'doventure_jwt';
const AUTH_USERNAME_COOKIE = 'doventure_username';

const cookieOptions: Cookies.CookieAttributes = {
    path: '/',
    sameSite: 'lax',
    secure: window.location.protocol === 'https:',
};

export function getAuthToken(): string | undefined {
    return Cookies.get(AUTH_TOKEN_COOKIE);
}

export function getUsername(): string | undefined {
    return Cookies.get(AUTH_USERNAME_COOKIE);
}

export function getUserId(): number | undefined {
    const token = getAuthToken();
    if (!token) return undefined;
    try {
        const decoded = jwtDecode<{ userId?: number }>(token);
        return decoded.userId;
    } catch {
        return undefined;
    }
}

export function isAuthenticated(): boolean {
    const token = getAuthToken();
    if (!token) {
        return false;
    }
    try {
        const decoded = jwtDecode<{ exp?: number }>(token);
        return !(typeof decoded.exp === 'number' && Date.now() >= decoded.exp * 1000);
    } catch {
        return false;
    }
}

function saveAuthToken(token: string) {
    Cookies.set(AUTH_TOKEN_COOKIE, token, cookieOptions);
}

function saveUsername(username: string) {
    Cookies.set(AUTH_USERNAME_COOKIE, username, cookieOptions);
}

export function logout() {
    Cookies.remove(AUTH_TOKEN_COOKIE, cookieOptions);
    Cookies.remove(AUTH_USERNAME_COOKIE, cookieOptions);
}

// Fetch with JWT-Token in header
export function authFetch(input: RequestInfo | URL, init?: RequestInit): Promise<Response> {
    const token = getAuthToken();
    const headers = new Headers(init?.headers);

    if (token) {
        headers.set('Authorization', `Bearer ${token}`);
    }

    return fetch(input, {...init, headers});
}

export async function login(credentials: LoginRequest): Promise<void> {
    const username = credentials.username.trim();

    if (!username || !credentials.password) {
        throw new Error('Bitte Benutzername und Passwort eingeben.');
    }

    const response = await fetch(LOGIN_ENDPOINT, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify({username, password: credentials.password}),
    });

    if (!response.ok) {
        const errorMessage = await getLoginErrorMessage(response);
        throw new Error(errorMessage);
    }

    const data = (await response.json()) as LoginResponse;
    const token = data.token;

    if (!token) {
        throw new Error('Login erfolgreich, aber die Antwort enthält kein JWT.');
    }

    saveAuthToken(token);
    saveUsername(data.username ?? username);
}

async function getLoginErrorMessage(response: Response): Promise<string> {
    const fallback = 'Login fehlgeschlagen.';

    try {
        const data = (await response.json()) as { message?: string; error?: string };

        if (data.message) {
            return data.message;
        }
        if (data.error) {
            return data.error;
        }
        return fallback;
    } catch (error) {
        if (error instanceof SyntaxError) {
            return fallback;
        }
        throw error;
    }
}
