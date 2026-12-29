import {useEffect, useMemo, useState} from 'react';
import {api} from './api.js';

const today = new Date();
const monthNames = Array.from({length: 12}, (_, index) =>
    new Date(2000, index, 1).toLocaleString(undefined, {month: 'long'}));

function dateKey(year, month, day) {
    return `${year}-${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`;
}

function defaultCalendar(year, month) {
    const count = new Date(year, month, 0).getDate();
    return Array.from({length: count}, (_, index) => {
        const date = new Date(year, month - 1, index + 1);
        const weekend = date.getDay() === 0 || date.getDay() === 6;
        return {date: dateKey(year, month, index + 1), workingDay: !weekend, description: weekend ? 'Weekend' : ''};
    });
}

function displayName(employee) {
    return [employee.firstName, employee.lastName].filter(Boolean).join(' ') || employee.username;
}

export default function AttendancePage({setNotice}) {
    const [year, setYear] = useState(String(today.getFullYear()));
    const [month, setMonth] = useState(String(today.getMonth() + 1));
    const [employees, setEmployees] = useState([]);
    const [employeeId, setEmployeeId] = useState('');
    const [calendar, setCalendar] = useState([]);
    const [records, setRecords] = useState([]);
    const [date, setDate] = useState(dateKey(today.getFullYear(), today.getMonth() + 1, today.getDate()));
    const [status, setStatus] = useState('PRESENT');
    const [remarks, setRemarks] = useState('');
    const [loading, setLoading] = useState(true);
    const [busy, setBusy] = useState(false);
    const [error, setError] = useState('');

    useEffect(() => {
        api('/api/employees?page=0&size=100&role=EMPLOYEE')
            .then(result => {
                const list = result?.content || [];
                setEmployees(list);
                if (list.length) setEmployeeId(String(list[0].id));
            })
            .catch(e => setError(e.message))
            .finally(() => setLoading(false));
    }, []);

    const reload = async () => {
        setError('');
        try {
            const [days, attendance] = await Promise.all([
                api(`/api/attendance/calendar/${year}/${month}`),
                api(`/api/attendance/admin/records/${year}/${month}`),
            ]);
            setCalendar(days?.length ? days.map(day => ({date: day.date, workingDay: day.workingDay, description: day.description || ''})) : defaultCalendar(Number(year), Number(month)));
            setRecords(attendance || []);
        } catch (e) {
            setError(e.message);
            setCalendar(defaultCalendar(Number(year), Number(month)));
        }
    };

    useEffect(() => { reload(); }, [year, month]);
    useEffect(() => { setDate(dateKey(Number(year), Number(month), 1)); }, [year, month]);

    const selectedRecords = useMemo(() => records.filter(record => String(record.employeeId) === employeeId), [records, employeeId]);
    const recordByDate = useMemo(() => new Map(selectedRecords.map(record => [record.attendanceDate, record])), [selectedRecords]);
    const selectedEmployee = employees.find(employee => String(employee.id) === employeeId);
    const selectedCalendarDay = calendar.find(day => day.date === date);

    const updateCalendar = (index, changes) => setCalendar(current => current.map((day, i) => i === index ? {...day, ...changes} : day));

    const saveCalendar = async () => {
        setBusy(true);
        setError('');
        try {
            await api(`/api/attendance/admin/calendar/${year}/${month}`, {method: 'PUT', body: {days: calendar}});
            setNotice({type: 'success', text: `Work calendar saved for ${monthNames[Number(month) - 1]} ${year}.`});
            await reload();
        } catch (e) { setError(e.message); }
        finally { setBusy(false); }
    };

    const markAttendance = async event => {
        event.preventDefault();
        if (!employeeId) return setError('Create an employee account before marking attendance.');
        setBusy(true);
        setError('');
        try {
            await api(`/api/attendance/admin/records/${employeeId}/${date}`, {method: 'PUT', body: {status, remarks}});
            setNotice({type: 'success', text: `Attendance saved for ${selectedEmployee ? displayName(selectedEmployee) : 'employee'} on ${date}.`});
            setRemarks('');
            await reload();
        } catch (e) { setError(e.message); }
        finally { setBusy(false); }
    };

    const workingDays = calendar.filter(day => day.workingDay).length;
    const markedDays = selectedRecords.length;

    return <>
        <PageHeader eyebrow="People operations" title="Attendance" subtitle="Set the work calendar, record daily attendance, and review each employee’s monthly attendance."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <section className="panel attendance-toolbar">
            <Field label="Year"><input type="number" min="2000" max="2200" value={year} onChange={event => setYear(event.target.value)}/></Field>
            <Field label="Month"><select value={month} onChange={event => setMonth(event.target.value)}>{monthNames.map((name, index) => <option key={name} value={index + 1}>{name}</option>)}</select></Field>
            <Field label="Employee"><select value={employeeId} onChange={event => setEmployeeId(event.target.value)}>{employees.map(employee => <option key={employee.id} value={employee.id}>{displayName(employee)} · {employee.username}</option>)}</select></Field>
            <div className="attendance-counts"><span><strong>{workingDays}</strong> work days</span><span><strong>{markedDays}</strong> records</span></div>
        </section>
        <div className="attendance-layout">
            <section className="panel">
                <div className="panel-heading"><div><p className="eyebrow">Daily records</p><h2>{selectedEmployee ? displayName(selectedEmployee) : 'Select an employee'}</h2></div></div>
                {loading ? <Loading compact/> : employees.length === 0 ? <p className="muted">No employee accounts found. Add employees in the directory first.</p> : <>
                    <form className="attendance-mark-form" onSubmit={markAttendance}>
                        <Field label="Date"><input type="date" value={date} onChange={event => setDate(event.target.value)} required/></Field>
                        <Field label="Status"><select value={status} onChange={event => setStatus(event.target.value)}><option value="PRESENT">Present</option><option value="ABSENT">Absent</option><option value="HALF_DAY">Half day</option></select></Field>
                        <Field label="Remarks"><input value={remarks} maxLength="500" onChange={event => setRemarks(event.target.value)} placeholder="Optional note"/></Field>
                        <button className="button" disabled={busy || !selectedCalendarDay?.workingDay}>{busy ? 'Saving…' : 'Save attendance'}</button>
                    </form>
                    {selectedCalendarDay && !selectedCalendarDay.workingDay && <p className="muted small-text">This date is configured as a non-working day. Update the company calendar to mark attendance.</p>}
                    <div className="table-scroll"><table><thead><tr><th>Date</th><th>Day</th><th>Status</th><th>Remarks</th><th>Marked by</th></tr></thead><tbody>
                        {calendar.map(day => {const record = recordByDate.get(day.date); return <tr key={day.date}><td>{day.date}</td><td>{day.workingDay ? 'Working day' : (day.description || 'Non-working')}</td><td>{record ? <span className={`status-pill ${record.status === 'PRESENT' ? 'paid' : ''}`}>{record.status.replace('_', ' ')}</span> : <span className="muted">—</span>}</td><td>{record?.remarks || '—'}</td><td>{record?.markedBy || '—'}</td></tr>;})}
                    </tbody></table></div>
                </>}
            </section>
            <section className="panel attendance-calendar-panel">
                <div className="panel-heading"><div><p className="eyebrow">Company schedule</p><h2>{monthNames[Number(month) - 1]} {year}</h2></div><button className="button" disabled={busy || loading} onClick={saveCalendar}>Save work calendar</button></div>
                <p className="muted">Weekends default to non-working days. Adjust public holidays or working Saturdays before payroll is calculated.</p>
                <div className="calendar-day-list">{calendar.map((day, index) => <label className="calendar-day" key={day.date}><span>{day.date.slice(-2)}</span><input type="checkbox" checked={day.workingDay} onChange={event => updateCalendar(index, {workingDay: event.target.checked})}/><input aria-label={`Description for ${day.date}`} value={day.description} maxLength="255" placeholder={day.workingDay ? 'Working day' : 'Weekend / holiday'} onChange={event => updateCalendar(index, {description: event.target.value})}/></label>)}</div>
            </section>
        </div>
    </>;
}

function Field({label, children}) { return <label className="field">{label}{children}</label>; }
function PageHeader({eyebrow, title, subtitle}) { return <header className="page-header"><div><p className="eyebrow">{eyebrow}</p><h1>{title}</h1><p className="page-subtitle">{subtitle}</p></div></header>; }
function Notice({notice}) { return <div className={`notice ${notice.type === 'error' ? 'error' : ''}`} role="status">{notice.text}</div>; }
function Loading({compact = false}) { return <div className={`loading ${compact ? 'compact-loading' : ''}`}><span className="spinner"/>Loading…</div>; }
