import {useEffect, useState} from 'react';
import {api} from './api.js';

const today = new Date().toISOString().slice(0, 10);
const money = value => `₹${Number(value || 0).toLocaleString('en-IN', {minimumFractionDigits: 2, maximumFractionDigits: 2})}`;
const employeeName = employee => [employee.firstName, employee.lastName].filter(Boolean).join(' ') || employee.username;

export default function SalaryManagementPage({setNotice}) {
    const [employees, setEmployees] = useState([]);
    const [structures, setStructures] = useState([]);
    const [employeeId, setEmployeeId] = useState('');
    const [structureId, setStructureId] = useState('');
    const [history, setHistory] = useState([]);
    const [monthlyCtc, setMonthlyCtc] = useState('');
    const [basicPercent, setBasicPercent] = useState('50');
    const [hraPercent, setHraPercent] = useState('30');
    const [pfPercent, setPfPercent] = useState('12');
    const [structureName, setStructureName] = useState('');
    const [effectiveFrom, setEffectiveFrom] = useState(today);
    const [reason, setReason] = useState('');
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');

    const load = async () => {
        setError('');
        try {
            const [employeeResult, structureResult] = await Promise.all([
                api('/api/employees?page=0&size=100&role=EMPLOYEE'),
                api('/api/v1/salary-structures'),
            ]);
            const list = employeeResult?.content || [];
            setEmployees(list);
            setStructures(structureResult || []);
            if (!employeeId && list.length) setEmployeeId(String(list[0].id));
            if (!structureId && structureResult?.length) setStructureId(String(structureResult[0].id));
        } catch (e) { setError(e.message); }
    };

    useEffect(() => { load(); }, []);
    useEffect(() => {
        if (!employeeId) { setHistory([]); return; }
        api(`/api/v1/salary-revisions?employeeId=${employeeId}`).then(setHistory).catch(e => setError(e.message));
    }, [employeeId]);

    const createStructure = async event => {
        event.preventDefault();
        const ctc = Number(monthlyCtc);
        const basicRate = Number(basicPercent);
        const hraRate = Number(hraPercent);
        const pfRate = Number(pfPercent);
        if (!(ctc > 0) || basicRate < 0 || hraRate < 0 || basicRate + hraRate > 100 || pfRate < 0 || pfRate > 100) {
            setError('Enter a positive monthly CTC, valid component percentages, and keep Basic + HRA at or below 100%.');
            return;
        }
        const basic = Number((ctc * basicRate / 100).toFixed(2));
        const hra = Number((ctc * hraRate / 100).toFixed(2));
        const allowance = Number((ctc - basic - hra).toFixed(2));
        setBusy(true); setError('');
        try {
            const created = await api('/api/v1/salary-structures', {method: 'POST', body: {
                name: structureName.trim(), monthlyCtc: ctc, annualCtc: Number((ctc * 12).toFixed(2)),
                components: [
                    {code: 'BASIC', name: 'Basic salary', category: 'EARNING', amount: basic},
                    {code: 'HRA', name: 'House rent allowance', category: 'EARNING', amount: hra},
                    {code: 'SPECIAL_ALLOWANCE', name: 'Special allowance', category: 'EARNING', amount: allowance},
                    {code: 'PF', name: 'Employee PF', category: 'EMPLOYEE_DEDUCTION', amount: 0, percentage: pfRate},
                ],
            }});
            setNotice({type: 'success', text: `Salary structure “${created.name}” created.`});
            setStructureName('');
            await load();
            setStructureId(String(created.id));
        } catch (e) { setError(e.message); }
        finally { setBusy(false); }
    };

    const assign = async event => {
        event.preventDefault();
        if (!employeeId || !structureId) return setError('Select an employee and salary structure first.');
        setBusy(true); setError('');
        try {
            await api('/api/v1/salary-revisions', {method: 'POST', body: {employeeId: Number(employeeId), salaryStructureId: Number(structureId), effectiveFrom, reason: reason.trim() || null}});
            setNotice({type: 'success', text: `Salary structure assigned to ${employeeName(employees.find(e => String(e.id) === employeeId) || {username: 'employee'})}.`});
            setReason('');
            setHistory(await api(`/api/v1/salary-revisions?employeeId=${employeeId}`));
        } catch (e) { setError(e.message); }
        finally { setBusy(false); }
    };

    return <>
        <PageHeader eyebrow="Compensation" title="Salary setup" subtitle="Create salary structures and assign effective-dated salary revisions to employees."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div className="salary-management-grid">
            <section className="panel">
                <div className="panel-heading"><div><p className="eyebrow">Reusable template</p><h2>Create salary structure</h2></div></div>
                <form className="stack-form" onSubmit={createStructure}>
                    <Field label="Structure name"><input value={structureName} onChange={e => setStructureName(e.target.value)} maxLength="100" placeholder="Monthly salary band" required/></Field>
                    <Field label="Monthly CTC (₹)"><input type="number" min="1" step="0.01" value={monthlyCtc} onChange={e => setMonthlyCtc(e.target.value)} required/></Field>
                    <div className="form-grid"><Field label="Basic (%)"><input type="number" min="0" max="100" step="0.01" value={basicPercent} onChange={e => setBasicPercent(e.target.value)}/></Field><Field label="HRA (%)"><input type="number" min="0" max="100" step="0.01" value={hraPercent} onChange={e => setHraPercent(e.target.value)}/></Field></div>
                    <Field label="Employee PF (%)"><input type="number" min="0" max="100" step="0.01" value={pfPercent} onChange={e => setPfPercent(e.target.value)}/></Field>
                    <p className="muted small-text">Remaining monthly CTC is assigned to special allowance. Annual CTC is calculated as 12 × monthly CTC.</p>
                    <button className="button" disabled={busy}>{busy ? 'Saving…' : 'Create structure'}</button>
                </form>
            </section>
            <section className="panel">
                <div className="panel-heading"><div><p className="eyebrow">Employee pay</p><h2>Assign salary</h2></div></div>
                {employees.length === 0 ? <p className="muted">Create employee accounts before assigning salary.</p> : <form className="stack-form" onSubmit={assign}>
                    <Field label="Employee"><select value={employeeId} onChange={e => setEmployeeId(e.target.value)}>{employees.map(employee => <option key={employee.id} value={employee.id}>{employeeName(employee)} · {employee.username}</option>)}</select></Field>
                    <Field label="Salary structure"><select value={structureId} onChange={e => setStructureId(e.target.value)}>{structures.map(structure => <option key={structure.id} value={structure.id}>{structure.name} · {money(structure.monthlyCtc)}/month</option>)}</select></Field>
                    <Field label="Effective from"><input type="date" value={effectiveFrom} onChange={e => setEffectiveFrom(e.target.value)} required/></Field>
                    <Field label="Reason"><input value={reason} maxLength="250" onChange={e => setReason(e.target.value)} placeholder="New hire, annual review, promotion"/></Field>
                    <button className="button" disabled={busy || !structures.length}>{busy ? 'Saving…' : 'Assign salary'}</button>
                    {!structures.length && <p className="muted small-text">Create a salary structure before assigning one.</p>}
                </form>}
            </section>
        </div>
        <section className="panel salary-history-panel">
            <div className="panel-heading"><div><p className="eyebrow">Effective dated history</p><h2>{employees.find(e => String(e.id) === employeeId) ? employeeName(employees.find(e => String(e.id) === employeeId)) : 'Salary revisions'}</h2></div></div>
            {history.length ? <div className="table-scroll"><table><thead><tr><th>Effective from</th><th>Structure</th><th>Monthly CTC</th><th>Annual CTC</th><th>Reason</th></tr></thead><tbody>{history.map(revision => {const structure = structures.find(item => item.id === revision.salaryStructureId); return <tr key={revision.id}><td>{revision.effectiveFrom}</td><td>{structure?.name || `Structure ${revision.salaryStructureId}`}</td><td>{money(revision.monthlyCtc)}</td><td>{money(revision.annualCtc)}</td><td>{revision.reason || '—'}</td></tr>;})}</tbody></table></div> : <p className="muted">No salary has been assigned to this employee yet.</p>}
        </section>
    </>;
}

function Field({label, children}) { return <label className="field">{label}{children}</label>; }
function PageHeader({eyebrow, title, subtitle}) { return <header className="page-header"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="page-subtitle">{subtitle}</p></div></header>; }
function Notice({notice}) { return <div className={`notice ${notice.type === 'error' ? 'error' : ''}`} role="status">{notice.text}</div>; }
