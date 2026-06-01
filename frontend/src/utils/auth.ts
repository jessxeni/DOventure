import Cookies from 'js-cookie';

export interface LoginCredentials {
    username: string;
    password: string;
}

type LoginResponse = {
    token?: string;
    jwt?: string;
    accessToken?: string;
};

const LOGIN_ENDPOINT = '/login';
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

export function isAuthenticated(): boolean {
    const token = getAuthToken();
    return token !== undefined && token !== '';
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

export async function login(credentials: LoginCredentials): Promise<void> {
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

    let token: string | undefined;
    if (data.token) {
        token = data.token;
    } else if (data.jwt) {
        token = data.jwt;
    } else if (data.accessToken) {
        token = data.accessToken;
    }

    if (!token) {
        throw new Error('Login erfolgreich, aber die Antwort enthält kein JWT.');
    }

    saveAuthToken(token);
    saveUsername(username);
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
