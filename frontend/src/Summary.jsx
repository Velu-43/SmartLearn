import { useEffect, useState } from 'react';
import { api } from './api.js';

export default function Summary({ teacher, mine, version }) {
  const [rows, setRows] = useState([]);
  const [error, setError] = useState('');
  useEffect(() => {
    if (teacher) api('/instructor/dashboard').then(setRows).catch(e => setError(e.message));
  }, [teacher, version]);
  const percents = Object.values(mine);

  return (
    <section className="alert alert-success">
      <h2 className="h5">My dashboard</h2>
      {error && <p>{error}</p>}
      {teacher
        ? <>
            <p>Courses: {rows.length}</p>
            {rows.map(r => <div key={r.courseId}>{r.title}: {r.students} enrolled</div>)}
          </>
        : <p className="mb-0">Enrolled courses: {percents.length}. Courses with all lessons completed: {percents.filter(p => p === 100).length}.</p>}
    </section>
  );
}
