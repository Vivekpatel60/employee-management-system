import {useEffect, useState} from 'react';
import {api} from '../../services/api.js';
import {PageHeader, Notice} from '../../components/common/index.js';

export function PayrollReadPage() {
    const [runs, setRuns] = useState([]);
    const [selected, setSelected] = useState(null);
    const [rows, setRows] = useState([]);
    const [error, setError] = useState('');
    useEffect(() => { api('/api/v1/payroll/runs').then(setRuns).catch(e => setError(e.message)); }, []);
    const review = async run => { setSelected(run); try { setRows(await api(`/api/v1/payroll/runs/${run.id}/employees`)); setError(''); } catch (e) { setError(e.message); } };
    return <><PageHeader eyebrow="Read-only access" title="Payroll overview" subtitle="Payroll information is view-only for SUPERUSER accounts."/>{error && <Notice notice={{type: 'error', text: error}}/>}
        <section className="panel"><h2>Payroll runs</h2>{runs.length ? runs.map(run => <div className="payroll-run" key={run.id}><div><strong>{new Date(run.year, run.month - 1).toLocaleString(undefined, {month: 'long'})} {run.year}</strong><small>Created by {run.createdBy}</small></div><span className="status-pill">{run.status}</span><button className="button secondary" onClick={() => review(run)}>View</button></div>) : <p className="muted">No payroll runs available.</p>}</section>
        {selected && <section className="panel"><h2>Employee payroll snapshot</h2>{rows.length ? rows.map(row => <div className="payroll-run" key={row.id}><div><strong>{row.employeeName} · {row.username}</strong><small>Gross ₹{Number(row.gross).toLocaleString('en-IN')} · Deductions ₹{Number(row.deductions).toLocaleString('en-IN')} · Net ₹{Number(row.net).toLocaleString('en-IN')}</small></div><span className="status-pill">{row.paymentStatus}</span></div>) : <p className="muted">No employee rows are available for this run.</p>}</section>}
    </>;
}
