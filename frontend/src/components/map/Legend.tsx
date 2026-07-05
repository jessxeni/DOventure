import {CATEGORY_CONFIG} from "../../types-and-constants/CategoryConfig.ts";

function Legend() {
    return (
        <div
            style={{
                position: 'absolute',
                bottom: '24px',
                right: '10px',
                zIndex: 1000,
                background: 'white',
                padding: '10px 14px',
                borderRadius: '8px',
                boxShadow: '0 2px 8px rgba(0,0,0,0.25)',
                fontSize: '13px',
                lineHeight: '1.5',
            }}
        >
            {Object.entries(CATEGORY_CONFIG).map(([key, { color, label }]) => (
                <div
                    key={key}
                    style={{
                        display: 'flex',
                        alignItems: 'center',
                        gap: '8px',
                        marginBottom: '2px',
                    }}
                >
                    <svg
                        width="14"
                        height="21"
                        viewBox="0 0 24 36"
                        xmlns="http://www.w3.org/2000/svg"
                        style={{ flexShrink: 0 }}
                    >
                        <path
                            d="M12 0C5.4 0 0 5.4 0 12c0 9 12 24 12 24s12-15 12-24C24 5.4 18.6 0 12 0z"
                            fill={color}
                            stroke="white"
                            strokeWidth="1.5"
                        />
                        <circle cx="12" cy="12" r="4.5" fill="white" />
                    </svg>

                    <span>{label}</span>
                </div>
            ))}
        </div>
    );
}

export default Legend;