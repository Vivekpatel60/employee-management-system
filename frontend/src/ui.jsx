export function PageHeader({eyebrow, title, subtitle}) {
    return (
        <header className="page-header">
            <div>
                <p className="eyebrow">{eyebrow}</p>
                <h1>{title}</h1>
                <p className="page-subtitle">{subtitle}</p>
            </div>
            <div className="today-chip">
                <span className="today-dot"></span>
                EMS workspace
            </div>
        </header>
    );
}

export function Field({label, children}) {
    return (
        <label className="field">
            <span>{label}</span>
            {children}
        </label>
    );
}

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

export function Loading({compact = false}) {
    return (
        <div className={compact ? 'loading compact-loading' : 'loading'}>
            <span className="spinner"></span>
            <span>{compact ? 'Loading…' : 'Loading your workspace…'}</span>
        </div>
    );
}
