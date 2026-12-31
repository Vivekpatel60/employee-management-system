import {useEffect, useState} from 'react';
import {PageHeader, Notice} from '../../components/common/index.js';
import {api} from '../../services/api.js';
import {ROLE_LABELS, primaryRole} from '../../utils/roles.js';

export function ProfilePage({onNavigate}) {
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
