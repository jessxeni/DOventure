import {getUsername} from '../utils/auth';
import './Profile.css';

export function Profile() {
    const username = getUsername();

    return (
        <main className='profile-page'>
            <div className='profile-card'>
                <h1>Profil</h1>

                <div className='profile-field'>
                    <label>Username</label>
                    <div className='profile-value'>
                        {username ?? 'Nicht angemeldet'}
                    </div>
                </div>

                <div className='profile-field'>
                    <label>Password</label>
                    <div className='profile-value'>
                        ••••••••
                    </div>
                </div>

                <button type='button' className='profile-button'>
                    Profil bearbeiten
                </button>
            </div>
        </main>
    );
}