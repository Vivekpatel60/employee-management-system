import {useEffect, useState} from 'react';
import {api} from '../../services/api.js';
import {PageHeader, Field, Notice} from '../../components/common/index.js';

export function PayrollPage({setNotice}) {
    const [runs, setRuns] = useState([]);
    const [selected, setSelected] = useState(null);
    const [payrollRows, setPayrollRows] = useState([]);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    const refresh = () => api('/api/v1/payroll/runs').then(setRuns).catch(e => setError(e.message));
    const openRun = async run => { setSelected(run); setError(''); try { setPayrollRows(await api(`/api/v1/payroll/runs/${run.id}/employees`)); } catch (e) { setError(e.message); } };
    useEffect(() => { refresh(); }, []);
    const create = async event => {
        event.preventDefault(); setBusy(true); setError('');
        const data = new FormData(event.currentTarget);
        try { await api('/api/v1/payroll/runs', {method: 'POST', body: {year: Number(data.get('year')), month: Number(data.get('month'))}}); setNotice({type: 'success', text: 'Payroll run created. Add reviewed attendance inputs to calculate it.'}); refresh(); event.currentTarget.reset(); }
        catch (e) { setError(e.message); } finally { setBusy(false); }
    };
    const calculate = async () => { if (!selected) return; setBusy(true); try { await api(`/api/v1/payroll/runs/${selected.id}/calculate`, {method: 'POST'}); setNotice({type: 'success', text: 'Payroll calculated from configured calendar, attendance, and approved leave records.'}); await openRun({...selected, status: 'CALCULATED'}); refresh(); } catch (e) { setError(e.message); } finally { setBusy(false); } };
    const approve = async () => { if (!selected) return; setBusy(true); try { await api(`/api/v1/payroll/runs/${selected.id}/approve`, {method: 'POST'}); setNotice({type: 'success', text: 'Payroll run approved.'}); await openRun({...selected, status: 'APPROVED'}); refresh(); } catch (e) { setError(e.message); } finally { setBusy(false); } };
    const generate = async row => { setBusy(true); try { await api(`/api/v1/payslips/generate?employeePayrollId=${row.id}`, {method: 'POST'}); setNotice({type: 'success', text: `Payslip generated for ${row.username}.`}); } catch (e) { setError(e.message); } finally { setBusy(false); } };
    return <><PageHeader eyebrow="Administration" title="Payroll" subtitle="Create and track monthly payroll runs. Salary structures and revisions are managed through the payroll API."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <form className="panel payroll-create" onSubmit={create}><Field label="Year"><input name="year" type="number" min="2000" max="2200" defaultValue={new Date().getFullYear()} required/></Field><Field label="Month"><select name="month" defaultValue={new Date().getMonth() + 1}>{Array.from({length: 12}, (_, i) => <option value={i + 1} key={i + 1}>{new Date(2000, i).toLocaleString(undefined, {month: 'long'})}</option>)}</select></Field><button className="button" disabled={busy}>{busy ? 'Creating…' : 'Create payroll run'}</button></form>
        <section className="panel"><h2>Payroll runs</h2>{runs.length ? <div className="payroll-run-list">{runs.map(run => <div className="payroll-run" key={run.id}><div><strong>{new Date(run.year, run.month - 1).toLocaleString(undefined, {month: 'long'})} {run.year}</strong><small>Created by {run.createdBy}</small></div><span className="status-pill">{run.status}</span><button className="button secondary" onClick={() => openRun(run)}>Review</button></div>)}</div> : <p className="muted">No payroll runs yet.</p>}</section>
        {selected && <section className="panel payroll-review"><div className="payroll-review-head"><div><p className="eyebrow">Run review</p><h2>{new Date(selected.year, selected.month - 1).toLocaleString(undefined, {month: 'long'})} {selected.year}</h2></div><div className="slip-actions">{selected.status === 'DRAFT' && <button className="button" disabled={busy} onClick={calculate}>Calculate payroll</button>}{selected.status === 'CALCULATED' && <button className="button" disabled={busy} onClick={approve}>Approve payroll</button>}</div></div>
            {payrollRows.length ? <div className="payroll-run-list">{payrollRows.map(row => <div className="payroll-run" key={row.id}><div><strong>{row.employeeName || row.username}</strong><small>Net ₹{Number(row.net).toLocaleString('en-IN', {minimumFractionDigits: 2})} · {row.paymentStatus}</small></div><button className="button secondary" disabled={busy || selected.status === 'DRAFT'} onClick={() => generate(row)}>Generate payslip</button></div>)}</div> : <p className="muted">Review rows appear after payroll calculation.</p>}
        </section>}
    </>;
}
