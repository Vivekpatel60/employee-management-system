import {useEffect, useState} from 'react';
import {Notice, Loading} from '../../components/common/index.js';
import {LoginForm} from './LoginForm.jsx';
import {SetupForm} from './SetupForm.jsx';

export function AuthScreen({setupComplete, setSetupComplete, onLogin, notice, setNotice}) {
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
