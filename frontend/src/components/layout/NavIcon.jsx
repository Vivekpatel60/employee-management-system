export function NavIcon({name}) {
    const icons = {
        home: '⌂',
        employees: '◫',
        audit: '◷',
        profile: '◎',
        salary: '₹',
        salarySetup: '◈',
        attendance: '▦',
        payroll: '▤',
        policies: '☰',
    };
    return <span className="nav-icon" aria-hidden="true">{icons[name]}</span>;
}
