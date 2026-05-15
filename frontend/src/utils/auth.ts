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

export function saveAuthToken(token: string) {
  Cookies.set(AUTH_TOKEN_COOKIE, token, cookieOptions);
}

export function saveUsername(username: string) {
  Cookies.set(AUTH_USERNAME_COOKIE, username, cookieOptions);
}

export function clearAuthToken() {
  Cookies.remove(AUTH_TOKEN_COOKIE, cookieOptions);
  Cookies.remove(AUTH_USERNAME_COOKIE, cookieOptions);
}

export async function requestLogin(credentials: LoginCredentials): Promise<string> {
  const username = credentials.username.trim();

  if (!username || !credentials.password) {
    throw new Error('Bitte Benutzername und Passwort eingeben.');
  }

  const response = await fetch(LOGIN_ENDPOINT, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ username, password: credentials.password }),
  });

  if (!response.ok) {
    throw new Error(await getLoginErrorMessage(response));
  }

  const data = (await response.json()) as LoginResponse;
  const token = data.token ?? data.jwt ?? data.accessToken;

  if (!token) {
    throw new Error('Login erfolgreich, aber die Antwort enthält kein JWT.');
  }

  return token;
}

export async function login(credentials: LoginCredentials): Promise<void> {
  const username = credentials.username.trim();
  const token = await requestLogin(credentials);

  saveAuthToken(token);
  saveUsername(username);
}

async function getLoginErrorMessage(response: Response): Promise<string> {
  try {
    const data = (await response.json()) as { message?: string; error?: string };
    return data.message ?? data.error ?? 'Login fehlgeschlagen.';
  } catch {
    return 'Login fehlgeschlagen.';
  }
}
