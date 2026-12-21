import { useEffect, useState } from 'react'
import { api } from './api.js'
import { money } from './money.js'

const SPLIT_TYPES = { EQUAL: 'Equally', EXACT: 'Exact amounts', PERCENTAGE: 'Percentages', SHARES: 'Shares' }

const today = () => new Date().toLocaleDateString('en-CA')

const emptyFilters = { search: '', from: '', to: '', memberId: '' }

const emptyForm = (members) => ({
  id: null,
  version: null,
  description: '',
  amount: '',
  expenseDate: today(),
  paidBy: members[0]?.userId,
  splitType: 'EQUAL',
  participants: Object.fromEntries(members.map((m) => [m.userId, ''])),
})

export default function Expenses({ groupId, members, onChange }) {
  const base = `/groups/${groupId}/expenses`
  const [result, setResult] = useState({ items: [], page: 0, totalPages: 0, totalItems: 0 })
  const [filters, setFilters] = useState(emptyFilters)
  const [query, setQuery] = useState({ ...emptyFilters, page: 0 })
  const [form, setForm] = useState(() => emptyForm(members))
  const [error, setError] = useState('')
  const [listError, setListError] = useState('')

  async function run(action) {
    setError('')
    try {
      await action()
    } catch (e) {
      setError(e.message)
    }
  }

  async function load() {
    setListError('')
    try {
      const params = new URLSearchParams(Object.entries(query).filter(([, value]) => value !== ''))
      const found = await api(`${base}?${params}`)
      if (found.items.length === 0 && query.page > 0) setQuery({ ...query, page: query.page - 1 })
      else setResult(found)
    } catch (e) {
      setListError(e.message)
    }
  }

  useEffect(() => { load() }, [groupId, query])

  const changeFilter = (field) => (e) => setFilters({ ...filters, [field]: e.target.value })

  function applyFilters(event) {
    event.preventDefault()
    setQuery({ ...filters, page: 0 })
  }

  function clearFilters() {
    setFilters(emptyFilters)
    setQuery({ ...emptyFilters, page: 0 })
  }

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
        version: form.version,
        participants: members
          .filter((m) => m.userId in form.participants)
          .map((m) => ({
            userId: m.userId,
            value: form.splitType === 'EQUAL' ? null : form.participants[m.userId] || null,
          })),
      }
      try {
        await api(form.id ? `${base}/${form.id}` : base, { method: form.id ? 'PUT' : 'POST', body })
      } catch (e) {
        if (e.status === 409) {
          await load()
          onChange()
        }
        throw e
      }
      setForm(emptyForm(members))
      await load()
      onChange()
    })
  }

  function edit(expense) {
    const stillMembers = expense.splits.filter((s) => members.some((m) => m.userId === s.userId))
    setForm({
      id: expense.id,
      version: expense.version,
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
      onChange()
    })
  }

  return (
    <>
      <section className="card">
        <h2>{form.id ? 'Edit expense' : 'Add expense'}</h2>
        <form onSubmit={submit}>
          <input className="wide" placeholder="Description" value={form.description} onChange={change('description')} required />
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
        <form onSubmit={applyFilters}>
          <input className="wide" placeholder="Search description" value={filters.search} onChange={changeFilter('search')} />
          <label>From <input type="date" value={filters.from} onChange={changeFilter('from')} /></label>
          <label>To <input type="date" value={filters.to} onChange={changeFilter('to')} /></label>
          <select aria-label="Member" value={filters.memberId} onChange={changeFilter('memberId')}>
            <option value="">All members</option>
            {members.map((m) => <option key={m.userId} value={m.userId}>{m.name}</option>)}
          </select>
          <button>Search</button>
          <button type="button" className="secondary" onClick={clearFilters}>Clear</button>
        </form>
        {listError && <p className="error">{listError}</p>}
        {result.items.length === 0 && <p className="muted">No expenses found.</p>}
        <ul className="list">
          {result.items.map((x) => (
            <li key={x.id}>
              <div>
                <strong>{x.description}</strong> {money(x.amount)}
                <div className="muted">{x.expenseDate}, paid by {x.paidByName}</div>
                <div className="muted">
                  {x.splits.map((s) => `${s.name} ${money(s.amount)}`).join(', ')}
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
        {result.totalPages > 1 && (
          <div className="pages">
            <button className="secondary" disabled={result.page === 0}
                    onClick={() => setQuery({ ...query, page: result.page - 1 })}>Previous</button>
            <span className="muted">Page {result.page + 1} of {result.totalPages} ({result.totalItems} expenses)</span>
            <button className="secondary" disabled={result.page + 1 >= result.totalPages}
                    onClick={() => setQuery({ ...query, page: result.page + 1 })}>Next</button>
          </div>
        )}
      </section>
    </>
  )
}
