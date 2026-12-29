
import { useEffect, useState } from 'react';
import { api, getToken } from './api.js';

const API_BASE_URL = 'http://localhost:8080/api';

const currentDate = new Date();

const initialSalary = {
    basic: '',
    hra: '',
    conveyance: '',
    specialAllowance: '',
    pfPercentage: '',
    tdsPercentage: '',
};

function money(value) {
    return `₹${Number(value || 0).toLocaleString('en-IN', {
        minimumFractionDigits: 2,
        maximumFractionDigits: 2,
    })}`;
}

function numberValue(value) {
    return Number(value || 0);
}

function getEmployeeName(data) {
    if (!data) return '';
    return data.fullName ||
        data.employeeName ||
        [data.firstName, data.lastName].filter(Boolean).join(' ') ||
        data.username ||
        `Employee ${data.employeeId || ''}`;
}

function getErrorMessage(error) {
    return error?.message || 'Something went wrong. Please try again.';
}

export default function SalaryPage({ role, setNotice }) {
    const isAdmin =
        role === 'ROLE_ADMIN' ||
        role === 'ROLE_SUPERUSER' ||
        role === 'ADMIN' ||
        role === 'SUPERUSER';

    const [loading, setLoading] = useState(false);
    const [saving, setSaving] = useState(false);
    const [generating, setGenerating] = useState(false);
    const [downloadingId, setDownloadingId] = useState(null);

    const [employeeId, setEmployeeId] = useState('');
    const [employee, setEmployee] = useState(null);
    const [salary, setSalary] = useState(initialSalary);
    const [payrollRecords, setPayrollRecords] = useState([]);

    const [month, setMonth] = useState(String(currentDate.getMonth() + 1));
    const [year, setYear] = useState(String(currentDate.getFullYear()));
    const [workingDays, setWorkingDays] = useState('26');

    const [employeeSalary, setEmployeeSalary] = useState(null);
    const [employeePayroll, setEmployeePayroll] = useState([]);

    const [loaded, setLoaded] = useState(false);
    const [error, setError] = useState('');

    function notify(message) {
        if (typeof setNotice === 'function') {
            setNotice(message);
        }
    }

    function updateSalary(field, value) {
        setSalary(previous => ({
            ...previous,
            [field]: value,
        }));
    }

    function mapSalaryResponse(data) {
        if (!data) return initialSalary;

        return {
            basic: data.basic ?? '',
            hra: data.hra ?? '',
            conveyance: data.conveyance ?? '',
            specialAllowance: data.specialAllowance ?? '',
            pfPercentage: data.pfPercentage ?? '',
            tdsPercentage: data.tdsPercentage ?? '',
        };
    }

    async function loadAdminEmployee() {
        const id = employeeId.trim();

        if (!id) {
            setError('Please enter an employee ID.');
            return;
        }

        setLoading(true);
        setError('');
        setLoaded(false);
        setEmployee(null);
        setPayrollRecords([]);
        setSalary(initialSalary);

        try {
            const structure = await api(
                `/salary/admin/structure/${encodeURIComponent(id)}`
            );

            setEmployee({
                id: structure.employeeId ?? id,
                username: structure.username ?? '',
                name: getEmployeeName(structure),
                data: structure,
            });

            setSalary(mapSalaryResponse(structure));
            setLoaded(true);

            await loadAdminPayroll(id, year, month);
        } catch (err) {
            setError(getErrorMessage(err));
            notify(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    }

    async function loadAdminPayroll(
        id = employeeId,
        selectedYear = year,
        selectedMonth = month
    ) {
        if (!id) return;

        try {
            const result = await api(
                `/salary/admin/payroll/${selectedYear}/${selectedMonth}`
            );

            const records = Array.isArray(result)
                ? result
                : result?.content || result?.records || [];

            const filteredRecords = records.filter(record =>
                String(record.employeeId) === String(id)
            );

            setPayrollRecords(filteredRecords);
        } catch (err) {
            setPayrollRecords([]);
            console.error('Unable to load payroll history:', err);
        }
    }

    async function saveSalaryStructure(event) {
        event.preventDefault();

        if (!employee) {
            setError('Load an employee first.');
            return;
        }

        const payload = {
            basic: numberValue(salary.basic),
            hra: numberValue(salary.hra),
            conveyance: numberValue(salary.conveyance),
            specialAllowance: numberValue(salary.specialAllowance),
            pfPercentage: numberValue(salary.pfPercentage),
            tdsPercentage: numberValue(salary.tdsPercentage),
        };

        if (Object.values(payload).some(value => value < 0)) {
            setError('Salary values and percentages cannot be negative.');
            return;
        }

        setSaving(true);
        setError('');

        try {
            const result = await api(
                `/salary/admin/structure/${employee.id}`,
                {
                    method: 'PUT',
                    body: JSON.stringify(payload),
                }
            );

            setSalary(mapSalaryResponse(result || payload));
            notify('Salary structure saved successfully.');
        } catch (err) {
            setError(getErrorMessage(err));
            notify(getErrorMessage(err));
        } finally {
            setSaving(false);
        }
    }

    async function generatePayroll(event) {
        event.preventDefault();

        if (!employee) {
            setError('Load an employee first.');
            return;
        }

        if (
            !month ||
            !year ||
            !workingDays ||
            numberValue(workingDays) <= 0
        ) {
            setError('Enter a valid month, year and working days.');
            return;
        }

        setGenerating(true);
        setError('');

        try {
            await api(`/salary/admin/payroll/${employee.id}`, {
                method: 'POST',
                body: JSON.stringify({
                    month: Number(month),
                    year: Number(year),
                    workingDays: Number(workingDays),
                }),
            });

            notify('Payroll generated successfully.');

            await loadAdminPayroll(employee.id, year, month);
        } catch (err) {
            setError(getErrorMessage(err));
            notify(getErrorMessage(err));
        } finally {
            setGenerating(false);
        }
    }

    async function downloadPayslip(payrollId, admin = false) {
        if (!payrollId) {
            setError('Payroll record ID is missing.');
            return;
        }

        setDownloadingId(payrollId);
        setError('');

        try {
            const token = getToken();

            if (!token) {
                throw new Error('Your session has expired. Please log in again.');
            }

            const endpoint = admin
                ? `/salary/admin/employees/${employee.id}/payslips/${payrollId}`
                : `/salary/me/payslips/${payrollId}`;

            const response = await fetch(`${API_BASE_URL}${endpoint}`, {
                method: 'GET',
                headers: {
                    Authorization: `Bearer ${token}`,
                },
            });

            if (!response.ok) {
                let message = 'Unable to download payslip.';

                try {
                    const result = await response.json();
                    message = result.message || message;
                } catch {
                    // The server may return a non-JSON error.
                }

                throw new Error(message);
            }

            const blob = await response.blob();
            const url = window.URL.createObjectURL(blob);
            const link = document.createElement('a');

            link.href = url;
            link.download = `Payslip-${payrollId}.pdf`;

            document.body.appendChild(link);
            link.click();
            link.remove();

            window.URL.revokeObjectURL(url);
        } catch (err) {
            setError(getErrorMessage(err));
            notify(getErrorMessage(err));
        } finally {
            setDownloadingId(null);
        }
    }

    async function loadEmployeeData() {
        setLoading(true);
        setError('');

        try {
            const [structure, payroll] = await Promise.all([
                api('/salary/me/structure'),
                api('/salary/me/payroll'),
            ]);

            setEmployeeSalary(structure);
            setEmployeePayroll(
                Array.isArray(payroll)
                    ? payroll
                    : payroll?.content || payroll?.records || []
            );
        } catch (err) {
            setError(getErrorMessage(err));
        } finally {
            setLoading(false);
        }
    }

    useEffect(() => {
        if (!isAdmin) {
            loadEmployeeData();
        }
        // Load once when the page opens.
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, []);

    const grossSalary =
        numberValue(salary.basic) +
        numberValue(salary.hra) +
        numberValue(salary.conveyance) +
        numberValue(salary.specialAllowance);

    const estimatedPf =
        numberValue(salary.basic) *
        numberValue(salary.pfPercentage) / 100;

    const estimatedTds =
        grossSalary *
        numberValue(salary.tdsPercentage) / 100;

    const estimatedNet = grossSalary - estimatedPf - estimatedTds;

    function payrollMonth(record) {
        const recordMonth = Number(record.payrollMonth || record.month);
        const recordYear = record.payrollYear || record.year;

        if (!recordMonth || !recordYear) return '—';

        return new Date(Number(recordYear), recordMonth - 1)
            .toLocaleString('en-IN', {
                month: 'long',
                year: 'numeric',
            });
    }

    function payrollId(record) {
        return record.id ?? record.payrollId;
    }

    function renderPayrollTable(records, admin) {
        if (!records || records.length === 0) {
            return <p className="salary-muted">No payroll records found.</p>;
        }

        return (
            <div className="salary-table-wrapper">
                <table className="salary-table">
                    <thead>
                        <tr>
                            <th>Month</th>
                            <th>Working Days</th>
                            <th>Unpaid Leave</th>
                            <th>Gross Earnings</th>
                            <th>PF</th>
                            <th>TDS</th>
                            <th>Net Salary</th>
                            <th>Payslip</th>
                        </tr>
                    </thead>

                    <tbody>
                        {records.map(record => (
                            <tr key={payrollId(record)}>
                                <td>{payrollMonth(record)}</td>
                                <td>{record.workingDays ?? '—'}</td>
                                <td>{record.unpaidLeaveDays ?? 0}</td>
                                <td>{money(record.gross)}</td>
                                <td>{money(record.pfDeduction)}</td>
                                <td>{money(record.tdsDeduction)}</td>
                                <td className="salary-net">
                                    {money(record.netSalary)}
                                </td>
                                <td>
                                    <button
                                        type="button"
                                        className="salary-button salary-button-small"
                                        disabled={
                                            downloadingId === payrollId(record)
                                        }
                                        onClick={() =>
                                            downloadPayslip(
                                                payrollId(record),
                                                admin
                                            )
                                        }
                                    >
                                        {downloadingId === payrollId(record)
                                            ? 'Downloading...'
                                            : 'Download PDF'}
                                    </button>
                                </td>
                            </tr>
                        ))}
                    </tbody>
                </table>
            </div>
        );
    }

    return (
        <div className="salary-page">
            <style>{`
                .salary-page {
                    width: 100%;
                    color: #172033;
                }

                .salary-page * {
                    box-sizing: border-box;
                }

                .salary-heading {
                    margin-bottom: 26px;
                }

                .salary-heading h1 {
                    margin: 0 0 5px;
                    font-size: 29px;
                    font-weight: 750;
                    color: #172033;
                }

                .salary-heading p {
                    margin: 0;
                    color: #7b8496;
                    font-size: 16px;
                }

                .salary-card {
                    background: #fff;
                    border: 1px solid #e5e8ef;
                    border-radius: 14px;
                    padding: 24px;
                    margin-bottom: 24px;
                    box-shadow: 0 2px 8px rgba(20, 35, 65, 0.025);
                }

                .salary-card h2 {
                    font-size: 21px;
                    margin: 0 0 20px;
                    font-weight: 700;
                    color: #1d293d;
                }

                .salary-card h3 {
                    font-size: 17px;
                    margin: 22px 0 14px;
                    color: #25334a;
                }

                .salary-form-row {
                    display: flex;
                    gap: 14px;
                    align-items: end;
                }

                .salary-field {
                    display: flex;
                    flex-direction: column;
                    gap: 8px;
                    min-width: 0;
                    flex: 1;
                }

                .salary-field label {
                    color: #455168;
                    font-size: 13px;
                    font-weight: 650;
                }

                .salary-field input,
                .salary-field select {
                    width: 100%;
                    height: 48px;
                    padding: 0 14px;
                    border: 1px solid #dfe3eb;
                    border-radius: 9px;
                    outline: none;
                    background: #fff;
                    color: #172033;
                    font-size: 15px;
                }

                .salary-field input:focus,
                .salary-field select:focus {
                    border-color: #2864e8;
                    box-shadow: 0 0 0 3px rgba(40, 100, 232, 0.1);
                }

                .salary-button {
                    min-height: 46px;
                    border: 0;
                    border-radius: 9px;
                    padding: 0 20px;
                    background: #2864e8;
                    color: white;
                    font-weight: 650;
                    font-size: 14px;
                    cursor: pointer;
                    white-space: nowrap;
                }

                .salary-button:hover {
                    background: #1f52c4;
                }

                .salary-button:disabled {
                    opacity: 0.6;
                    cursor: not-allowed;
                }

                .salary-button-secondary {
                    background: #eaf0ff;
                    color: #2455c6;
                }

                .salary-button-secondary:hover {
                    background: #dce7ff;
                }

                .salary-button-small {
                    min-height: 36px;
                    padding: 0 12px;
                    font-size: 12px;
                }

                .salary-error {
                    background: #fff1f1;
                    border: 1px solid #ffd6d6;
                    color: #b42318;
                    border-radius: 9px;
                    padding: 12px 15px;
                    margin-bottom: 18px;
                    font-size: 14px;
                }

                .salary-employee-info {
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                    flex-wrap: wrap;
                    gap: 10px;
                    padding: 15px 17px;
                    border-radius: 10px;
                    background: #f5f7fc;
                    margin-bottom: 20px;
                }

                .salary-employee-info strong {
                    display: block;
                    font-size: 16px;
                    margin-bottom: 4px;
                }

                .salary-muted {
                    color: #7b8496;
                    margin: 0;
                    line-height: 1.6;
                }

                .salary-grid {
                    display: grid;
                    grid-template-columns: repeat(2, minmax(0, 1fr));
                    gap: 18px;
                }

                .salary-summary-grid {
                    display: grid;
                    grid-template-columns: repeat(3, minmax(0, 1fr));
                    gap: 14px;
                    margin-top: 22px;
                }

                .salary-summary {
                    border: 1px solid #e8ebf2;
                    background: #fafbfe;
                    padding: 17px;
                    border-radius: 11px;
                }

                .salary-summary span {
                    display: block;
                    font-size: 12px;
                    color: #788399;
                    margin-bottom: 8px;
                }

                .salary-summary strong {
                    font-size: 20px;
                    color: #1d293d;
                }

                .salary-summary.highlight {
                    background: #edf4ff;
                    border-color: #d9e7ff;
                }

                .salary-summary.highlight strong {
                    color: #2455c6;
                }

                .salary-divider {
                    border: 0;
                    border-top: 1px solid #edf0f5;
                    margin: 23px 0;
                }

                .salary-table-wrapper {
                    width: 100%;
                    overflow-x: auto;
                }

                .salary-table {
                    width: 100%;
                    border-collapse: collapse;
                    min-width: 850px;
                    font-size: 13px;
                }

                .salary-table th {
                    text-align: left;
                    background: #f6f8fc;
                    color: #59657a;
                    padding: 13px 12px;
                    font-weight: 700;
                    white-space: nowrap;
                }

                .salary-table td {
                    border-bottom: 1px solid #edf0f5;
                    padding: 14px 12px;
                    color: #354157;
                    white-space: nowrap;
                }

                .salary-table .salary-net {
                    font-weight: 750;
                    color: #167044;
                }

                .salary-actions {
                    display: flex;
                    justify-content: flex-end;
                    gap: 10px;
                    margin-top: 22px;
                }

                .salary-payroll-form {
                    display: grid;
                    grid-template-columns: repeat(3, minmax(0, 1fr)) auto;
                    gap: 14px;
                    align-items: end;
                }

                @media (max-width: 800px) {
                    .salary-grid,
                    .salary-summary-grid {
                        grid-template-columns: 1fr 1fr;
                    }

                    .salary-payroll-form {
                        grid-template-columns: 1fr 1fr;
                    }
                }

                @media (max-width: 560px) {
                    .salary-card {
                        padding: 17px;
                    }

                    .salary-form-row {
                        flex-direction: column;
                        align-items: stretch;
                    }

                    .salary-grid,
                    .salary-summary-grid,
                    .salary-payroll-form {
                        grid-template-columns: 1fr;
                    }

                    .salary-heading h1 {
                        font-size: 24px;
                    }

                    .salary-actions {
                        flex-direction: column;
                    }

                    .salary-actions button {
                        width: 100%;
                    }
                }
            `}</style>

            <div className="salary-heading">
                <h1>Salary &amp; Payroll</h1>
                <p>Manage salary structures, monthly payroll and payslips.</p>
            </div>

            {error && (
                <div className="salary-error">
                    {error}
                </div>
            )}

            {isAdmin ? (
                <>
                    <section className="salary-card">
                        <h2>Employee Salary Management</h2>

                        <form
                            className="salary-form-row"
                            onSubmit={event => {
                                event.preventDefault();
                                loadAdminEmployee();
                            }}
                        >
                            <div className="salary-field">
                                <input
                                    type="number"
                                    min="1"
                                    placeholder="Enter employee ID"
                                    value={employeeId}
                                    onChange={event =>
                                        setEmployeeId(event.target.value)
                                    }
                                />
                            </div>

                            <button
                                className="salary-button"
                                type="submit"
                                disabled={loading}
                            >
                                {loading ? 'Loading...' : 'Load Employee'}
                            </button>
                        </form>
                    </section>

                    {loaded && employee && (
                        <>
                            <section className="salary-card">
                                <h2>Salary Structure</h2>

                                <div className="salary-employee-info">
                                    <div>
                                        <strong>{employee.name}</strong>
                                        <span className="salary-muted">
                                            Employee ID: {employee.id}
                                            {employee.username
                                                ? ` • ${employee.username}`
                                                : ''}
                                        </span>
                                    </div>
                                </div>

                                <form onSubmit={saveSalaryStructure}>
                                    <h3>Earnings</h3>

                                    <div className="salary-grid">
                                        <div className="salary-field">
                                            <label>Basic Salary (₹)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                step="0.01"
                                                value={salary.basic}
                                                onChange={event =>
                                                    updateSalary(
                                                        'basic',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>

                                        <div className="salary-field">
                                            <label>HRA (₹)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                step="0.01"
                                                value={salary.hra}
                                                onChange={event =>
                                                    updateSalary(
                                                        'hra',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>

                                        <div className="salary-field">
                                            <label>Conveyance (₹)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                step="0.01"
                                                value={salary.conveyance}
                                                onChange={event =>
                                                    updateSalary(
                                                        'conveyance',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>

                                        <div className="salary-field">
                                            <label>Special Allowance (₹)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                step="0.01"
                                                value={salary.specialAllowance}
                                                onChange={event =>
                                                    updateSalary(
                                                        'specialAllowance',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>
                                    </div>

                                    <hr className="salary-divider" />

                                    <h3>Deduction Percentages</h3>

                                    <div className="salary-grid">
                                        <div className="salary-field">
                                            <label>PF Percentage (%)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                max="100"
                                                step="0.01"
                                                value={salary.pfPercentage}
                                                onChange={event =>
                                                    updateSalary(
                                                        'pfPercentage',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>

                                        <div className="salary-field">
                                            <label>TDS / Tax Percentage (%)</label>
                                            <input
                                                type="number"
                                                min="0"
                                                max="100"
                                                step="0.01"
                                                value={salary.tdsPercentage}
                                                onChange={event =>
                                                    updateSalary(
                                                        'tdsPercentage',
                                                        event.target.value
                                                    )
                                                }
                                                required
                                            />
                                        </div>
                                    </div>

                                    <div className="salary-summary-grid">
                                        <div className="salary-summary">
                                            <span>Gross Earnings</span>
                                            <strong>{money(grossSalary)}</strong>
                                        </div>

                                        <div className="salary-summary">
                                            <span>Estimated Deductions</span>
                                            <strong>
                                                {money(estimatedPf + estimatedTds)}
                                            </strong>
                                        </div>

                                        <div className="salary-summary highlight">
                                            <span>Estimated Net Salary</span>
                                            <strong>{money(estimatedNet)}</strong>
                                        </div>
                                    </div>

                                    <p className="salary-muted" style={{ marginTop: 12 }}>
                                        These are estimates before any unpaid-leave
                                        deduction. Final payroll calculations are
                                        performed by the backend.
                                    </p>

                                    <div className="salary-actions">
                                        <button
                                            type="submit"
                                            className="salary-button"
                                            disabled={saving}
                                        >
                                            {saving
                                                ? 'Saving...'
                                                : 'Save Salary Structure'}
                                        </button>
                                    </div>
                                </form>
                            </section>

                            <section className="salary-card">
                                <h2>Generate Monthly Payroll</h2>

                                <form
                                    className="salary-payroll-form"
                                    onSubmit={generatePayroll}
                                >
                                    <div className="salary-field">
                                        <label>Month</label>
                                        <select
                                            value={month}
                                            onChange={event =>
                                                setMonth(event.target.value)
                                            }
                                        >
                                            {Array.from(
                                                { length: 12 },
                                                (_, index) => index + 1
                                            ).map(value => (
                                                <option
                                                    key={value}
                                                    value={value}
                                                >
                                                    {new Date(2000, value - 1)
                                                        .toLocaleString('en-IN', {
                                                            month: 'long',
                                                        })}
                                                </option>
                                            ))}
                                        </select>
                                    </div>

                                    <div className="salary-field">
                                        <label>Year</label>
                                        <input
                                            type="number"
                                            min="2000"
                                            max="2100"
                                            value={year}
                                            onChange={event =>
                                                setYear(event.target.value)
                                            }
                                            required
                                        />
                                    </div>

                                    <div className="salary-field">
                                        <label>Working Days</label>
                                        <input
                                            type="number"
                                            min="1"
                                            max="31"
                                            value={workingDays}
                                            onChange={event =>
                                                setWorkingDays(event.target.value)
                                            }
                                            required
                                        />
                                    </div>

                                    <button
                                        type="submit"
                                        className="salary-button"
                                        disabled={generating}
                                    >
                                        {generating
                                            ? 'Generating...'
                                            : 'Generate Payroll'}
                                    </button>
                                </form>

                                <p className="salary-muted" style={{ marginTop: 15 }}>
                                    Unpaid leave deductions are calculated
                                    automatically using approved leave and
                                    attendance records.
                                </p>
                            </section>

                            <section className="salary-card">
                                <div
                                    style={{
                                        display: 'flex',
                                        justifyContent: 'space-between',
                                        alignItems: 'center',
                                        flexWrap: 'wrap',
                                        gap: 12,
                                    }}
                                >
                                    <h2 style={{ marginBottom: 0 }}>
                                        Payroll History
                                    </h2>

                                    <button
                                        type="button"
                                        className="salary-button salary-button-secondary"
                                        onClick={() =>
                                            loadAdminPayroll(employee.id, year, month)
                                        }
                                        disabled={loading}
                                    >
                                        Refresh History
                                    </button>
                                </div>

                                <div style={{ marginTop: 20 }}>
                                    {renderPayrollTable(payrollRecords, true)}
                                </div>
                            </section>
                        </>
                    )}
                </>
            ) : (
                <>
                    <section className="salary-card">
                        <h2>My Salary Structure</h2>

                        {loading ? (
                            <p className="salary-muted">
                                Loading salary details...
                            </p>
                        ) : employeeSalary ? (
                            <>
                                <div className="salary-employee-info">
                                    <div>
                                        <strong>
                                            {getEmployeeName(employeeSalary)}
                                        </strong>
                                        <span className="salary-muted">
                                            Employee ID: {
                                                employeeSalary.employeeId ?? '—'
                                            }
                                        </span>
                                    </div>
                                </div>

                                <div className="salary-grid">
                                    <div className="salary-summary">
                                        <span>Basic Salary</span>
                                        <strong>
                                            {money(employeeSalary.basic)}
                                        </strong>
                                    </div>

                                    <div className="salary-summary">
                                        <span>HRA</span>
                                        <strong>
                                            {money(employeeSalary.hra)}
                                        </strong>
                                    </div>

                                    <div className="salary-summary">
                                        <span>Conveyance</span>
                                        <strong>
                                            {money(employeeSalary.conveyance)}
                                        </strong>
                                    </div>

                                    <div className="salary-summary">
                                        <span>Special Allowance</span>
                                        <strong>
                                            {money(employeeSalary.specialAllowance)}
                                        </strong>
                                    </div>

                                    <div className="salary-summary">
                                        <span>PF Percentage</span>
                                        <strong>
                                            {employeeSalary.pfPercentage ?? 0}%
                                        </strong>
                                    </div>

                                    <div className="salary-summary">
                                        <span>TDS Percentage</span>
                                        <strong>
                                            {employeeSalary.tdsPercentage ?? 0}%
                                        </strong>
                                    </div>

                                    <div className="salary-summary highlight">
                                        <span>Gross Earnings</span>
                                        <strong>
                                            {money(employeeSalary.gross)}
                                        </strong>
                                    </div>
                                </div>
                            </>
                        ) : (
                            <p className="salary-muted">
                                No salary structure has been assigned yet.
                            </p>
                        )}
                    </section>

                    <section className="salary-card">
                        <h2>My Payroll History</h2>

                        {renderPayrollTable(employeePayroll, false)}
                    </section>
                </>
            )}
        </div>
    );
}
