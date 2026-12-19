import { useEffect, useState } from 'react'
import { api } from './api.js'

export default function Groups({ onOpen }) {
  const [me, setMe] = useState(null)
  const [groups, setGroups] = useState([])
  const [error, setError] = useState('')

  async function load() {
    try {
      setMe(await api('/users/me'))
      setGroups(await api('/groups'))
    } catch (e) {
      setError(e.message)
    }
  }

  useEffect(() => { load() }, [])

  async function submit(event, path, method) {
    event.preventDefault()
    const form = event.target
    setError('')
    try {
      await api(path, { method, body: Object.fromEntries(new FormData(form)) })
      form.reset()
      await load()
    } catch (e) {
      setError(e.message)
    }
  }

  return (
    <>
      <section className="card">
        <h2>Profile</h2>
        {me && <div><strong>{me.name}</strong> <span className="muted">{me.email}</span></div>}
      <form onSubmit={(e) => submit(e, '/users/me', 'PUT')}>
        <input name="name" placeholder="New display name" required />
        <button>Update name</button>
      </form>
      </section>

      <section className="card">
      <h2>Your groups</h2>
      {groups.length === 0 && <p className="muted">No groups yet. Create your first one below.</p>}
      <ul className="list">
        {groups.map((g) => (
          <li key={g.id}>
            <span>{g.name}<span className="badge">{g.myRole}</span></span>
            <button className="secondary" onClick={() => onOpen(g.id)}>Open</button>
          </li>
        ))}
      </ul>
      <form onSubmit={(e) => submit(e, '/groups', 'POST')}>
        <input name="name" placeholder="New group name" required />
        <button>Create group</button>
      </form>
      </section>
      {error && <p className="error">{error}</p>}
    </>
  )
}
