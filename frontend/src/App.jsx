import {useEffect, useState} from 'react';
import {PageHeader, Field, Notice, Loading} from './ui.jsx';
import {SalarySlipsPage, PayrollPage, PayrollReadPage, PayrollPolicyPage} from './AdminPayrollPages.jsx';
import {api, clearToken, getToken, saveToken} from './api.js';
import AttendancePage from './AttendancePage.jsx';
import SalaryManagementPage from './SalaryManagementPage.jsx';

const ROLE_LABELS = {
    ROLE_SUPERUSER: 'Superuser', ROLE_ADMIN: 'Admin', ROLE_EMPLOYEE: 'Employee',
};

function primaryRole(user) {
    return user?.roles?.includes('ROLE_SUPERUSER') ? 'ROLE_SUPERUSER' : user?.roles?.includes('ROLE_ADMIN') ? 'ROLE_ADMIN' : 'ROLE_EMPLOYEE';
}

function App() {
    const [user, setUser] = useState(null);
    const [setupComplete, setSetupComplete] = useState(null);
    const [loading, setLoading] = useState(true);
    const [page, setPage] = useState('home');
    const [directoryRole, setDirectoryRole] = useState('');
    const [notice, setNotice] = useState(null);
    const [payrollReadEnabled, setPayrollReadEnabled] = useState(false);

    useEffect(() => {
        let active = true;
        const bootstrap = async () => {
            try {
                const token = getToken();
                if (token) {
                    const current = await api('/api/auth/me', {token});
                    if (active) {
                        setUser(current);
                        setSetupComplete(true);
                    }
                } else {
                    const status = await api('/api/setup/status', {token: null});
                    if (active) setSetupComplete(status.setupCompleted);
                }
            } catch (error) {
                clearToken();
                if (active) setNotice({type: 'error', text: error.message});
                try {
                    const status = await api('/api/setup/status', {token: null});
                    if (active) setSetupComplete(status.setupCompleted);
                } catch {
                    if (active) setSetupComplete(true);
                }
            } finally {
                if (active) setLoading(false);
            }
        };
        bootstrap();
        return () => {
            active = false;
        };
    }, []);

    useEffect(() => {
        if (primaryRole(user) !== 'ROLE_SUPERUSER') { setPayrollReadEnabled(false); return; }
        api('/api/superuser/payroll-read-permission').then(result => setPayrollReadEnabled(Boolean(result.enabled))).catch(() => setPayrollReadEnabled(false));
    }, [user]);

    useEffect(() => {
        const onUnauthorized = () => {
            // Intentional sign-out clears the token first; ignore late 401s from that request.
            if (!getToken()) return;
            clearToken();
            setUser(null);
            setSetupComplete(true);
            setPayrollReadEnabled(false);
            setPage('home');
            setNotice({type: 'error', text: 'Your session expired. Please sign in again.'});
        };
        window.addEventListener('ems:unauthorized', onUnauthorized);
        return () => window.removeEventListener('ems:unauthorized', onUnauthorized);
    }, []);

    const role = primaryRole(user);
    const signIn = async (username, password) => {
        const result = await api('/api/auth/login', {
            token: null, method: 'POST', body: {username, password},
        });
        saveToken(result.token);
        setUser({username: result.username, roles: result.roles});
        setSetupComplete(true);
        setPayrollReadEnabled(false);
        setNotice({type: 'success', text: `Signed in as ${ROLE_LABELS[result.roles[0]] || 'user'}.`});
        setPage('home');
    };

    const signOut = () => {
        const token = getToken();
        // Clear local session immediately so the login form always appears.
        clearToken();
        setUser(null);
        setSetupComplete(true);
        setPayrollReadEnabled(false);
        setNotice({type: 'success', text: 'You have signed out.'});
        setPage('home');
        if (token) {
            api('/api/auth/logout', {token, method: 'POST'}).catch(() => {});
        }
    };

    if (loading) return <Loading/>;
    if (!user) {
        return <AuthScreen setupComplete={setupComplete} setSetupComplete={setSetupComplete}
                           onLogin={signIn} notice={notice} setNotice={setNotice}/>;
    }

    const canManage = role === 'ROLE_ADMIN' || role === 'ROLE_SUPERUSER';
    const allowedPages = role === 'ROLE_ADMIN' ? ['home','employees','attendance','salarySetup','salary','payroll','policies'] : role === 'ROLE_SUPERUSER' ? ['home','employees','audit',...(payrollReadEnabled?['salary','payroll']:[])] : ['home','profile','salary'];
    const selectedPage = !allowedPages.includes(page) ? 'home' : page;
    const navigate = (nextPage, roleFilter = '') => {
        setDirectoryRole(roleFilter);
        setPage(nextPage);
    };
    const updatePayrollReadPermission = async enabled => {
        try { const result = await api('/api/superuser/payroll-read-permission',{method:'PUT',body:{enabled}});setPayrollReadEnabled(Boolean(result.enabled));setNotice({type:'success',text:`SUPERUSER payroll read access ${result.enabled?'enabled':'disabled'}.`}); }
        catch(error) { setNotice({type:'error',text:error.message}); }
    };
    return <Shell user={user} role={role} payrollReadEnabled={payrollReadEnabled} page={selectedPage} onNavigate={navigate} onSignOut={signOut}>
        {notice && <Notice notice={notice} onClose={() => setNotice(null)}/>}
        {selectedPage === 'employees' && canManage &&
            <EmployeeDirectory user={user} role={role} roleFilter={directoryRole} setNotice={setNotice}/>}
        {selectedPage === 'audit' && role === 'ROLE_SUPERUSER' && <AuditPage/>}
        {selectedPage === 'profile' && !canManage && <ProfilePage onNavigate={navigate}/>}
        {selectedPage === 'attendance' && role === 'ROLE_ADMIN' && <AttendancePage setNotice={setNotice}/>}
        {selectedPage === 'salarySetup' && role === 'ROLE_ADMIN' && <SalaryManagementPage setNotice={setNotice}/>}
        {selectedPage === 'salary' && <SalarySlipsPage admin={role !== 'ROLE_EMPLOYEE'}/>}
        {selectedPage === 'payroll' && role === 'ROLE_ADMIN' && <PayrollPage setNotice={setNotice}/>}
        {selectedPage === 'payroll' && role === 'ROLE_SUPERUSER' && payrollReadEnabled && <PayrollReadPage/>}
        {selectedPage === 'policies' && role === 'ROLE_ADMIN' && <PayrollPolicyPage setNotice={setNotice}/>}
        {selectedPage === 'home' && role === 'ROLE_SUPERUSER' && <SuperuserHome onNavigate={navigate} payrollReadEnabled={payrollReadEnabled} onPayrollPermissionChange={updatePayrollReadPermission}/>}
        {selectedPage === 'home' && role === 'ROLE_ADMIN' && <AdminHome onNavigate={navigate}/>}
        {selectedPage === 'home' && role === 'ROLE_EMPLOYEE' && <EmployeeHome onNavigate={navigate}/>}
    </Shell>;
}

function AuthScreen({setupComplete, setSetupComplete, onLogin, notice, setNotice}) {
    const [mode, setMode] = useState(setupComplete === false ? 'setup' : 'login');
    useEffect(() => setMode(setupComplete === false ? 'setup' : 'login'), [setupComplete]);

    // setupComplete null = still checking; keep the login shell visible so sign-out never lands on a blank card.
    if (setupComplete === null) {
        return <main className="auth-wrap">
            <section className="auth-card">
                <div className="brand"><span className="brand-mark">E</span><span>Employee Management</span></div>
                {notice && <Notice notice={notice} onClose={() => setNotice(null)}/>}
                <Loading compact/>
            </section>
        </main>;
    }

    return <main className="auth-wrap">
        <section className="auth-card">
            <div className="brand"><span className="brand-mark">E</span><span>Employee Management</span></div>
            <div className="auth-copy"><p
                className="eyebrow">{mode === 'setup' ? 'First-time setup' : 'Welcome back'}</p>
                <h1>{mode === 'setup' ? 'Create your superuser' : 'Sign in to EMS'}</h1>
                <p className="muted">{mode === 'setup' ? 'Set up the first account to get your workspace ready.' : 'Access your dashboard and employee information.'}</p>
            </div>
            {notice && <Notice notice={notice} onClose={() => setNotice(null)}/>}
            {mode === 'setup' ? <SetupForm onCreated={() => {
                setSetupComplete(true);
                setMode('login');
                setNotice({type: 'success', text: 'Superuser created. Sign in with your new account.'});
            }} setNotice={setNotice}/> : <LoginForm onLogin={onLogin} setNotice={setNotice}/>}
            {setupComplete && <p className="auth-foot">Need to create the first account? <button className="text-button"
                                                                                                 onClick={() => setMode('setup')}>Open
                setup</button></p>}
        </section>
    </main>;
}

function LoginForm({onLogin, setNotice}) {
    const [busy, setBusy] = useState(false);
    const submit = async (event) => {
        event.preventDefault();
        setBusy(true);
        setNotice(null);
        const form = new FormData(event.currentTarget);
        try {
            await onLogin(form.get('username').trim(), form.get('password'));
        } catch (error) {
            setNotice({type: 'error', text: error.message});
        } finally {
            setBusy(false);
        }
    };
    return <form className="stack-form" onSubmit={submit}>
        <Field label="Username"><input name="username" autoComplete="username" required autoFocus/></Field>
        <Field label="Password"><input name="password" type="password" autoComplete="current-password"
                                       required/></Field>
        <button className="button full" disabled={busy}>{busy ? 'Signing in…' : 'Sign in'} <span
            aria-hidden="true">→</span></button>
    </form>;
}

function SetupForm({onCreated, setNotice}) {
    const [busy, setBusy] = useState(false);
    const submit = async (event) => {
        event.preventDefault();
        setNotice(null);
        const values = new FormData(event.currentTarget);
        const username = values.get('username').trim();
        const password = values.get('password');
        if (password !== values.get('confirmPassword')) return setNotice({
            type: 'error', text: 'The passwords do not match.'
        });
        setBusy(true);
        try {
            await api('/api/setup/superuser', {token: null, method: 'POST', body: {username, password}});
            onCreated();
        } catch (error) {
            setNotice({type: 'error', text: error.message});
        } finally {
            setBusy(false);
        }
    };
    return <form className="stack-form" onSubmit={submit}>
        <Field label="Superuser username"><input name="username" minLength="4" maxLength="30" pattern="[A-Za-z0-9_]+"
                                                 autoComplete="username" required/></Field>
        <Field label="Password"><input name="password" type="password" minLength="10" maxLength="72"
                                       autoComplete="new-password" required/><small>Use 10 to 72
            characters.</small></Field>
        <Field label="Confirm password"><input name="confirmPassword" type="password" minLength="10" maxLength="72"
                                               autoComplete="new-password" required/></Field>
        <button className="button full" disabled={busy}>{busy ? 'Creating account…' : 'Create superuser'} <span
            aria-hidden="true">→</span></button>
    </form>;
}

function Shell({user, role, page, onNavigate, onSignOut, payrollReadEnabled, children}) {
    const links = role === 'ROLE_SUPERUSER' ? [['home', 'Overview'], ['employees', 'Employees'], ['audit', 'Audit activity'], ...(payrollReadEnabled ? [['payroll','Payroll'],['salary','Salary slips']] : [])] : role === 'ROLE_ADMIN' ? [['home', 'Overview'], ['employees', 'Employees'], ['attendance', 'Attendance'], ['salarySetup', 'Salary setup'], ['payroll', 'Payroll'], ['policies','Statutory policies'], ['salary', 'Salary slips']] : [['home', 'Home'], ['profile', 'My profile'], ['salary', 'My Salary Slips']];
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

function NavIcon({name}) {
    const icons = {home: '⌂', employees: '◫', audit: '◷', profile: '◎', salary: '₹', salarySetup: '◈', attendance: '▦', payroll: '▤', policies: '☰'};
    return <span className="nav-icon" aria-hidden="true">{icons[name]}</span>;
}

function SuperuserHome({onNavigate,payrollReadEnabled,onPayrollPermissionChange}) {
    const [stats, setStats] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/superuser/dashboard').then(setStats).catch((e) => setError(e.message));
    }, []);
    return <>
        <PageHeader eyebrow="System owner" title="Superuser overview"
                    subtitle="A clear view of your people, roles, and system activity."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div
            className="metric-grid four">{[['All accounts', stats?.totalEmployees], ['Superusers', stats?.totalSuperusers], ['Admins', stats?.totalAdmins]].map(([label, value], i) =>
            <Metric key={label} label={label} value={value} icon={['◉', '✦', '◈'][i]}/>)}<Metric label="Employees"
                                                                                                 value={stats?.totalRegularEmployees}
                                                                                                 icon="♙"
                                                                                                 onClick={() => onNavigate('employees', 'EMPLOYEE')}/>
        </div>
        <section className="panel welcome-panel">
            <div className="welcome-icon">✦</div>
            <div><p className="eyebrow">People and access</p><h2>Keep your organization in order</h2><p
                className="muted">Create employee accounts, update contact information, manage account status, and
                assign admin access.</p></div>
            <button className="button" onClick={() => onNavigate('employees')}>Manage employees <span>→</span></button>
        </section>
        <section className="panel info-panel">
            <div className="info-icon">⌁</div>
            <div><h3>Role protection is active</h3><p>Only superusers can assign admin roles or change admin accounts.
                Each role has its own dashboard.</p></div>
        </section>
        <section className="panel payroll-permission-panel"><div><p className="eyebrow">Payroll security</p><h2>SUPERUSER read access</h2><p className="muted">Allow superusers to view payroll runs, salary structures, payment history, and payslips. All write actions remain ADMIN-only.</p></div><label className="permission-toggle"><input type="checkbox" checked={payrollReadEnabled} onChange={event=>onPayrollPermissionChange(event.target.checked)}/><span>{payrollReadEnabled?'Enabled':'Disabled'}</span></label></section>
    </>;
}

function AdminHome({onNavigate}) {
    const [stats, setStats] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/admin/dashboard').then(setStats).catch((e) => setError(e.message));
    }, []);
    return <>
        <PageHeader eyebrow="Administration" title="Admin overview"
                    subtitle="Manage employee accounts and keep team records current."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div className="metric-grid three"><Metric label="All accounts" value={stats?.totalAccounts} icon="◉"/><Metric
            label="Admins" value={stats?.admins} icon="◈"/><Metric label="Employees" value={stats?.employees} icon="♙"
                                                                   onClick={() => onNavigate('employees', 'EMPLOYEE')}/>
        </div>
        <section className="panel welcome-panel">
            <div className="welcome-icon blue">◫</div>
            <div><p className="eyebrow">Employee directory</p><h2>Find and maintain employee records</h2><p
                className="muted">Search employees, add accounts, update details, and manage employee account
                status.</p></div>
            <button className="button" onClick={() => onNavigate('employees')}>Open directory <span>→</span></button>
        </section>
        <section className="panel info-panel">
            <div className="info-icon">i</div>
            <div><h3>Admin access</h3><p>You can manage employee accounts. Admin and superuser accounts are reserved for
                superuser management.</p></div>
        </section>
    </>;
}

function EmployeeHome({onNavigate}) {
    const [profile, setProfile] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/employees/me').then((result) => setProfile(result)).catch((e) => setError(e.message));
    }, []);
    return <>
        <PageHeader eyebrow="Employee portal"
                    title={profile ? `Welcome, ${profile.firstName || profile.username}` : 'Welcome to EMS'}
                    subtitle="Your account and personal information in one place."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <section className="employee-welcome panel">
            <div className="employee-art"><span>✦</span><span>◌</span><span>•</span></div>
            <div><p className="eyebrow">Your workspace</p><h2>Good to have you here.</h2><p className="muted">Keep your
                contact information up to date so your team can reach you.</p>
                <button className="button" onClick={() => onNavigate('profile')}>View my profile <span>→</span></button>
            </div>
        </section>
        <div className="metric-grid three profile-summary"><Metric label="Username" value={profile?.username || '—'}
                                                                   icon="@" compact/><Metric label="Role"
                                                                                             value="Employee" icon="♙"
                                                                                             compact/><Metric
            label="Account status" value={profile ? (profile.enabled ? 'Active' : 'Disabled') : '—'} icon="✓" compact/>
        </div>
    </>;
}

function ProfilePage({onNavigate}) {
    const [profile, setProfile] = useState(null);
    const [salary, setSalary] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/employees/me').then(setProfile).catch((e) => setError(e.message));
        api('/api/v1/salary/me').then(setSalary).catch(() => setSalary({}));
    }, []);
    return <>
        <PageHeader eyebrow="Personal information" title="My profile"
                    subtitle="View your employee information, assigned salary, and payslips. Contact an administrator to request a change."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div className="profile-layout">
            <section className="panel profile-identity">
                <div className="large-avatar">{profile?.username?.slice(0, 1).toUpperCase() || 'E'}</div>
                <h2>{[profile?.firstName, profile?.lastName].filter(Boolean).join(' ') || profile?.username || 'Your profile'}</h2>
                <p className="muted">{profile?.username}</p><span
                className="role-badge">{ROLE_LABELS[primaryRole({roles: [`ROLE_${profile?.role || 'EMPLOYEE'}`]})]}</span>
                <dl className="identity-list">
                    <dt>Account status</dt>
                    <dd>{profile?.enabled ? 'Active' : 'Disabled'}</dd>
                    <dt>Employee ID</dt>
                    <dd>{profile?.id ?? '—'}</dd>
                </dl>
            </section>
            <section className="panel">
                <div className="panel-heading">
                    <div><p className="eyebrow">Profile details</p><h2>Employee information</h2></div></div>
                <dl className="profile-readonly-grid">
                    <dt>First name</dt><dd>{profile?.firstName || 'Not provided'}</dd>
                    <dt>Last name</dt><dd>{profile?.lastName || 'Not provided'}</dd>
                    <dt>Email</dt><dd>{profile?.email || 'Not provided'}</dd>
                    <dt>Phone</dt><dd>{profile?.phone || 'Not provided'}</dd>
                    <dt>Date of birth</dt><dd>{profile?.dateOfBirth || 'Not provided'}</dd>
                </dl>
            </section>
            <section className="panel employee-salary-panel">
                <div className="panel-heading"><div><p className="eyebrow">Compensation</p><h2>Assigned salary</h2></div><span className="role-badge">Read only</span></div>
                {salary?.monthlyCtc ? <>
                    <div className="salary-summary"><div><small>Monthly CTC</small><strong>₹{Number(salary.monthlyCtc).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div><div><small>Annual CTC</small><strong>₹{Number(salary.annualCtc).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div><div><small>Effective from</small><strong>{salary.effectiveFrom}</strong></div></div>
                    <p className="muted small-text">{salary.structureName}</p>
                    <div className="salary-lines">{salary.components?.map((component, index) => <div className="salary-line" key={`${component.code}-${index}`}><span>{component.name}<small>{component.category.replaceAll('_', ' ').toLowerCase()}</small></span><strong>{component.percentage > 0 ? `${component.percentage}% of CTC` : `₹${Number(component.amount).toLocaleString('en-IN', {minimumFractionDigits: 2})}`}</strong></div>)}</div>
                    <button className="button" onClick={() => onNavigate('salary')}>View salary slips</button>
                </> : <p className="muted">A salary structure has not been assigned yet. Contact your administrator.</p>}
            </section>
        </div>
    </>;
}

function EmployeeDirectory({user, role, roleFilter, setNotice}) {
    const [keyword, setKeyword] = useState('');
    const [draft, setDraft] = useState('');
    const [page, setPage] = useState(0);
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [reload, setReload] = useState(0);
    const load = async () => {
        setLoading(true);
        setError('');
        try {
            const query = new URLSearchParams({page, size: 10, sortBy: 'id', sortDirection: 'desc'});
            if (keyword) query.set('keyword', keyword);
            if (roleFilter) query.set('role', roleFilter);
            const nextResult = await api(`/api/employees?${query}`);
            if (page > 0 && page >= nextResult.totalPages) {
                setPage(Math.max(0, nextResult.totalPages - 1));
                return;
            }
            setResult(nextResult);
        } catch (e) {
            setError(e.message);
        } finally {
            setLoading(false);
        }
    };
    useEffect(() => {
        load();
    }, [page, keyword, reload]);
    const search = (event) => {
        event.preventDefault();
        setPage(0);
        setKeyword(draft.trim());
    };
    return <>
        <PageHeader eyebrow="People" title={roleFilter === 'EMPLOYEE' ? 'Employee directory' : 'People directory'}
                    subtitle="Search and manage account details, status, and access."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div className="directory-layout"><CreateEmployee role={role} onCreated={() => {
            setNotice({type: 'success', text: 'Employee account created.'});
            setReload((value) => value + 1);
        }} onError={(text) => setNotice({type: 'error', text})}/>
            <section className="panel directory-panel">
                <div className="panel-heading">
                    <div><p className="eyebrow">Directory</p>
                        <h2>{roleFilter === 'EMPLOYEE' ? 'Employees' : 'People and accounts'}</h2></div>
                    <span className="count-badge">{result?.totalElements ?? 0} records</span></div>
                <form className="search-row" onSubmit={search}><label className="sr-only" htmlFor="employee-search">Search
                    employees</label><span className="search-icon">⌕</span><input id="employee-search" value={draft}
                                                                                  onChange={(event) => setDraft(event.target.value)}
                                                                                  placeholder="Search name, username, email, or phone"/>
                    <button className="button" type="submit">Search</button>
                </form>
                {loading ? <Loading compact/> : result?.content?.length ? <div className="table-scroll">
                    <table className="employee-table">
                        <thead>
                        <tr>
                            <th>Employee</th>
                            <th>Contact</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>{result.content.map((employee) => <EmployeeRow key={employee.id} employee={employee}
                                                                              role={role} username={user.username}
                                                                              onChanged={() => {
                                                                                  setNotice({
                                                                                      type: 'success',
                                                                                      text: 'Employee details updated.'
                                                                                  });
                                                                                  setReload((value) => value + 1);
                                                                              }} onDeleted={() => {
                            setNotice({type: 'success', text: 'Account deleted.'});
                            setReload((value) => value + 1);
                        }} onError={(text) => setNotice({type: 'error', text})}/>)}</tbody>
                    </table>
                </div> : <div className="empty-state">
                    <div className="empty-symbol">⌕</div>
                    <h3>No employees found</h3><p>Try a different search or create an account.</p></div>}
                {result?.totalPages > 1 && <div className="pagination">
                    <button className="button ghost" disabled={result.first}
                            onClick={() => setPage((value) => Math.max(0, value - 1))}>← Previous
                    </button>
                    <span>Page {result.page + 1} of {result.totalPages}</span>
                    <button className="button ghost" disabled={result.last}
                            onClick={() => setPage((value) => value + 1)}>Next →
                    </button>
                </div>}
            </section>
        </div>
    </>;
}

function CreateEmployee({role, onCreated, onError}) {
    const [busy, setBusy] = useState(false);
    const submit = async (event) => {
        event.preventDefault();
        const formElement = event.currentTarget;
        setBusy(true);
        const form = new FormData(formElement);
        const body = Object.fromEntries(form.entries());
        if (!body.dateOfBirth) delete body.dateOfBirth;
        try {
            await api('/api/employees', {method: 'POST', body});
            formElement.reset();
            onCreated();
        } catch (error) {
            onError(error.message);
        } finally {
            setBusy(false);
        }
    };
    return <section className="panel create-panel">
        <div className="panel-heading">
            <div><p className="eyebrow">New account</p><h2>Add an employee</h2></div>
            <span className="create-icon">＋</span></div>
        <p className="muted form-intro">Create an account with the employee’s basic details.</p>
        <form className="stack-form" onSubmit={submit}>
            <Field label="Username"><input name="username" minLength="4" maxLength="50" autoComplete="off"
                                           required/></Field>
            <div className="form-grid"><Field label="First name"><input name="firstName" maxLength="100"
                                                                        required/></Field><Field
                label="Last name"><input name="lastName" maxLength="100" required/></Field></div>
            <Field label="Email"><input name="email" type="email" autoComplete="email" required/></Field>
            <Field label="Phone"><input name="phone" inputMode="numeric" pattern="[0-9]{10,15}"
                                        title="Enter 10 to 15 digits" required/></Field>
            <Field label="Temporary password"><input name="password" type="password" minLength="10" maxLength="72"
                                                     autoComplete="new-password" required/><small>At least 10
                characters.</small></Field>
            <Field label="Date of birth · optional"><input name="dateOfBirth" type="date"/></Field>
            {role === 'ROLE_SUPERUSER' && <Field label="Role"><select name="role" defaultValue="EMPLOYEE">
                <option value="EMPLOYEE">Employee</option>
                <option value="ADMIN">Admin</option>
            </select><small>Superuser accounts are created during initial setup.</small></Field>}
            {role !== 'ROLE_SUPERUSER' && <input type="hidden" name="role" value="EMPLOYEE"/>}
            <button className="button full" disabled={busy}>{busy ? 'Creating…' : 'Create account'} <span>→</span>
            </button>
        </form>
    </section>;
}

function EmployeeRow({employee, role, username, onChanged, onDeleted, onError}) {
    const [editing, setEditing] = useState(false);
    const [busy, setBusy] = useState(false);
    const canManage = role === 'ROLE_SUPERUSER' ? employee.username !== username : employee.role === 'EMPLOYEE';
    const update = async (event) => {
        event.preventDefault();
        const values = Object.fromEntries(new FormData(event.currentTarget).entries());
        const body = {};
        ['username', 'firstName', 'lastName', 'email', 'phone', 'password', 'role'].forEach((field) => {
            if (values[field]?.trim()) body[field] = values[field].trim();
        });
        if (values.enabled) body.enabled = values.enabled === 'true';
        if (values.dateOfBirth) body.dateOfBirth = values.dateOfBirth;
        if (!Object.keys(body).length) return onError('Choose at least one field to update.');
        setBusy(true);
        try {
            await api(`/api/employees/${employee.id}`, {method: 'PATCH', body});
            setEditing(false);
            onChanged();
        } catch (error) {
            onError(error.message);
        } finally {
            setBusy(false);
        }
    };
    const remove = async () => {
        if (!window.confirm(`Delete ${employee.username}'s account? This cannot be undone.`)) return;
        try {
            await api(`/api/employees/${employee.id}`, {method: 'DELETE'});
            onDeleted();
        } catch (error) {
            onError(error.message);
        }
    };
    return <>
        <tr>
            <td>
                <div className="table-person"><span
                    className="table-avatar">{employee.firstName?.slice(0, 1) || employee.username.slice(0, 1)}</span><span><strong>{[employee.firstName, employee.lastName].filter(Boolean).join(' ') || employee.username}</strong><small>{employee.username}</small></span>
                </div>
            </td>
            <td>{employee.email || '—'}<small className="cell-sub">{employee.phone || 'No phone'}</small></td>
            <td><span className={`role-tag ${employee.role.toLowerCase()}`}>{employee.role}</span></td>
            <td><span
                className={employee.enabled ? 'status-dot active' : 'status-dot'}></span>{employee.enabled ? 'Active' : 'Disabled'}
            </td>
            <td>{canManage ? <div className="row-buttons">
                <button className="icon-button" aria-label={`Edit ${employee.username}`}
                        onClick={() => setEditing((value) => !value)}>{editing ? 'Close' : 'Edit'}</button>
                <button className="icon-button danger-text" aria-label={`Delete ${employee.username}`}
                        onClick={remove}>Delete
                </button>
            </div> : <span className="muted tiny">Superuser only</span>}</td>
        </tr>
        {editing && <tr className="edit-row">
            <td colSpan="5">
                <form className="edit-grid" onSubmit={update}>
                    <Field label="Username"><input name="username" minLength="4" maxLength="50"
                                                   placeholder={employee.username}/></Field><Field
                    label="First name"><input name="firstName" maxLength="100"
                                              placeholder={employee.firstName || 'Not set'}/></Field><Field
                    label="Last name"><input name="lastName" maxLength="100"
                                             placeholder={employee.lastName || 'Not set'}/></Field><Field label="Email"><input
                    name="email" type="email" placeholder={employee.email || 'Not set'}/></Field><Field
                    label="Phone"><input name="phone" pattern="[0-9]{10,15}" placeholder={employee.phone || 'Not set'}/></Field><Field
                    label="New password"><input name="password" type="password" minLength="10" maxLength="72"
                                                placeholder="Leave blank to keep"/></Field><Field label="Date of birth"><input
                    name="dateOfBirth" type="date"/></Field><Field label="Account status"><select name="enabled"
                                                                                                  defaultValue="">
                    <option value="">Keep current</option>
                    <option value="true">Active</option>
                    <option value="false">Disabled</option>
                </select></Field>
                    {role === 'ROLE_SUPERUSER' && <Field label="Role"><select name="role" defaultValue="">
                        <option value="">Keep current</option>
                        <option value="EMPLOYEE">Employee</option>
                        <option value="ADMIN">Admin</option>
                    </select></Field>}
                    <div className="edit-actions">
                        <button className="button" disabled={busy}>{busy ? 'Saving…' : 'Save changes'}</button>
                        <span className="muted tiny">Blank fields remain unchanged.</span></div>
                </form>
            </td>
        </tr>}
    </>;
}

function AuditPage() {
    const [result, setResult] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/superuser/audit-logs?page=0&size=30').then(setResult).catch((e) => setError(e.message));
    }, []);
    return <><PageHeader eyebrow="Security and activity" title="Audit activity"
                         subtitle="Recent requests and account activity for system review."/>{error &&
        <Notice notice={{type: 'error', text: error}}/>}
        <section className="panel audit-panel">
            <div className="panel-heading">
                <div><p className="eyebrow">Latest requests</p><h2>Audit log</h2></div>
                <span className="count-badge">{result?.totalElements ?? 0} records</span></div>
            {!result ? <Loading compact/> : <div className="table-scroll">
                <table className="employee-table">
                    <thead>
                    <tr>
                        <th>Time</th>
                        <th>Action</th>
                        <th>User</th>
                        <th>Request</th>
                        <th>Status</th>
                        <th>Trace</th>
                    </tr>
                    </thead>
                    <tbody>{result.content.map((item, index) => <tr key={`${item.traceId}-${index}`}>
                        <td>{item.occurredAt ? new Date(item.occurredAt).toLocaleString() : '—'}</td>
                        <td><span className="role-tag">{item.action}</span></td>
                        <td>{item.username || 'ANONYMOUS'}<small className="cell-sub">{item.userRole || '—'}</small>
                        </td>
                        <td>{item.method} {item.endpoint}<small className="cell-sub">{item.durationMs} ms</small></td>
                        <td><span
                            className={item.status >= 400 ? 'status-code failed' : 'status-code'}>{item.status}</span>
                        </td>
                        <td className="trace-cell">{item.traceId}</td>
                    </tr>)}</tbody>
                </table>
            </div>}
        </section>
    </>;
}


function Metric({label, value, icon, compact = false, onClick}) {
    const content = <>
        <div className="metric-top"><span>{label}</span><span className="metric-icon">{icon}</span></div>
        <strong>{value === undefined ? '—' : value}</strong></>;
    return onClick ?
        <button type="button" className={`metric-card metric-action ${compact ? 'compact' : ''}`} onClick={onClick}
                aria-label={`View ${value ?? 0} ${label.toLowerCase()}`}>{content}<span className="metric-hint">View list →</span>
        </button> : <article className={`metric-card ${compact ? 'compact' : ''}`}>{content}</article>;
}



export default App;
