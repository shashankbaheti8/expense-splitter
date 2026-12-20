import { useEffect, useState } from 'react'
import { api } from './api.js'
import Expenses from './Expenses.jsx'

export default function GroupDetails({ groupId, onBack }) {
  const [group, setGroup] = useState(null)
  const [error, setError] = useState('')

  async function run(action) {
    setError('')
    try {
      await action()
    } catch (e) {
      setError(e.message)
    }
  }

  const load = () => run(async () => setGroup(await api(`/groups/${groupId}`)))

  useEffect(() => { load() }, [groupId])

  function submit(event, path, method) {
    event.preventDefault()
    const form = event.target
    run(async () => {
      setGroup(await api(path, { method, body: Object.fromEntries(new FormData(form)) }))
      form.reset()
    })
  }

  const remove = (userId) => run(async () => {
    await api(`/groups/${groupId}/members/${userId}`, { method: 'DELETE' })
    // if you removed yourself, the group is no longer visible to you
    const stillVisible = await api(`/groups/${groupId}`).catch(() => null)
    if (stillVisible) setGroup(stillVisible)
    else onBack()
  })

  const archive = () => run(async () => {
    await api(`/groups/${groupId}/archive`, { method: 'POST' })
    onBack()
  })

  return (
    <>
      <button className="secondary" onClick={onBack}>Back</button>
      {group && (
        <>
          <section className="card" style={{ marginTop: '1rem' }}>
          <h2>{group.name}</h2>
          <ul className="list">
            {group.members.map((m) => (
              <li key={m.userId}>
                <div>
                  {m.name}<span className="badge">{m.role}</span>
                  <div className="muted">{m.email}</div>
                </div>
                <button className="danger" onClick={() => remove(m.userId)}>Remove</button>
              </li>
            ))}
          </ul>
          <form onSubmit={(e) => submit(e, `/groups/${groupId}/members`, 'POST')}>
            <input name="email" type="email" placeholder="Member's email" required />
            <button>Add member</button>
          </form>
          </section>

          <Expenses key={group.members.map((m) => m.userId).join()} groupId={groupId} members={group.members} />

          <section className="card">
          <h2>Group settings</h2>
          <form onSubmit={(e) => submit(e, `/groups/${groupId}`, 'PUT')}>
            <input name="name" placeholder="New group name" required />
            <button>Rename</button>
          </form>
          <p><button className="danger" onClick={archive}>Archive group</button></p>
          </section>
        </>
      )}
      {error && <p className="error">{error}</p>}
    </>
  )
}
