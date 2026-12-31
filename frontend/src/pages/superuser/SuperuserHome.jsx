import {useEffect, useState} from 'react';
import {PageHeader, Notice, Metric} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function SuperuserHome({onNavigate, payrollReadEnabled, onPayrollPermissionChange}) {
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
        <section className="panel payroll-permission-panel"><div><p className="eyebrow">Payroll security</p><h2>SUPERUSER read access</h2><p className="muted">Allow superusers to view payroll runs, salary structures, payment history, and payslips. All write actions remain ADMIN-only.</p></div><label className="permission-toggle"><input type="checkbox" checked={payrollReadEnabled} onChange={event => onPayrollPermissionChange(event.target.checked)}/><span>{payrollReadEnabled ? 'Enabled' : 'Disabled'}</span></label></section>
    </>;
}
