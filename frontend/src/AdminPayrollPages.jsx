import {useEffect, useRef, useState} from 'react';
import {api, getToken} from './api.js';
import {PageHeader, Field, Notice} from './ui.jsx';

export function SalarySlipsPage({admin = false}) {
    const [year, setYear] = useState(String(new Date().getFullYear()));
    const [slips, setSlips] = useState([]);
    const [selected, setSelected] = useState(null);
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);
    const load = async (value = year) => {
        setError('');
        try { setSlips(admin ? (await api('/api/v1/payslips')).filter(slip => Number(slip.year) === Number(value)) : await api(`/api/v1/payslips/my/year/${value}`)); }
        catch (e) { setError(e.message); }
    };
    useEffect(() => { load(); }, []);
    const openSlip = async (id) => {
        try { setSelected(admin ? slips.find(slip => slip.id === id) : await api(`/api/v1/payslips/my/${id}`)); setError(''); }
        catch (e) { setError(e.message); }
    };
    const download = async (slip, print = false) => {
        setBusy(true); setError('');
        try {
            const route = admin ? `/api/v1/payslips/${slip.id}/download` : `/api/v1/payslips/my/${slip.id}/download`;
            const response = await fetch(route, {headers: {Authorization: `Bearer ${getToken()}`}});
            if (!response.ok) throw new Error('Could not download this salary slip.');
            const url = URL.createObjectURL(await response.blob());
            const link = document.createElement('a'); link.href = url;
            if (print) { window.open(url, '_blank', 'noopener'); }
            else { link.download = `${slip.payslipNumber}.pdf`; link.click(); }
            window.setTimeout(() => URL.revokeObjectURL(url), 60000);
        } catch (e) { setError(e.message); } finally { setBusy(false); }
    };
    return <>
        <PageHeader eyebrow={admin ? 'Administration' : 'Employee portal'} title={admin ? 'Employee Salary Slips' : 'My Salary Slips'} subtitle={admin ? 'Review and download finalized payslips for all employees.' : 'View your finalized monthly pay, payment status, and downloadable salary slips.'}/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <section className="panel salary-filter"><Field label="Salary year"><select value={year} onChange={e => {setYear(e.target.value); load(e.target.value);}}>{Array.from({length: 8}, (_,i) => String(new Date().getFullYear()-i)).map(y => <option key={y}>{y}</option>)}</select></Field><span className="muted">{admin ? 'Employee payslip access is role protected.' : 'Only your own payslips are available here.'}</span></section>
        <section className="salary-slip-grid">{slips.length ? slips.map(slip => <article className="panel salary-slip-card" key={slip.id}>
            <div className="slip-card-top"><div><p className="eyebrow">{new Date(slip.year, slip.month - 1).toLocaleString(undefined, {month: 'long'})} {slip.year}</p><h2>{slip.payslipNumber}</h2></div><span className={`status-pill ${slip.paymentStatus === 'PAID' ? 'paid' : ''}`}>{slip.paymentStatus}</span></div>
            <div className="slip-amount"><small>Net salary</small><strong>₹{Number(slip.net).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div>
            <div className="slip-summary"><span>Gross ₹{Number(slip.gross).toLocaleString('en-IN')}</span><span>Deductions ₹{Number(slip.deductions).toLocaleString('en-IN')}</span><span>Payment {slip.paymentDate || 'Pending'}</span></div>
            <div className="slip-actions"><button className="button secondary" onClick={() => openSlip(slip.id)}>View breakdown</button><button className="button" disabled={busy} onClick={() => download(slip)}>Download PDF</button></div>
        </article>) : <div className="panel empty-state"><h2>No salary slips for {year}</h2><p className="muted">Finalized payslips will appear here after payroll is processed.</p></div>}</section>
        {selected && <div className="modal-backdrop" onClick={() => setSelected(null)}><section className="panel slip-detail" onClick={e => e.stopPropagation()}>
            <button className="modal-close" aria-label="Close" onClick={() => setSelected(null)}>×</button><p className="eyebrow">{selected.payslipNumber}</p><h2>{selected.employeeName}</h2><p className="muted">{new Date(selected.year, selected.month - 1).toLocaleString(undefined, {month:'long'})} {selected.year} · Payment {selected.paymentStatus} · {selected.paymentDate}</p>
            <div className="salary-lines">{selected.lines?.map((line,index) => <div className="salary-line" key={`${line.code}-${index}`}><span>{line.name}<small>{line.category.replaceAll('_',' ').toLowerCase()}</small></span><strong>₹{Number(line.amount).toLocaleString('en-IN',{minimumFractionDigits:2})}</strong></div>)}</div>
            <div className="slip-totals"><div><span>Gross earnings</span><strong>₹{Number(selected.gross).toLocaleString('en-IN',{minimumFractionDigits:2})}</strong></div><div><span>Total deductions</span><strong>₹{Number(selected.deductions).toLocaleString('en-IN',{minimumFractionDigits:2})}</strong></div><div className="net-total"><span>Net salary</span><strong>₹{Number(selected.net).toLocaleString('en-IN',{minimumFractionDigits:2})}</strong></div></div>
            <div className="slip-actions"><button className="button secondary" disabled={busy} onClick={() => download(selected, true)}>Print slip</button><button className="button" disabled={busy} onClick={() => download(selected)}>Download PDF</button></div>
        </section></div>}
    </>;
}

export function PayrollPage({setNotice}) {
    const [runs, setRuns] = useState([]);
    const [selected, setSelected] = useState(null);
    const [payrollRows, setPayrollRows] = useState([]);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');
    const refresh = () => api('/api/v1/payroll/runs').then(setRuns).catch(e => setError(e.message));
    const openRun = async run => { setSelected(run); setError(''); try { setPayrollRows(await api(`/api/v1/payroll/runs/${run.id}/employees`)); } catch(e) { setError(e.message); } };
    useEffect(() => { refresh(); }, []);
    const create = async event => {
        event.preventDefault(); setBusy(true); setError('');
        const data = new FormData(event.currentTarget);
        try { await api('/api/v1/payroll/runs', {method:'POST',body:{year:Number(data.get('year')),month:Number(data.get('month'))}}); setNotice({type:'success',text:'Payroll run created. Add reviewed attendance inputs to calculate it.'}); refresh(); event.currentTarget.reset(); }
        catch(e) { setError(e.message); } finally { setBusy(false); }
    };
    const calculate = async () => {if(!selected)return;setBusy(true);try{await api(`/api/v1/payroll/runs/${selected.id}/calculate`,{method:'POST'});setNotice({type:'success',text:'Payroll calculated from configured calendar, attendance, and approved leave records.'});await openRun({...selected,status:'CALCULATED'});refresh();}catch(e){setError(e.message);}finally{setBusy(false);}};
    const approve = async () => {if(!selected)return;setBusy(true);try{await api(`/api/v1/payroll/runs/${selected.id}/approve`,{method:'POST'});setNotice({type:'success',text:'Payroll run approved.'});await openRun({...selected,status:'APPROVED'});refresh();}catch(e){setError(e.message);}finally{setBusy(false);}};
    const generate = async row => {setBusy(true);try{await api(`/api/v1/payslips/generate?employeePayrollId=${row.id}`,{method:'POST'});setNotice({type:'success',text:`Payslip generated for ${row.username}.`});}catch(e){setError(e.message);}finally{setBusy(false);}};
    return <><PageHeader eyebrow="Administration" title="Payroll" subtitle="Create and track monthly payroll runs. Salary structures and revisions are managed through the payroll API."/>
        {error && <Notice notice={{type:'error',text:error}}/>}
        <form className="panel payroll-create" onSubmit={create}><Field label="Year"><input name="year" type="number" min="2000" max="2200" defaultValue={new Date().getFullYear()} required/></Field><Field label="Month"><select name="month" defaultValue={new Date().getMonth()+1}>{Array.from({length:12},(_,i)=><option value={i+1} key={i+1}>{new Date(2000,i).toLocaleString(undefined,{month:'long'})}</option>)}</select></Field><button className="button" disabled={busy}>{busy?'Creating…':'Create payroll run'}</button></form>
        <section className="panel"><h2>Payroll runs</h2>{runs.length ? <div className="payroll-run-list">{runs.map(run=><div className="payroll-run" key={run.id}><div><strong>{new Date(run.year,run.month-1).toLocaleString(undefined,{month:'long'})} {run.year}</strong><small>Created by {run.createdBy}</small></div><span className="status-pill">{run.status}</span><button className="button secondary" onClick={()=>openRun(run)}>Review</button></div>)}</div>:<p className="muted">No payroll runs yet.</p>}</section>
        {selected && <section className="panel payroll-review"><div className="payroll-review-head"><div><p className="eyebrow">Run review</p><h2>{new Date(selected.year,selected.month-1).toLocaleString(undefined,{month:'long'})} {selected.year}</h2></div><div className="slip-actions">{selected.status==='DRAFT'&&<button className="button" disabled={busy} onClick={calculate}>Calculate payroll</button>}{selected.status==='CALCULATED'&&<button className="button" disabled={busy} onClick={approve}>Approve payroll</button>}</div></div>
            {payrollRows.length ? <div className="payroll-run-list">{payrollRows.map(row=><div className="payroll-run" key={row.id}><div><strong>{row.employeeName || row.username}</strong><small>Net ₹{Number(row.net).toLocaleString('en-IN',{minimumFractionDigits:2})} · {row.paymentStatus}</small></div><button className="button secondary" disabled={busy||selected.status==='DRAFT'} onClick={()=>generate(row)}>Generate payslip</button></div>)}</div>:<p className="muted">Review rows appear after payroll calculation.</p>}
        </section>}
    </>;
}

export function PayrollReadPage() {
    const [runs,setRuns]=useState([]); const [selected,setSelected]=useState(null); const [rows,setRows]=useState([]); const [error,setError]=useState('');
    useEffect(()=>{api('/api/v1/payroll/runs').then(setRuns).catch(e=>setError(e.message));},[]);
    const review=async run=>{setSelected(run);try{setRows(await api(`/api/v1/payroll/runs/${run.id}/employees`));setError('');}catch(e){setError(e.message);}};
    return <><PageHeader eyebrow="Read-only access" title="Payroll overview" subtitle="Payroll information is view-only for SUPERUSER accounts."/>{error&&<Notice notice={{type:'error',text:error}}/>}
        <section className="panel"><h2>Payroll runs</h2>{runs.length?runs.map(run=><div className="payroll-run" key={run.id}><div><strong>{new Date(run.year,run.month-1).toLocaleString(undefined,{month:'long'})} {run.year}</strong><small>Created by {run.createdBy}</small></div><span className="status-pill">{run.status}</span><button className="button secondary" onClick={()=>review(run)}>View</button></div>):<p className="muted">No payroll runs available.</p>}</section>
        {selected&&<section className="panel"><h2>Employee payroll snapshot</h2>{rows.length?rows.map(row=><div className="payroll-run" key={row.id}><div><strong>{row.employeeName} · {row.username}</strong><small>Gross ₹{Number(row.gross).toLocaleString('en-IN')} · Deductions ₹{Number(row.deductions).toLocaleString('en-IN')} · Net ₹{Number(row.net).toLocaleString('en-IN')}</small></div><span className="status-pill">{row.paymentStatus}</span></div>):<p className="muted">No employee rows are available for this run.</p>}</section>}
    </>;
}

export function PayrollPolicyPage({setNotice}) {
    const [policies, setPolicies] = useState([]);
    const [error, setError] = useState('');
    const [busy, setBusy] = useState(false);
    const [editing, setEditing] = useState(null);
    const formRef = useRef(null);
    const refresh = () => api('/api/v1/payroll/statutory-policies').then(setPolicies).catch(e => setError(e.message));
    useEffect(() => { refresh(); }, []);
    const edit = policy => {
        const form = formRef.current;
        if (!form) return;
        const tomorrow = new Date();
        tomorrow.setDate(tomorrow.getDate() + 1);
        const values = {
            policyCode: policy.policyCode, componentName: policy.componentName,
            jurisdictionCode: policy.jurisdictionCode, tierCode: policy.tierCode,
            ruleVersion: `${policy.ruleVersion}-REV`, sourceReference: policy.sourceReference,
            effectiveFrom: tomorrow.toISOString().slice(0, 10), effectiveTo: '',
            wageBasis: policy.wageBasis, calculationMode: policy.calculationMode,
            employeeRate: policy.employeeRate, employerRate: policy.employerRate,
            employeeFixed: policy.employeeFixed, employerFixed: policy.employerFixed,
            contributionWageCap: policy.contributionWageCap || '',
            eligibilityWageFloor: policy.eligibilityWageFloor || '',
            eligibilityWageCeiling: policy.eligibilityWageCeiling || '',
        };
        Object.entries(values).forEach(([name, value]) => { if (form.elements[name]) form.elements[name].value = value; });
        setEditing(policy);
        form.scrollIntoView({behavior: 'smooth', block: 'start'});
    };
    const cancelEdit = () => { formRef.current?.reset(); setEditing(null); setError(''); };
    const save = async event => {
        event.preventDefault();
        const form = event.currentTarget;
        setBusy(true); setError('');
        const values = new FormData(form);
        const text = name => String(values.get(name) || '').trim();
        const amount = name => text(name) ? Number(text(name)) : null;
        const body = {
            policyCode: text('policyCode'), componentName: text('componentName'),
            jurisdictionCode: text('jurisdictionCode'), tierCode: text('tierCode') || 'DEFAULT',
            ruleVersion: text('ruleVersion'), sourceReference: text('sourceReference'),
            effectiveFrom: text('effectiveFrom'), effectiveTo: text('effectiveTo') || null,
            wageBasis: text('wageBasis'), calculationMode: text('calculationMode'),
            employeeRate: amount('employeeRate') ?? 0, employerRate: amount('employerRate') ?? 0,
            employeeFixed: amount('employeeFixed') ?? 0, employerFixed: amount('employerFixed') ?? 0,
            contributionWageCap: amount('contributionWageCap'),
            eligibilityWageFloor: amount('eligibilityWageFloor'),
            eligibilityWageCeiling: amount('eligibilityWageCeiling'), active: true,
        };
        try {
            await api('/api/v1/payroll/statutory-policies', {method: 'POST', body});
            setNotice({type: 'success', text: editing ? `New ${editing.policyCode} policy version saved.` : 'Statutory policy version saved.'});
            form.reset();
            setEditing(null);
            await refresh();
        } catch (e) { setError(e.message); }
        finally { setBusy(false); }
    };
    return <>
        <PageHeader eyebrow="Payroll configuration" title="Statutory policies" subtitle="Edit a policy by creating a new effective-dated version. Existing payroll snapshots remain unchanged."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <form ref={formRef} className="panel policy-form" onSubmit={save}>
            <div className="panel-heading"><div><p className="eyebrow">{editing ? 'New policy version' : 'Policy setup'}</p><h2>{editing ? `Edit ${editing.policyCode} policy` : 'Create policy version'}</h2></div>{editing && <button type="button" className="button ghost" onClick={cancelEdit}>Cancel edit</button>}</div>
            {editing && <p className="muted small-text">This saves a new version effective on the selected date; prior payroll calculations keep their original policy snapshot.</p>}
            <Field label="Policy code"><input name="policyCode" placeholder="PF, ESI, PT, TDS" maxLength="40" required/></Field>
            <Field label="Payslip component name"><input name="componentName" required/></Field>
            <Field label="Jurisdiction"><input name="jurisdictionCode" defaultValue="IN" placeholder="IN or IN-GJ" required/></Field>
            <Field label="Wage tier code"><input name="tierCode" defaultValue="DEFAULT" placeholder="SLAB_1" required/></Field>
            <Field label="Rule version"><input name="ruleVersion" placeholder="Act/rule notification version" required/></Field>
            <Field label="Source reference"><input name="sourceReference" placeholder="Official notification or policy citation" required/></Field>
            <Field label="Effective from"><input name="effectiveFrom" type="date" required/></Field>
            <Field label="Effective to"><input name="effectiveTo" type="date"/></Field>
            <Field label="Wage basis"><select name="wageBasis"><option value="BASIC">Basic</option><option value="GROSS_EARNINGS">Gross earnings</option><option value="CTC">Monthly CTC</option></select></Field>
            <Field label="Calculation mode"><select name="calculationMode"><option value="RATE">Rates only</option><option value="FIXED">Fixed amounts</option><option value="RATE_PLUS_FIXED">Rate plus fixed</option><option value="MANUAL">Manual approved adjustment</option></select></Field>
            <Field label="Employee rate (%)"><input name="employeeRate" type="number" min="0" max="100" step="0.0001" defaultValue="0"/></Field>
            <Field label="Employer rate (%)"><input name="employerRate" type="number" min="0" max="100" step="0.0001" defaultValue="0"/></Field>
            <Field label="Employee fixed amount"><input name="employeeFixed" type="number" min="0" step="0.01" defaultValue="0"/></Field>
            <Field label="Employer fixed amount"><input name="employerFixed" type="number" min="0" step="0.01" defaultValue="0"/></Field>
            <Field label="Contribution wage cap"><input name="contributionWageCap" type="number" min="0" step="0.01"/></Field>
            <Field label="Eligibility wage floor"><input name="eligibilityWageFloor" type="number" min="0" step="0.01"/></Field>
            <Field label="Eligibility wage ceiling"><input name="eligibilityWageCeiling" type="number" min="0" step="0.01"/></Field>
            <button className="button" disabled={busy}>{busy ? 'Saving…' : editing ? 'Save new version' : 'Save policy version'}</button>
        </form>
        <section className="panel"><h2>Configured versions</h2>{policies.length ? policies.map(policy => <div className="payroll-run policy-row" key={policy.id}><div><strong>{policy.policyCode} · {policy.jurisdictionCode} · {policy.tierCode}</strong><small>{policy.ruleVersion} · {policy.effectiveFrom}{policy.effectiveTo ? ` to ${policy.effectiveTo}` : ' onward'} · {policy.calculationMode} · employee {policy.employeeRate}% / employer {policy.employerRate}% · {policy.wageBasis}</small><small>{policy.sourceReference}</small></div><span className="status-pill">{policy.active ? 'ACTIVE' : 'INACTIVE'}</span><button className="button secondary" onClick={() => edit(policy)}>Edit</button></div>) : <p className="muted">No statutory policies configured.</p>}</section>
    </>;
}

