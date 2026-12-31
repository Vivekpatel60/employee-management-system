export function Metric({label, value, icon, compact = false, onClick}) {
    const content = <>
        <div className="metric-top"><span>{label}</span><span className="metric-icon">{icon}</span></div>
        <strong>{value === undefined ? '—' : value}</strong></>;
    return onClick ?
        <button type="button" className={`metric-card metric-action ${compact ? 'compact' : ''}`} onClick={onClick}
                aria-label={`View ${value ?? 0} ${label.toLowerCase()}`}>{content}<span className="metric-hint">View list →</span>
        </button> : <article className={`metric-card ${compact ? 'compact' : ''}`}>{content}</article>;
}
