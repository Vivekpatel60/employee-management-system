import {useEffect, useState} from 'react';
import {PageHeader, Notice, Loading} from '../../components/common/index.js';
import {api} from '../../services/api.js';
import {CreateEmployee} from './CreateEmployee.jsx';
import {EmployeeRow} from './EmployeeRow.jsx';

export function EmployeeDirectory({user, role, roleFilter, setNotice}) {
    const [keyword, setKeyword] = useState('');
    const [draft, setDraft] = useState('');
    const [page, setPage] = useState(0);
    const [result, setResult] = useState(null);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [reload, setReload] = useState(0);
    const load = async () => {
        setLoading(true);
        setError('');
        try {
            const query = new URLSearchParams({page, size: 10, sortBy: 'id', sortDirection: 'desc'});
            if (keyword) query.set('keyword', keyword);
            if (roleFilter) query.set('role', roleFilter);
            const nextResult = await api(`/api/employees?${query}`);
            if (page > 0 && page >= nextResult.totalPages) {
                setPage(Math.max(0, nextResult.totalPages - 1));
                return;
            }
            setResult(nextResult);
        } catch (e) {
            setError(e.message);
        } finally {
            setLoading(false);
        }
    };
    useEffect(() => {
        load();
    }, [page, keyword, reload]);
    const search = (event) => {
        event.preventDefault();
        setPage(0);
        setKeyword(draft.trim());
    };
    return <>
        <PageHeader eyebrow="People" title={roleFilter === 'EMPLOYEE' ? 'Employee directory' : 'People directory'}
                    subtitle="Search and manage account details, status, and access."/>
        {error && <Notice notice={{type: 'error', text: error}}/>}
        <div className="directory-layout"><CreateEmployee role={role} onCreated={() => {
            setNotice({type: 'success', text: 'Employee account created.'});
            setReload((value) => value + 1);
        }} onError={(text) => setNotice({type: 'error', text})}/>
            <section className="panel directory-panel">
                <div className="panel-heading">
                    <div><p className="eyebrow">Directory</p>
                        <h2>{roleFilter === 'EMPLOYEE' ? 'Employees' : 'People and accounts'}</h2></div>
                    <span className="count-badge">{result?.totalElements ?? 0} records</span></div>
                <form className="search-row" onSubmit={search}><label className="sr-only" htmlFor="employee-search">Search
                    employees</label><span className="search-icon">⌕</span><input id="employee-search" value={draft}
                                                                                  onChange={(event) => setDraft(event.target.value)}
                                                                                  placeholder="Search name, username, email, or phone"/>
                    <button className="button" type="submit">Search</button>
                </form>
                {loading ? <Loading compact/> : result?.content?.length ? <div className="table-scroll">
                    <table className="employee-table">
                        <thead>
                        <tr>
                            <th>Employee</th>
                            <th>Contact</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>{result.content.map((employee) => <EmployeeRow key={employee.id} employee={employee}
                                                                              role={role} username={user.username}
                                                                              onChanged={() => {
                                                                                  setNotice({
                                                                                      type: 'success',
                                                                                      text: 'Employee details updated.'
                                                                                  });
                                                                                  setReload((value) => value + 1);
                                                                              }} onDeleted={() => {
                            setNotice({type: 'success', text: 'Account deleted.'});
                            setReload((value) => value + 1);
                        }} onError={(text) => setNotice({type: 'error', text})}/>)}</tbody>
                    </table>
                </div> : <div className="empty-state">
                    <div className="empty-symbol">⌕</div>
                    <h3>No employees found</h3><p>Try a different search or create an account.</p></div>}
                {result?.totalPages > 1 && <div className="pagination">
                    <button className="button ghost" disabled={result.first}
                            onClick={() => setPage((value) => Math.max(0, value - 1))}>← Previous
                    </button>
                    <span>Page {result.page + 1} of {result.totalPages}</span>
                    <button className="button ghost" disabled={result.last}
                            onClick={() => setPage((value) => value + 1)}>Next →
                    </button>
                </div>}
            </section>
        </div>
    </>;
}
