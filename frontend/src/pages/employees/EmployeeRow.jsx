import {useState} from 'react';
import {Field} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function EmployeeRow({employee, role, username, onChanged, onDeleted, onError}) {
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
