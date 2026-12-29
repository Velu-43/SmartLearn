import { useEffect, useState } from 'react';
import { api } from './api.js';

export default function Quizzes({ course, teacher }) {
  const [list, setList] = useState([]);
  const [message, setMessage] = useState('');
  const [cert, setCert] = useState(null);
  const load = () => api(`/courses/${course.id}/quizzes`).then(setList).catch(e => setMessage(e.message));
  useEffect(() => { load(); }, [course.id]);

  function send(path, toBody, done) {
    return async e => { 
      e.preventDefault();
      const form = e.target;
      setMessage('');
      try {
        const data = await api(path, toBody(Object.fromEntries(new FormData(form))));
        done(data, form);
      } catch (err) { setMessage(err.message); }
    };
  }
  const saved = (_, form) => { form.reset(); load(); setMessage('Saved'); };
  const field = (name, label, type = 'text') =>
    <input className="form-control mb-2" name={name} type={type} placeholder={label} aria-label={label} required />;

  async function certificate() {
    setMessage('');
    try { setCert(await api(`/student/courses/${course.id}/certificate`, null, 'POST')); }
    catch (e) { setMessage(e.message); }
  }

  return (
    <>
      <hr />
      <h2 className="h5">Quizzes</h2>
      {message && <div className="alert alert-info" role="status">{message}</div>}
      {teacher && <form onSubmit={send(`/instructor/courses/${course.id}/quizzes`, f => f, saved)} className="mb-3">
        {field('title', 'Quiz title')}{field('passScore', 'Pass mark (0 to 100)', 'number')}
        <button className="btn btn-success">Add quiz</button>
      </form>}
      {list.map(z => (
        <section key={z.id} className="mb-4">
          <h3 className="h6">{z.title} (pass mark {z.passScore}%)</h3>
          <form onSubmit={teacher ? undefined : send(`/student/quizzes/${z.id}/attempts`, f => ({ answers: f }),
              r => setMessage(`You scored ${r.score}%. ${r.passed ? 'Passed.' : 'Try again.'}`))}>
                       {z.questions.map((q, n) => (
              <fieldset key={q.id} className="mb-3" disabled={teacher}>
                <legend className="fs-6 fw-bold">{n + 1}. {q.text}</legend>
                {q.options.map((o, i) => <label key={i} className="d-block ms-3">
                  <input type="radio" name={q.id} value={'ABCD'[i]} required /> {'ABCD'[i]}. {o}</label>)}
              </fieldset>
            ))}
            {!teacher && z.questions.length > 0 && <button className="btn btn-sm btn-success">Submit answers</button>}
          </form>
          {teacher && <form onSubmit={send(`/instructor/quizzes/${z.id}/questions`, f => f, saved)}>
            {field('text', 'Question')}
            {[...'ABCD'].map(x => <div key={x}>{field('option' + x, 'Option ' + x)}</div>)}
            <select className="form-select mb-2" name="correctOption" aria-label="Correct option">
              {[...'ABCD'].map(x => <option key={x}>{x}</option>)}</select>
            <button className="btn btn-sm btn-outline-success">Add question</button>
          </form>}
        </section>
      ))}
      {!teacher && <button className="btn btn-outline-success" onClick={certificate}>Get certificate</button>}
      {cert && <div className="cert text-center p-4 mt-3">
        <h2 className="brand">Certificate of completion</h2>
        <p className="fs-4">{cert.student}</p>
        <p>has completed the course <strong>{cert.course}</strong> on SmartLearn.</p>
        <p className="mb-1">Issued on: {new Date(cert.issuedAt).toLocaleDateString('en-GB')}</p>
<p className="fw-bold border border-success rounded d-inline-block px-3 py-2">
  Certificate ID: {cert.code}
</p>
        <div className="d-print-none mt-3"><button className="btn btn-success" onClick={() => window.print()}>Print or save as PDF</button></div>
      </div>}
    </>
  );
}
