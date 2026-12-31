export function Notice({notice, onClose}) {
    return (
        <div
            className={`notice ${notice.type || 'error'}`}
            role={notice.type === 'error' ? 'alert' : 'status'}
        >
            <span className="notice-mark">{notice.type === 'error' ? '!' : '✓'}</span>
            <span>{notice.text}</span>
            {onClose && (
                <button className="notice-close" aria-label="Dismiss notice" onClick={onClose}>
                    ×
                </button>
            )}
        </div>
    );
}
