import {useEffect, useState} from 'react';
import {PageHeader, Notice, Loading} from '../../components/common/index.js';
import {api} from '../../services/api.js';

export function AuditPage() {
    const [result, setResult] = useState(null);
    const [error, setError] = useState('');
    useEffect(() => {
        api('/api/superuser/audit-logs?page=0&size=30').then(setResult).catch((e) => setError(e.message));
    }, []);
    return <><PageHeader eyebrow="Security and activity" title="Audit activity"
                         subtitle="Recent requests and account activity for system review."/>{error &&
        <Notice notice={{type: 'error', text: error}}/>}
        <section className="panel audit-panel">
            <div className="panel-heading">
                <div><p className="eyebrow">Latest requests</p><h2>Audit log</h2></div>
                <span className="count-badge">{result?.totalElements ?? 0} records</span></div>
            {!result ? <Loading compact/> : <div className="table-scroll">
                <table className="employee-table">
                    <thead>
                    <tr>
                        <th>Time</th>
                        <th>Action</th>
                        <th>User</th>
                        <th>Request</th>
                        <th>Status</th>
                        <th>Trace</th>
                    </tr>
                    </thead>
                    <tbody>{result.content.map((item, index) => <tr key={`${item.traceId}-${index}`}>
                        <td>{item.occurredAt ? new Date(item.occurredAt).toLocaleString() : '—'}</td>
                        <td><span className="role-tag">{item.action}</span></td>
                        <td>{item.username || 'ANONYMOUS'}<small className="cell-sub">{item.userRole || '—'}</small>
                        </td>
                        <td>{item.method} {item.endpoint}<small className="cell-sub">{item.durationMs} ms</small></td>
                        <td><span
                            className={item.status >= 400 ? 'status-code failed' : 'status-code'}>{item.status}</span>
                        </td>
                        <td className="trace-cell">{item.traceId}</td>
                    </tr>)}</tbody>
                </table>
            </div>}
        </section>
    </>;
}
