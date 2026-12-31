import {useEffect, useRef, useState} from 'react';
import {api} from '../../services/api.js';
import {PageHeader, Field, Notice} from '../../components/common/index.js';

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
