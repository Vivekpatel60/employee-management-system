import {ROLE_LABELS} from '../../utils/roles.js';
import {NavIcon} from './NavIcon.jsx';

export function Shell({user, role, page, onNavigate, onSignOut, payrollReadEnabled, children}) {
    const links = role === 'ROLE_SUPERUSER'
        ? [['home', 'Overview'], ['employees', 'Employees'], ['audit', 'Audit activity'], ...(payrollReadEnabled ? [['payroll', 'Payroll'], ['salary', 'Salary slips']] : [])]
        : role === 'ROLE_ADMIN'
            ? [['home', 'Overview'], ['employees', 'Employees'], ['attendance', 'Attendance'], ['salarySetup', 'Salary setup'], ['payroll', 'Payroll'], ['policies', 'Statutory policies'], ['salary', 'Salary slips']]
            : [['home', 'Home'], ['profile', 'My profile'], ['salary', 'My Salary Slips']];
    return <div className="app-shell">
        <aside className="sidebar">
            <a href="#home" className="brand" onClick={(event) => {
                event.preventDefault();
                onNavigate('home');
            }}><span className="brand-mark">E</span><span>EMS<span className="brand-sub">People workspace</span></span></a>
            <div className="side-label">Workspace</div>
            <nav className="side-nav" aria-label="Main navigation">
                {links.map(([key, label]) => <button key={key} className={page === key ? 'nav-link active' : 'nav-link'}
                                                     onClick={() => onNavigate(key)}><NavIcon name={key}/>{label}
                </button>)}
            </nav>
            <div className="side-bottom">
                <div className="user-mini">
                    <span className="avatar" aria-hidden="true">{user.username?.slice(0, 1).toUpperCase()}</span>
                    <span className="user-mini-text">
                        <strong title={user.username}>{user.username}</strong>
                        <small className="user-role-line">Signed in as {ROLE_LABELS[role]}</small>
                    </span>
                </div>
                <button type="button" className="signout" onClick={onSignOut}>Sign out <span aria-hidden="true">↗</span></button>
            </div>
        </aside>
        <main className="main-area">
            <header className="mobile-top"><span className="brand-mark">E</span><span>EMS</span>
                <button className="mobile-out" onClick={onSignOut}>Sign out</button>
            </header>
            <div className="main-inner">{children}</div>
        </main>
    </div>;
}
