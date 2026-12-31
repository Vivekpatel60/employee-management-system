import {useEffect, useState} from 'react';
import {PageHeader, Notice, Metric} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function AdminHome({onNavigate}) {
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
