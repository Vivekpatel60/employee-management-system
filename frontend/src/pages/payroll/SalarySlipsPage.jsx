import {useEffect, useState} from 'react';
import {api, getToken} from '../../services/api.js';
import {PageHeader, Field, Notice} from '../../components/common/index.js';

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
        <section className="panel salary-filter"><Field label="Salary year"><select value={year} onChange={e => {setYear(e.target.value); load(e.target.value);}}>{Array.from({length: 8}, (_, i) => String(new Date().getFullYear() - i)).map(y => <option key={y}>{y}</option>)}</select></Field><span className="muted">{admin ? 'Employee payslip access is role protected.' : 'Only your own payslips are available here.'}</span></section>
        <section className="salary-slip-grid">{slips.length ? slips.map(slip => <article className="panel salary-slip-card" key={slip.id}>
            <div className="slip-card-top"><div><p className="eyebrow">{new Date(slip.year, slip.month - 1).toLocaleString(undefined, {month: 'long'})} {slip.year}</p><h2>{slip.payslipNumber}</h2></div><span className={`status-pill ${slip.paymentStatus === 'PAID' ? 'paid' : ''}`}>{slip.paymentStatus}</span></div>
            <div className="slip-amount"><small>Net salary</small><strong>₹{Number(slip.net).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div>
            <div className="slip-summary"><span>Gross ₹{Number(slip.gross).toLocaleString('en-IN')}</span><span>Deductions ₹{Number(slip.deductions).toLocaleString('en-IN')}</span><span>Payment {slip.paymentDate || 'Pending'}</span></div>
            <div className="slip-actions"><button className="button secondary" onClick={() => openSlip(slip.id)}>View breakdown</button><button className="button" disabled={busy} onClick={() => download(slip)}>Download PDF</button></div>
        </article>) : <div className="panel empty-state"><h2>No salary slips for {year}</h2><p className="muted">Finalized payslips will appear here after payroll is processed.</p></div>}</section>
        {selected && <div className="modal-backdrop" onClick={() => setSelected(null)}><section className="panel slip-detail" onClick={e => e.stopPropagation()}>
            <button className="modal-close" aria-label="Close" onClick={() => setSelected(null)}>×</button><p className="eyebrow">{selected.payslipNumber}</p><h2>{selected.employeeName}</h2><p className="muted">{new Date(selected.year, selected.month - 1).toLocaleString(undefined, {month: 'long'})} {selected.year} · Payment {selected.paymentStatus} · {selected.paymentDate}</p>
            <div className="salary-lines">{selected.lines?.map((line, index) => <div className="salary-line" key={`${line.code}-${index}`}><span>{line.name}<small>{line.category.replaceAll('_', ' ').toLowerCase()}</small></span><strong>₹{Number(line.amount).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div>)}</div>
            <div className="slip-totals"><div><span>Gross earnings</span><strong>₹{Number(selected.gross).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div><div><span>Total deductions</span><strong>₹{Number(selected.deductions).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div><div className="net-total"><span>Net salary</span><strong>₹{Number(selected.net).toLocaleString('en-IN', {minimumFractionDigits: 2})}</strong></div></div>
            <div className="slip-actions"><button className="button secondary" disabled={busy} onClick={() => download(selected, true)}>Print slip</button><button className="button" disabled={busy} onClick={() => download(selected)}>Download PDF</button></div>
        </section></div>}
    </>;
}
