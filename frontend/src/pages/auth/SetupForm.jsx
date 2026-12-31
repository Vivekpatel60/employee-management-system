import {useState} from 'react';
import {Field} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function SetupForm({onCreated, setNotice}) {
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
