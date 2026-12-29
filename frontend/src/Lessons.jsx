import { useEffect, useState } from 'react';
import { api } from './api.js';
import Quizzes from './Quizzes.jsx';

function Video({ url, title }) {
  const id = url.match(/(?:youtu\.be\/|youtube\.com\/watch\?v=)([\w-]{11})/)?.[1];
  return id
    ? <div className="ratio ratio-16x9"><iframe src={`https://www.youtube.com/embed/${id}`} title={title}
        referrerPolicy="strict-origin-when-cross-origin" allowFullScreen /></div>
    : <video className="w-100" src={url} controls />;
}

export default function Lessons({ course, teacher, onBack }) {
  const [list, setList] = useState([]);
  const [error, setError] = useState('');
  const load = () => api(`/courses/${course.id}/lessons`).then(setList).catch(e => setError(e.message));
  useEffect(() => { load(); }, [course.id]);

  async function run(action) {
    setError('');
    try { await action(); await load(); return true; }
    catch (e) { setError(e.message); return false; }
  }
  async function add(e) {
    e.preventDefault();
    const form = e.target;
    const body = Object.fromEntries(new FormData(form));
    if (await run(() => api(`/instructor/courses/${course.id}/lessons`, body))) form.reset();
  }
  const percent = list.length ? Math.floor(list.filter(l => l.completed).length * 100 / list.length) : 0;

  return (
    <>
      <button className="btn btn-link px-0" onClick={onBack}>Back to courses</button>
      <h2 className="h5">{course.title}</h2>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      {!teacher && <p>Progress: {percent}%<progress className="w-100" max="100" value={percent} /></p>}
      {teacher && <form onSubmit={add} className="mb-3">
        <input className="form-control mb-2" name="title" placeholder="Lesson title" required />
        <input className="form-control mb-2" name="videoUrl" type="url" placeholder="YouTube or MP4 link (https)" required />
        <input className="form-control mb-2" name="position" type="number" min="1" placeholder="Lesson number" required />
        <button className="btn btn-success">Add lesson</button>
      </form>}
      {list.length === 0 && <p>No lessons yet.</p>}
      {list.map(l => (
        <section key={l.id} className="mb-4">
          <h3 className="h6">{l.position}. {l.title}</h3>
          <Video url={l.videoUrl} title={l.title} />
          {teacher
            ? <button className="btn btn-sm btn-outline-danger mt-2"
                onClick={() => run(() => api(`/instructor/lessons/${l.id}`, null, 'DELETE'))}>Delete lesson</button>
            : <button className="btn btn-sm btn-success mt-2" disabled={l.completed}
                onClick={() => run(() => api(`/student/lessons/${l.id}/complete`, null, 'POST'))}>
                {l.completed ? 'Completed' : 'Mark as completed'}</button>}
        </section>
      ))}
      <Quizzes course={course} teacher={teacher} />
    </>
  );
}
