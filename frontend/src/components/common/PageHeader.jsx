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
