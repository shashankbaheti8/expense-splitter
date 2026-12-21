export async function api(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token')
  const response = await fetch('/api' + path, {
    method,
    headers: {
      ...(body && { 'Content-Type': 'application/json' }),
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: body && JSON.stringify(body),
  })

  const text = await response.text()
  let data = null
  try {
    data = text ? JSON.parse(text) : null
  } catch {
    // not JSON, for example when the backend is not running
  }

  if (!response.ok) {
    // an expired or invalid token sends the user back to the login screen
    if (response.status === 401 && token) {
      localStorage.removeItem('token')
      window.location.reload()
    }
    const details = Object.values(data?.errors ?? {}).join(', ')
    const error = new Error(details || data?.message || `Request failed (${response.status})`)
    error.status = response.status
    throw error
  }
  return data
}
