export interface LoginCredentials {
    username: string;
    password: string;
}

const AUTH_COOKIE_NAME = 'doventure_jwt';

export function getAuthToken() {
    const tokenCookie = document.cookie
        .split('; ')
        .find((cookie) => cookie.startsWith(`${AUTH_COOKIE_NAME}=`));

    if (!tokenCookie) {
        return null;
    }

    return decodeURIComponent(tokenCookie.split('=').slice(1).join('='));
}

export function saveAuthToken(token: string) {
    document.cookie = `${AUTH_COOKIE_NAME}=${encodeURIComponent(token)}`;
}

export function clearAuthToken() {
    document.cookie = `${AUTH_COOKIE_NAME}=; Max-Age=0; Path=/`;
}

export async function requestLogin(credentials: LoginCredentials) {
    const username = credentials.username.trim();
    if (!username || !credentials.password) {
        throw new Error('Bitte Benutzername und Passwort eingeben.');
    }
    //TODO Implement real login in backend
    return `token-${username}`;
}
