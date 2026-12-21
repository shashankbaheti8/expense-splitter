import { useEffect, useState } from 'react'
import { api } from './api.js'
import { money } from './money.js'

const emptyPayment = (others) => ({
  direction: 'PAID',
  otherId: others[0]?.userId ?? '',
  amount: '',
  requestId: crypto.randomUUID(),
})

export default function Balances({ groupId, members, me, refresh }) {
  const base = `/groups/${groupId}`
  const others = members.filter((m) => m.userId !== me.id)
  const [balances, setBalances] = useState([])
  const [suggested, setSuggested] = useState([])
  const [payments, setPayments] = useState([])
  const [form, setForm] = useState(() => emptyPayment(others))
  const [error, setError] = useState('')

  async function run(action) {
    setError('')
    try {
      await action()
    } catch (e) {
      setError(e.message)
    }
  }

  async function load() {
    const [newBalances, newSuggested, newPayments] = await Promise.all([
      api(`${base}/balances`),
      api(`${base}/balances/suggested-payments`),
      api(`${base}/settlements`),
    ])
    setBalances(newBalances)
    setSuggested(newSuggested.map((s) => ({ ...s, requestId: crypto.randomUUID() })))
    setPayments(newPayments)
  }

  useEffect(() => { run(load) }, [groupId, refresh])

  const change = (field) => (e) =>
    setForm({ ...form, [field]: e.target.value, requestId: crypto.randomUUID() })

  const record = (requestId, paidBy, paidTo, amount) =>
    api(`${base}/settlements`, { method: 'POST', body: { requestId, paidBy, paidTo, amount } })

  function submit(event) {
    event.preventDefault()
    run(async () => {
      const other = Number(form.otherId)
      const [paidBy, paidTo] = form.direction === 'PAID' ? [me.id, other] : [other, me.id]
      await record(form.requestId, paidBy, paidTo, form.amount)
      setForm(emptyPayment(others))
      await load()
    })
  }

  const markAsPaid = (s) => run(async () => {
    await record(s.requestId, s.fromId, s.toId, s.amount)
    await load()
  })

  function remove(payment) {
    if (!window.confirm(`Delete the payment of ${money(payment.amount)}?`)) return
    run(async () => {
      await api(`${base}/settlements/${payment.id}`, { method: 'DELETE' })
      await load()
    })
  }

  return (
    <>
      <section className="card">
        <h2>Balances</h2>
        <ul className="list">
          {balances.map((b) => (
            <li key={b.userId}>
              <span>{b.name}</span>
              <span className={b.balance > 0 ? 'positive' : b.balance < 0 ? 'negative' : 'muted'}>
                {b.balance > 0 ? `gets back ${money(b.balance)}` : b.balance < 0 ? `owes ${money(-b.balance)}` : 'settled'}
              </span>
            </li>
          ))}
        </ul>
        <h3>Suggested payments</h3>
        {suggested.length === 0 && <p className="muted">Everyone is settled up.</p>}
        <ul className="list">
          {suggested.map((s) => (
            <li key={s.requestId}>
              <span>{s.fromName} pays {s.toName} {money(s.amount)}</span>
              {(s.fromId === me.id || s.toId === me.id) && (
                <button className="secondary" onClick={() => markAsPaid(s)}>Mark as paid</button>
              )}
            </li>
          ))}
        </ul>
      </section>

      <section className="card">
        <h2>Payments</h2>
        {others.length > 0 && (
          <form onSubmit={submit}>
            <select aria-label="Direction" value={form.direction} onChange={change('direction')}>
              <option value="PAID">I paid</option>
              <option value="RECEIVED">I received from</option>
            </select>
            <select aria-label="Person" value={form.otherId} onChange={change('otherId')}>
              {others.map((m) => <option key={m.userId} value={m.userId}>{m.name}</option>)}
            </select>
            <input type="number" step="0.01" min="0.01" placeholder="Amount" value={form.amount}
                   onChange={change('amount')} required />
            <button>Record payment</button>
          </form>
        )}
        {error && <p className="error">{error}</p>}
        {payments.length === 0 && <p className="muted">No payments yet.</p>}
        <ul className="list">
          {payments.map((p) => (
            <li key={p.id}>
              <div>
                {p.paidByName} paid {p.paidToName} {money(p.amount)}
                <div className="muted">{new Date(p.createdAt).toLocaleDateString()}</div>
              </div>
              {p.canDelete && <button className="danger" onClick={() => remove(p)}>Delete</button>}
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}
