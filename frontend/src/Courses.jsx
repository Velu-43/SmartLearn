import { useEffect, useState } from 'react';
import { api } from './api.js';
import Summary from './Summary.jsx';
import Lessons from './Lessons.jsx';

export default function Courses({ user }) {
  const [list, setList] = useState([]);
  const [categories, setCategories] = useState([]);
  const [q, setQ] = useState('');
  const [cat, setCat] = useState('');
  const [editing, setEditing] = useState(null);
  const [error, setError] = useState('');
  const [version, setVersion] = useState(0);
  const [open, setOpen] = useState(null);
  const [mine, setMine] = useState({});
  const teacher = user.role === 'INSTRUCTOR';

  useEffect(() => { api('/categories').then(setCategories).catch(e => setError(e.message)); }, []);
  useEffect(() => {
    let latest = true;
    api('/courses?' + new URLSearchParams({ q, ...(cat && { categoryId: cat }) }))
      .then(data => latest && setList(data)).catch(e => latest && setError(e.message));
    return () => { latest = false; };
  }, [q, cat, version]);

  useEffect(() => {
    if (!teacher) api('/student/dashboard')
      .then(d => setMine(Object.fromEntries(d.map(p => [p.courseId, p.percent]))))
      .catch(e => setError(e.message));
  }, [teacher, version]);

  async function run(action) {
    setError('');
    try { await action(); setEditing(null); setVersion(v => v + 1); return true; }
    catch (e) { setError(e.message); return false; }
  }
  async function save(e) {
    e.preventDefault();
    const form = e.target;
    const body = Object.fromEntries(new FormData(form));
    const ok = await run(() => editing
      ? api(`/instructor/courses/${editing.id}`, body, 'PUT')
      : api('/instructor/courses', body));
    if (ok) form.reset();
  }
  const options = categories.map(c => <option key={c.id} value={c.id}>{c.name}</option>);

  if (open) return <Lessons course={open} teacher={teacher}
    onBack={() => { setOpen(null); setVersion(v => v + 1); }} />;

  return (
    <>
      <Summary teacher={teacher} mine={mine} version={version} />
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {teacher && (
        <form key={editing?.id ?? 'new'} onSubmit={save} className="mb-4">
          <h2 className="h5">{editing ? 'Edit course' : 'New course'}</h2>
          <input className="form-control mb-2" name="title" placeholder="Title" defaultValue={editing?.title} maxLength="200" required />
          <textarea className="form-control mb-2" name="description" placeholder="Description" defaultValue={editing?.description} />
          <select className="form-select mb-2" name="categoryId" defaultValue={editing?.categoryId ?? ''} key={categories.length} required>
            <option value="" disabled>Choose category</option>{options}
          </select>
          <button className="btn btn-success">Save course</button>
          {editing && <button type="button" className="btn btn-link" onClick={() => setEditing(null)}>Cancel</button>}
        </form>
      )}
      <div className="d-flex gap-2 mb-3">
        <input className="form-control" placeholder="Search by title" value={q} onChange={e => setQ(e.target.value)} />
        <select className="form-select" value={cat} onChange={e => setCat(e.target.value)}>
          <option value="">All categories</option>{options}
        </select>
      </div>
      {list.length === 0 && <p>No courses found.</p>}
      {list.map(c => (
        <article key={c.id} className="border-bottom py-3">
          <h3 className="h6 mb-1">{c.title}</h3>
          <small className="text-muted">{c.category}, taught by {c.instructor}</small>
          <p className="mb-1">{c.description}</p>
          {!teacher && (c.id in mine
            ? <button className="btn btn-sm btn-success" onClick={() => setOpen(c)}>Open lessons ({mine[c.id]}% done)</button>
            : <button className="btn btn-sm btn-outline-success"
                onClick={() => run(() => api(`/student/courses/${c.id}/enroll`, null, 'POST'))}>Enroll</button>)}
          {teacher && c.mine && <>
            <button className="btn btn-sm btn-success me-2" onClick={() => setOpen(c)}>Lessons</button>
            <button className="btn btn-sm btn-outline-success me-2" onClick={() => setEditing(c)}>Edit</button>
            <button className="btn btn-sm btn-outline-danger"
              onClick={() => run(() => api(`/instructor/courses/${c.id}`, null, 'DELETE'))}>Delete</button>
          </>}
        </article>
      ))}
    </>
  );
}
