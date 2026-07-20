type ProgressBarProps = {
    value: number;
    max: number;
};

export function ProgressBar({value, max}: ProgressBarProps) {
    const pct = Math.min(100, Math.round((value / max) * 100));
    return (
        <div className="progress-bar-track">
            <div className="progress-bar-fill" style={{width: `${pct}%`}}/>
        </div>
    );
}
