export function Loading({compact = false}) {
    return (
        <div className={compact ? 'loading compact-loading' : 'loading'}>
            <span className="spinner"></span>
            <span>{compact ? 'Loading…' : 'Loading your workspace…'}</span>
        </div>
    );
}
