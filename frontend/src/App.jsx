import { useEffect, useState } from 'react';
import { api } from './api.js';
import Courses from './Courses.jsx';
import Admin from './Admin.jsx';

export default function App() {
  const [user, setUser] = useState(null);
  const [signup, setSignup] = useState(false);
  const [error, setError] = useState('');

  useEffect(() => {
    if (sessionStorage.getItem('token')) api('/me').then(setUser).catch(() => sessionStorage.clear());
  }, []);

  async function submit(e) {
    e.preventDefault();
    setError('');
    try {
      const form = Object.fromEntries(new FormData(e.target));
      const data = await api(signup ? '/auth/register' : '/auth/login', form);
      sessionStorage.setItem('token', data.token);
      setUser(data.user);
    } catch (err) { setError(err.message); }
  }

  if (user) return (
    <main className="panel wide">
      <h1 className="brand">SmartLearn</h1>
      <p>Welcome, {user.name}. You are signed in as {user.role.toLowerCase()}.</p>
      <button className="btn btn-outline-secondary" onClick={() => { sessionStorage.clear(); setUser(null); }}>Log out</button>
      <hr />
      {user.role === 'ADMIN' ? <Admin email={user.email} /> : <Courses user={user} />}
    </main>
  );

  return (
    <main className="panel">
      <h1 className="brand">SmartLearn</h1>
      {error && <div className="alert alert-danger" role="alert">{error}</div>}
      <form onSubmit={submit}>
        {signup && <input className="form-control mb-2" name="name" placeholder="Full name" required />}
        <input className="form-control mb-2" name="email" type="email" placeholder="Email" required />
        <input className="form-control mb-2" name="password" type="password" placeholder="Password" minLength={signup ? 8 : 1} required />
        {signup && <select className="form-select mb-2" name="role">
          <option value="STUDENT">Student</option><option value="INSTRUCTOR">Instructor</option></select>}
        <button className="btn btn-success w-100">{signup ? 'Create account' : 'Log in'}</button>
      </form>
      <button className="btn btn-link px-0" onClick={() => { setSignup(!signup); setError(''); }}>
        {signup ? 'I already have an account' : 'Create a new account'}</button>
    </main>
  );
}
