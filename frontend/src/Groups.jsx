import { useEffect, useState } from 'react'
import { api } from './api.js'
import { signedMoney } from './money.js'

export default function Groups({ onOpen }) {
  const [me, setMe] = useState(null)
  const [groups, setGroups] = useState([])
  const [overall, setOverall] = useState(null)
  const [error, setError] = useState('')

  async function load() {
    try {
      setMe(await api('/users/me'))
      setGroups(await api('/groups'))
      setOverall(await api('/users/me/balance'))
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

  const balanceOf = (groupId) => overall?.groups.find((g) => g.groupId === groupId)?.balance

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
      {overall && <p>Your total balance: <strong>{signedMoney(overall.total)}</strong></p>}
      {groups.length === 0 && <p className="muted">No groups yet. Create your first one below.</p>}
      <ul className="list">
        {groups.map((g) => (
          <li key={g.id}>
            <span>{g.name}<span className="badge">{g.myRole}</span>
              {balanceOf(g.id) !== undefined && <span className="muted"> {signedMoney(balanceOf(g.id))}</span>}
            </span>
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
