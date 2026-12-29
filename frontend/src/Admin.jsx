import { useEffect, useState } from 'react';
import { api } from './api.js';

export default function Admin({ email }) {
  const [stats, setStats] = useState({});
  const [users, setUsers] = useState([]);
  const [categories, setCategories] = useState([]);
  const [error, setError] = useState('');

  const load = () => Promise.all([api('/admin/stats'), api('/admin/users'), api('/categories')])
    .then(([s, u, c]) => { setStats(s); setUsers(u); setCategories(c); })
    .catch(e => setError(e.message));
  useEffect(() => { load(); }, []);

  async function run(action) {
    setError('');
    try { await action(); } catch (e) { setError(e.message); }
    await load();
  }
  const change = (u, patch) => run(() => api(`/admin/users/${u.id}`, { role: u.role, enabled: u.enabled, ...patch }, 'PUT'));
  function addCategory(e) {
    e.preventDefault();
    const form = e.target;
    run(async () => { await api('/admin/categories', { name: form.name.value }); form.reset(); });
  }

  return (
    <>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <h2 className="h5">Overview</h2>
      <ul>{Object.entries(stats).map(([k, v]) => <li key={k}>Total {k}: {v}</li>)}</ul>
      <h2 className="h5">Users</h2>
      <div className="table-responsive"><table className="table align-middle">
        <thead><tr><th>User</th><th>Role</th><th>Active</th></tr></thead>
        <tbody>{users.map(u => <tr key={u.id}>
          <td>{u.name}<br /><small>{u.email}</small></td>
          <td><select className="form-select" aria-label="Role" value={u.role} disabled={u.email === email}
              onChange={e => change(u, { role: e.target.value })}>
            {['STUDENT', 'INSTRUCTOR', 'ADMIN'].map(r => <option key={r}>{r}</option>)}</select></td>
          <td><input type="checkbox" aria-label="Active" checked={u.enabled} disabled={u.email === email}
              onChange={e => change(u, { enabled: e.target.checked })} /></td>
        </tr>)}</tbody>
      </table></div>
      <h2 className="h5">Categories</h2>
      <form onSubmit={addCategory} className="d-flex gap-2 mb-2">
        <input className="form-control" name="name" placeholder="New category" maxLength="100" required />
        <button className="btn btn-success">Add</button>
      </form>
      {categories.map(c => <div key={c.id} className="d-flex justify-content-between border-bottom py-1">
        {c.name}
        <button className="btn btn-sm btn-outline-danger"
          onClick={() => run(() => api(`/admin/categories/${c.id}`, null, 'DELETE'))}>Delete</button>
      </div>)}
    </>
  );
}
