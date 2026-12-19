import { useState } from 'react'
import AuthScreen from './AuthScreen.jsx'
import Groups from './Groups.jsx'
import GroupDetails from './GroupDetails.jsx'

export default function App() {
  const [token, setToken] = useState(localStorage.getItem('token'))
  const [groupId, setGroupId] = useState(null)

  function login(newToken) {
    localStorage.setItem('token', newToken)
    setToken(newToken)
  }

  function logout() {
    localStorage.removeItem('token')
    setGroupId(null)
    setToken(null)
  }

  if (!token) return <AuthScreen onLogin={login} />

  return (
    <>
      <header>
        <h1>Expense Splitter</h1>
        <button className="secondary" onClick={logout}>Log out</button>
      </header>
      {groupId
        ? <GroupDetails groupId={groupId} onBack={() => setGroupId(null)} />
        : <Groups onOpen={setGroupId} />}
    </>
  )
}
