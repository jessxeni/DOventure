import {getUsername} from '../utils/auth';

export function Profile() {
    const username = getUsername();

    return (
        <>
            <div>Username: {username ?? 'Nicht angemeldet'}</div>
            <div>Password:</div>
        </>
    );
}