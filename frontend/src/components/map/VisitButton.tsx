import {useState} from "react";
import {authFetch, getUserId} from "../../utils/auth.ts";
import {VisitStatus} from "../../types-and-constants/VisitStatus.ts";

interface VisitButtonProps {
    mapObjectId: number;
    mapObjectType: string;
    points: number;
}

function VisitButton({ mapObjectId, mapObjectType, points }: VisitButtonProps) {
    const [status, setStatus] = useState<VisitStatus>('idle');

    const handleClick = () => {
        const userId = getUserId();
        if (!userId) {
            setStatus('error');
            return;
        }
        setStatus('loading');
        authFetch('/api/visit', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ userId, mapObjectId, mapObjectType, points }),
        })
            .then(res => {
                if (!res.ok) throw new Error('non-ok response');
                setStatus('success');
            })
            .catch(() => setStatus('error'));
    };

    if (status === 'success') {
        return <div style={{ color: 'green', marginTop: '6px' }}>Besucht! (+{points} Punkte)</div>;
    }
    if (status === 'error') {
        return <div style={{ color: 'red', marginTop: '6px' }}>Fehler</div>;
    }

    return (
        <button
            type="button"
            disabled={status === 'loading'}
            onClick={handleClick}
            style={{ marginTop: '6px', cursor: status === 'loading' ? 'wait' : 'pointer' }}
        >
            {status === 'loading' ? 'Lädt ...' : 'Besuchen'}
        </button>
    );
}
export default VisitButton;