import { useState } from 'react'
import { api } from './api.js'

export default function AuthScreen({ onLogin }) {
  const [registering, setRegistering] = useState(false)
  const [error, setError] = useState('')

  async function submit(event) {
    event.preventDefault()
    setError('')
    const form = Object.fromEntries(new FormData(event.target))
    try {
      if (registering) await api('/auth/register', { method: 'POST', body: form })
      const { token } = await api('/auth/login', {
        method: 'POST',
        body: { email: form.email, password: form.password },
      })
      onLogin(token)
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <div className="card auth">
      <h1>{registering ? 'Register' : 'Log in'}</h1>
      <form onSubmit={submit}>
        {registering && <input name="name" placeholder="Name" required />}
        <input name="email" type="email" placeholder="Email" required />
        <input name="password" type="password" placeholder="Password" required />
        <button>{registering ? 'Register' : 'Log in'}</button>
      </form>
      {error && <p className="error">{error}</p>}
      <button className="secondary" onClick={() => { setRegistering(!registering); setError('') }}>
        {registering ? 'I already have an account' : 'Create an account'}
      </button>
    </div>
  )
}
