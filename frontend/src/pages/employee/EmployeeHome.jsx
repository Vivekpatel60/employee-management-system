import {useEffect, useState} from 'react';
import {PageHeader, Notice, Metric} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function EmployeeHome({onNavigate}) {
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
