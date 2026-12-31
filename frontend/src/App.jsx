import {useEffect, useState} from 'react';
import {Notice, Loading} from './components/common/index.js';
import {Shell} from './components/layout/Shell.jsx';
import {AuthScreen} from './pages/auth/AuthScreen.jsx';
import {SuperuserHome} from './pages/superuser/SuperuserHome.jsx';
import {AuditPage} from './pages/superuser/AuditPage.jsx';
import {AdminHome} from './pages/admin/AdminHome.jsx';
import {EmployeeHome} from './pages/employee/EmployeeHome.jsx';
import {ProfilePage} from './pages/employee/ProfilePage.jsx';
import {EmployeeDirectory} from './pages/employees/EmployeeDirectory.jsx';
import AttendancePage from './pages/attendance/AttendancePage.jsx';
import SalaryManagementPage from './pages/payroll/SalaryManagementPage.jsx';
import {SalarySlipsPage} from './pages/payroll/SalarySlipsPage.jsx';
import {PayrollPage} from './pages/payroll/PayrollPage.jsx';
import {PayrollReadPage} from './pages/payroll/PayrollReadPage.jsx';
import {PayrollPolicyPage} from './pages/payroll/PayrollPolicyPage.jsx';
import {api, clearToken, getToken, saveToken} from './services/api.js';
import {ROLE_LABELS, primaryRole} from './utils/roles.js';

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
    const allowedPages = role === 'ROLE_ADMIN' ? ['home', 'employees', 'attendance', 'salarySetup', 'salary', 'payroll', 'policies'] : role === 'ROLE_SUPERUSER' ? ['home', 'employees', 'audit', ...(payrollReadEnabled ? ['salary', 'payroll'] : [])] : ['home', 'profile', 'salary'];
    const selectedPage = !allowedPages.includes(page) ? 'home' : page;
    const navigate = (nextPage, roleFilter = '') => {
        setDirectoryRole(roleFilter);
        setPage(nextPage);
    };
    const updatePayrollReadPermission = async enabled => {
        try { const result = await api('/api/superuser/payroll-read-permission', {method: 'PUT', body: {enabled}}); setPayrollReadEnabled(Boolean(result.enabled)); setNotice({type: 'success', text: `SUPERUSER payroll read access ${result.enabled ? 'enabled' : 'disabled'}.`}); }
        catch (error) { setNotice({type: 'error', text: error.message}); }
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

export default App;
