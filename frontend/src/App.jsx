import { useEffect, useState } from 'react'

const TOKEN_KEY = 'banking-token'
const USER_KEY = 'banking-user'

async function request(path, { token, method = 'GET', body, adminKey } = {}) {
  const headers = { 'Content-Type': 'application/json' }
  if (token) headers.Authorization = `Bearer ${token}`
  if (adminKey) headers['X-Admin-Signup-Key'] = adminKey
  const response = await fetch(`/api${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
  })
  const text = await response.text()
  let data = null
  try { data = text ? JSON.parse(text) : null } catch { data = text }
  if (!response.ok) throw new Error(data?.message || data?.error || `Request failed (${response.status})`)
  return data
}

function Field({ label, ...props }) {
  return <label className="field"><span>{label}</span><input {...props} /></label>
}

function Auth({ onLogin }) {
  const [role, setRole] = useState('USER')
  const [mode, setMode] = useState('login')
  const [form, setForm] = useState({ name: '', email: '', password: '', adminKey: '' })
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const change = (key) => (event) => setForm({ ...form, [key]: event.target.value })

  async function submit(event) {
    event.preventDefault()
    setError('')
    setBusy(true)
    const admin = role === 'ADMIN'
    const path = mode === 'signup'
      ? admin ? '/auth/admin/signup' : '/auth/register'
      : admin ? '/auth/admin/login' : '/auth/login'
    try {
      const result = await request(path, {
        method: 'POST',
        body: mode === 'signup'
          ? { name: form.name, email: form.email, password: form.password }
          : { email: form.email, password: form.password },
        adminKey: mode === 'signup' && admin ? form.adminKey : undefined,
      })
      onLogin(result)
    } catch (err) {
      setError(err.message)
    } finally {
      setBusy(false)
    }
  }

  return <main className="auth-wrap"><section className="auth-card">
    <div className="logo">B</div>
    <p className="overline">BANKING SYSTEM</p>
    <h1>Welcome</h1>
    <p className="subtle">Sign in to manage your banking account.</p>
    <div className="switch-row"><button className={role === 'USER' ? 'chosen' : ''} onClick={() => setRole('USER')}>Customer</button><button className={role === 'ADMIN' ? 'chosen' : ''} onClick={() => setRole('ADMIN')}>Admin</button></div>
    <div className="mode-row"><button className={mode === 'login' ? 'chosen' : ''} onClick={() => setMode('login')}>Sign in</button><button className={mode === 'signup' ? 'chosen' : ''} onClick={() => setMode('signup')}>Create account</button></div>
    <form onSubmit={submit} className="stack">
      {mode === 'signup' && <Field label="Full name" value={form.name} onChange={change('name')} required />}
      <Field label="Email" type="email" value={form.email} onChange={change('email')} required />
      <Field label="Password" type="password" minLength="8" value={form.password} onChange={change('password')} required />
      {mode === 'signup' && role === 'ADMIN' && <Field label="Admin signup key" type="password" value={form.adminKey} onChange={change('adminKey')} required />}
      {error && <div className="message error">{error}</div>}
      <button className="primary wide" disabled={busy}>{busy ? 'Please wait…' : mode === 'login' ? 'Sign in' : 'Create account'}</button>
    </form>
    {mode === 'signup' && role === 'USER' && <p className="hint">New customers receive a savings account with $1,000.00.</p>}
  </section></main>
}

export default function App() {
  const [token, setToken] = useState(() => localStorage.getItem(TOKEN_KEY) || '')
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem(USER_KEY) || 'null') } catch { return null }
  })
  const [accounts, setAccounts] = useState([])
  const [selectedId, setSelectedId] = useState('')
  const [transactions, setTransactions] = useState([])
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const [busy, setBusy] = useState(false)
  const [copiedId, setCopiedId] = useState('')
  const isAdmin = user?.role === 'ADMIN'
  const selected = accounts.find((account) => String(account.id) === String(selectedId)) || accounts[0]

  function login(result) {
    const identity = { name: result.name, email: result.email, role: result.role }
    localStorage.setItem(TOKEN_KEY, result.token)
    localStorage.setItem(USER_KEY, JSON.stringify(identity))
    setToken(result.token)
    setUser(identity)
    setMessage('Signed in successfully.')
  }

  async function copyAccountId(id) {
    try {
      await navigator.clipboard.writeText(String(id))
      setCopiedId(String(id))
      window.setTimeout(() => setCopiedId(''), 1600)
    } catch {
      setError('Could not copy the account ID. Please copy it manually.')
    }
  }

  function logout() {
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
    setToken('')
    setUser(null)
    setAccounts([])
    setTransactions([])
  }

  async function refreshAccounts() {
    if (!token || isAdmin) return
    try {
      const rows = await request('/accounts', { token })
      setAccounts(rows)
      setSelectedId((current) => rows.some((item) => String(item.id) === String(current)) ? current : String(rows[0]?.id || ''))
    } catch (err) { setError(err.message) }
  }

  async function refreshTransactions(id = selected?.id) {
    if (!token || !id || isAdmin) return
    try {
      const page = await request(`/accounts/${id}/transactions?page=0&size=10`, { token })
      setTransactions(page.content || [])
    } catch (err) { setError(err.message) }
  }

  useEffect(() => { refreshAccounts() }, [token, user?.role])
  useEffect(() => { refreshTransactions() }, [token, user?.role, selectedId, accounts.length])

  async function run(action, success) {
    setError('')
    setMessage('')
    setBusy(true)
    try {
      await action()
      setMessage(success)
      await refreshAccounts()
      await refreshTransactions()
    } catch (err) { setError(err.message) }
    finally { setBusy(false) }
  }

  if (!token || !user) return <Auth onLogin={login} />

  return <div className="layout">
    <aside className="sidebar"><div className="brand"><span className="logo mini">B</span> Banking System</div><p className="side-heading">MENU</p><div className="nav-item active">▦ <span>{isAdmin ? 'Admin top-up' : 'My accounts'}</span></div><div className="profile"><div className="avatar">{(user.name || user.email).slice(0, 1).toUpperCase()}</div><div className="profile-text"><strong>{user.name || 'Account holder'}</strong><small>{isAdmin ? 'Administrator' : 'Customer'}</small></div><button className="link-button" onClick={logout}>Log out</button></div></aside>
    <main className="main"><header className="topbar"><span>Banking / {isAdmin ? 'Admin top-up' : 'Overview'}</span><span className="signed-in">{user.email}</span></header><div className="content">
      <div className="heading"><div><p className="overline">{isAdmin ? 'ADMINISTRATION' : 'CUSTOMER PORTAL'}</p><h1>{isAdmin ? 'Add money to an account' : `Hello, ${(user.name || '').split(' ')[0] || 'there'}`}</h1><p className="subtle">{isAdmin ? 'Credit a customer account and leave a transaction record.' : 'View your balances and manage your accounts.'}</p></div>{!isAdmin && <div className="total-box"><small>Total balance</small><strong>{money(accounts.reduce((sum, item) => sum + Number(item.balance || 0), 0))}</strong></div>}</div>
      {message && <div className="message success">{message}</div>}{error && <div className="message error">{error}</div>}
      {isAdmin ? <AdminTopUp token={token} run={run} busy={busy} /> : <>
        <section className="section"><div className="section-title"><div><h2>My accounts</h2><p className="subtle">Select an account to view its activity.</p></div><button className="secondary" onClick={refreshAccounts}>Refresh</button></div>
          {accounts.length ? <div className="account-list">{accounts.map((account) => <button key={account.id} className={`account-card ${String(selected?.id) === String(account.id) ? 'selected' : ''}`} onClick={() => setSelectedId(String(account.id))}><span className="account-kind">{account.accountType} ACCOUNT</span><strong>{money(account.balance)}</strong><span className="account-num">Account {account.accountNumber}</span><small>Account ID: {account.id}</small></button>)}</div> : <div className="empty">No accounts found. A savings account is created during signup.</div>}{selected && <div className="share-id"><span>Share this account ID to receive money: <strong>{selected.id}</strong></span><button className="secondary" onClick={() => copyAccountId(selected.id)}>{copiedId === String(selected.id) ? 'Copied!' : 'Copy account ID'}</button></div>}
        </section>
        {selected && <div className="tools-grid">
          <MoneyAction title="Deposit" token={token} selected={selected} endpoint="deposit" run={run} busy={busy} />
          <MoneyAction title="Withdraw" token={token} selected={selected} endpoint="withdraw" run={run} busy={busy} />
          <TransferAction token={token} selected={selected} run={run} busy={busy} />
        </div>}
        {selected && <ConcurrencyDemo token={token} selected={selected} onComplete={async () => { await refreshAccounts(); await refreshTransactions() }} />}
        <section className="section"><div className="section-title"><div><h2>Recent transactions</h2><p className="subtle">Latest 10 transactions for the selected account.</p></div><button className="secondary" onClick={() => refreshTransactions()} disabled={!selected}>Refresh</button></div>
          {!selected ? <div className="empty">Select or open an account to see transactions.</div> : transactions.length ? <div className="table-wrap"><table><thead><tr><th>Type</th><th>Initiated by</th><th>Date</th><th>Status</th><th className="right">Amount</th></tr></thead><tbody>{transactions.map((item) => <tr key={item.id}><td>{item.type}</td><td>{item.initiatedBy}</td><td>{new Date(item.createdAt).toLocaleString()}</td><td>{item.status}</td><td className="right">{money(item.amount)}</td></tr>)}</tbody></table></div> : <div className="empty">No transactions yet.</div>}
        </section>
        <OpenAccount token={token} run={run} busy={busy} />
      </>}
      <footer>Banking System · Student project · USD</footer>
    </div></main>
  </div>
}

function ConcurrencyDemo({ token, selected, onComplete }) {
  const [recipientId, setRecipientId] = useState('')
  const [amount, setAmount] = useState('1.00')
  const [requestCount, setRequestCount] = useState(10)
  const [running, setRunning] = useState(false)
  const [result, setResult] = useState(null)

  async function submit(event) {
    event.preventDefault()
    if (Number(recipientId) === Number(selected.id)) {
      setResult({ error: 'Choose an account other than the selected source account.' })
      return
    }
    setRunning(true)
    setResult(null)
    const started = performance.now()
    try {
      const responses = await Promise.allSettled(Array.from({ length: Number(requestCount) }, () =>
        request('/transfers', {
          token,
          method: 'POST',
          body: { fromAccountId: selected.id, toAccountId: Number(recipientId), amount: Number(amount) },
        }),
      ))
      const succeeded = responses.filter((response) => response.status === 'fulfilled').length
      const failed = responses.filter((response) => response.status === 'rejected')
      setResult({ requested: responses.length, succeeded, failed: failed.length,
        elapsed: Math.round(performance.now() - started), error: failed[0]?.reason?.message })
      await onComplete()
    } catch (error) {
      setResult({ error: error.message })
    } finally {
      setRunning(false)
    }
  }

  return <section className="section concurrency-panel">
    <div className="section-title"><div><h2>Concurrency demo</h2><p className="subtle">Send several transfers at once from account {selected.id}.</p></div><span className="demo-badge">LIVE API TEST</span></div>
    <p className="demo-warning">This creates real transfers in the demo database and changes balances. Use test accounts.</p>
    <form className="concurrency-form" onSubmit={submit}>
      <Field label="Recipient account ID" type="number" min="1" value={recipientId} onChange={(event) => setRecipientId(event.target.value)} required />
      <Field label="Amount per transfer (USD)" type="number" min="0.01" step="0.01" value={amount} onChange={(event) => setAmount(event.target.value)} required />
      <Field label="Concurrent requests (2–20)" type="number" min="2" max="20" value={requestCount} onChange={(event) => setRequestCount(event.target.value)} required />
      <button className="primary" disabled={running}>{running ? 'Sending requests…' : `Run ${requestCount || 0} transfers`}</button>
    </form>
    {result && <div className={`demo-result ${result.error && !result.requested ? 'error' : ''}`}>
      {result.requested ? <><strong>{result.succeeded} of {result.requested} transfers succeeded</strong><span>{result.failed} rejected · completed in {result.elapsed} ms</span>{result.error && <small>{result.error}</small>}</> : <strong>{result.error}</strong>}
    </div>}
  </section>
}
function MoneyAction({ title, token, selected, endpoint, run, busy }) {
  const [amount, setAmount] = useState('')
  function submit(event) {
    event.preventDefault()
    const value = Number(amount)
    run(() => request(`/accounts/${selected.id}/${endpoint}`, { token, method: 'POST', body: { amount: value } }), `${title} completed.`)
    setAmount('')
  }
  return <section className="section action"><h2>{title}</h2><p className="subtle">{title === 'Deposit' ? 'Add funds to this account.' : 'Take funds from this account.'}</p><form onSubmit={submit} className="stack"><Field label="Amount (USD)" type="number" min="0.01" step="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} required placeholder="0.00" /><button className="primary wide" disabled={busy}>{title}</button></form></section>
}

function TransferAction({ token, selected, run, busy }) {
  const [toAccountId, setToAccountId] = useState('')
  const [amount, setAmount] = useState('')
  function submit(event) {
    event.preventDefault()
    run(() => request('/transfers', { token, method: 'POST', body: { fromAccountId: selected.id, toAccountId: Number(toAccountId), amount: Number(amount) } }), 'Transfer completed.')
    setToAccountId('')
    setAmount('')
  }
  return <section className="section action"><h2>Transfer</h2><p className="subtle">Send money to another customer. Ask them to share the account ID shown on their account card.</p><form onSubmit={submit} className="stack"><Field label="Recipient account ID" type="number" min="1" value={toAccountId} onChange={(e) => setToAccountId(e.target.value)} required /><Field label="Amount (USD)" type="number" min="0.01" step="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} required placeholder="0.00" /><button className="primary wide" disabled={busy}>Transfer</button></form></section>
}

function OpenAccount({ token, run, busy }) {
  const [accountType, setAccountType] = useState('SAVINGS')
  return <section className="section open-account"><div><h2>Open another account</h2><p className="subtle">New additional accounts start at $0.00.</p></div><form onSubmit={(event) => { event.preventDefault(); run(() => request('/accounts', { token, method: 'POST', body: { accountType } }), 'Account opened.') }}><label className="field"><span>Account type</span><select value={accountType} onChange={(event) => setAccountType(event.target.value)}><option value="SAVINGS">Savings</option><option value="CURRENT">Current</option></select></label><button className="primary" disabled={busy}>Open account</button></form></section>
}

function AdminTopUp({ token, run, busy }) {
  const [accountId, setAccountId] = useState('')
  const [amount, setAmount] = useState('')
  function submit(event) {
    event.preventDefault()
    run(() => request(`/admin/accounts/${accountId}/deposit`, { token, method: 'POST', body: { amount: Number(amount) } }), `Added ${money(amount)} to account ${accountId}.`)
    setAccountId('')
    setAmount('')
  }
  return <section className="section admin-card"><p className="subtle">Enter the numeric account ID shown to the customer. The credit appears in their transaction history as an admin deposit.</p><form onSubmit={submit} className="admin-form"><Field label="Customer account ID" type="number" min="1" value={accountId} onChange={(event) => setAccountId(event.target.value)} required placeholder="e.g. 12" /><Field label="Amount (USD)" type="number" min="0.01" step="0.01" value={amount} onChange={(event) => setAmount(event.target.value)} required placeholder="0.00" /><button className="primary" disabled={busy}>Add money</button></form></section>
}

function money(value) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(Number(value || 0))
}






