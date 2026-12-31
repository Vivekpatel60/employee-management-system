import {useState} from 'react';
import {Field} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function CreateEmployee({role, onCreated, onError}) {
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
