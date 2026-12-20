import { useEffect, useState } from 'react'
import { api } from './api.js'

const SPLIT_TYPES = { EQUAL: 'Equally', EXACT: 'Exact amounts', PERCENTAGE: 'Percentages', SHARES: 'Shares' }

const today = () => new Date().toLocaleDateString('en-CA')

const emptyForm = (members) => ({
  id: null,
  description: '',
  amount: '',
  expenseDate: today(),
  paidBy: members[0]?.userId,
  splitType: 'EQUAL',
  participants: Object.fromEntries(members.map((m) => [m.userId, ''])),
})

export default function Expenses({ groupId, members }) {
  const base = `/groups/${groupId}/expenses`
  const [expenses, setExpenses] = useState([])
  const [form, setForm] = useState(() => emptyForm(members))
  const [error, setError] = useState('')

  async function run(action) {
    setError('')
    try {
      await action()
    } catch (e) {
      setError(e.message)
    }
  }

  const load = async () => setExpenses(await api(base))

  useEffect(() => { run(load) }, [groupId])

  const change = (field) => (e) => setForm({ ...form, [field]: e.target.value })

  function toggle(userId) {
    const participants = { ...form.participants }
    if (userId in participants) delete participants[userId]
    else participants[userId] = ''
    setForm({ ...form, participants })
  }

  function setValue(userId, value) {
    setForm({ ...form, participants: { ...form.participants, [userId]: value } })
  }

  function submit(event) {
    event.preventDefault()
    run(async () => {
      const body = {
        description: form.description,
        amount: form.amount,
        expenseDate: form.expenseDate,
        paidBy: Number(form.paidBy),
        splitType: form.splitType,
        participants: members
          .filter((m) => m.userId in form.participants)
          .map((m) => ({
            userId: m.userId,
            value: form.splitType === 'EQUAL' ? null : form.participants[m.userId] || null,
          })),
      }
      await api(form.id ? `${base}/${form.id}` : base, { method: form.id ? 'PUT' : 'POST', body })
      setForm(emptyForm(members))
      await load()
    })
  }

  function edit(expense) {
    const stillMembers = expense.splits.filter((s) => members.some((m) => m.userId === s.userId))
    setForm({
      id: expense.id,
      description: expense.description,
      amount: expense.amount,
      expenseDate: expense.expenseDate,
      paidBy: expense.paidById,
      splitType: expense.splitType,
      participants: Object.fromEntries(stillMembers.map((s) =>
        [s.userId, expense.splitType === 'EXACT' ? s.amount : s.shareValue ?? ''])),
    })
  }

  const remove = (expense) => {
    if (!window.confirm(`Delete "${expense.description}"?`)) return
    run(async () => {
      await api(`${base}/${expense.id}`, { method: 'DELETE' })
      if (form.id === expense.id) setForm(emptyForm(members))
      await load()
    })
  }

  return (
    <>
      <section className="card">
        <h2>{form.id ? 'Edit expense' : 'Add expense'}</h2>
        <form onSubmit={submit}>
          <input placeholder="Description" value={form.description} onChange={change('description')} required />
          <input type="number" step="0.01" min="0.01" placeholder="Amount" value={form.amount}
                 onChange={change('amount')} required />
          <input type="date" value={form.expenseDate} onChange={change('expenseDate')} required />
          <label>Paid by{' '}
            <select value={form.paidBy} onChange={change('paidBy')}>
              {members.map((m) => <option key={m.userId} value={m.userId}>{m.name}</option>)}
            </select>
          </label>
          <label>Split{' '}
            <select value={form.splitType} onChange={change('splitType')}>
              {Object.entries(SPLIT_TYPES).map(([value, text]) => <option key={value} value={value}>{text}</option>)}
            </select>
          </label>
          <ul className="list full">
            {members.map((m) => (
              <li key={m.userId}>
                <label>
                  <input type="checkbox" checked={m.userId in form.participants} onChange={() => toggle(m.userId)} /> {m.name}
                </label>
                {form.splitType !== 'EQUAL' && m.userId in form.participants && (
                  <input className="value" type="number" step="0.01" min="0.01" required
                         placeholder={{ EXACT: 'Amount', PERCENTAGE: '%', SHARES: 'Shares' }[form.splitType]}
                         value={form.participants[m.userId]} onChange={(e) => setValue(m.userId, e.target.value)} />
                )}
              </li>
            ))}
          </ul>
          <button>{form.id ? 'Save changes' : 'Add expense'}</button>
          {form.id && (
            <button type="button" className="secondary" onClick={() => setForm(emptyForm(members))}>Cancel</button>
          )}
        </form>
        {error && <p className="error">{error}</p>}
      </section>

      <section className="card">
        <h2>Expenses</h2>
        {expenses.length === 0 && <p className="muted">No expenses yet.</p>}
        <ul className="list">
          {expenses.map((x) => (
            <li key={x.id}>
              <div>
                <strong>{x.description}</strong> ₹{Number(x.amount).toFixed(2)}
                <div className="muted">{x.expenseDate}, paid by {x.paidByName}</div>
                <div className="muted">
                  {x.splits.map((s) => `${s.name} ₹${Number(s.amount).toFixed(2)}`).join(', ')}
                </div>
              </div>
              {x.canEdit && (
                <div>
                  <button className="secondary" onClick={() => edit(x)}>Edit</button>{' '}
                  <button className="danger" onClick={() => remove(x)}>Delete</button>
                </div>
              )}
            </li>
          ))}
        </ul>
      </section>
    </>
  )
}
