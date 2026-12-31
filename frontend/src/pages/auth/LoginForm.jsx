import {useState} from 'react';
import {Field} from '../../components/common/index.js';

export function LoginForm({onLogin, setNotice}) {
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
