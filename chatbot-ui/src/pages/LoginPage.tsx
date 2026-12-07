import { useState, type FormEvent } from 'react'
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom'
import { BrandMark } from '../components/Icons'
import { useAuth } from '../context/AuthContext'
import { errorMessage } from '../lib/format'

const GOOGLE_CLIENT_ID = import.meta.env.VITE_GOOGLE_CLIENT_ID
const GOOGLE_REDIRECT_URI = import.meta.env.VITE_GOOGLE_REDIRECT_URI

function startGoogleLogin() {
  const params = new URLSearchParams({
    client_id: GOOGLE_CLIENT_ID ?? '',
    redirect_uri: GOOGLE_REDIRECT_URI ?? '',
    response_type: 'code',
    scope: 'openid email profile',
    prompt: 'select_account',
  })
  window.location.href = `https://accounts.google.com/o/oauth2/v2/auth?${params}`
}

interface LocationState {
  from?: string
  registered?: string
}

export function LoginPage() {
  const { user, login } = useAuth()
  const navigate = useNavigate()
  const state = useLocation().state as LocationState | null

  const [username, setUsername] = useState(state?.registered ?? '')
  const [password, setPassword] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [busy, setBusy] = useState(false)

  if (user) return <Navigate to={state?.from ?? '/chat'} replace />

  const submit = async (e: FormEvent) => {
    e.preventDefault()
    setBusy(true)
    setError(null)
    try {
      await login(username.trim(), password)
      navigate(state?.from ?? '/chat', { replace: true })
    } catch (err) {
      setError(errorMessage(err, { 1005: 'Tên đăng nhập hoặc mật khẩu không đúng.' }))
    } finally {
      setBusy(false)
    }
  }

  return (
    <main className="auth">
      <div className="auth-body">
        <span className="brand">
          <BrandMark /> Chatbot AI
        </span>
        <h1>Đăng nhập</h1>
        <p className="muted">Tiếp tục các cuộc trò chuyện của bạn.</p>

        {state?.registered && <div className="notice notice-ok">Đã tạo tài khoản. Hãy đăng nhập để bắt đầu.</div>}
        {error && <div className="notice notice-error" role="alert">{error}</div>}

        <form onSubmit={submit}>
          <div className="field">
            <label htmlFor="username">Tên đăng nhập</label>
            <input
              id="username"
              className="input"
              autoComplete="username"
              required
              autoFocus={!state?.registered}
              value={username}
              onChange={(e) => setUsername(e.target.value)}
            />
          </div>
          <div className="field">
            <label htmlFor="password">Mật khẩu</label>
            <input
              id="password"
              className="input"
              type="password"
              autoComplete="current-password"
              required
              autoFocus={!!state?.registered}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
            />
          </div>
          <button className="btn btn-primary btn-block" type="submit" disabled={busy}>
            {busy ? 'Đang đăng nhập…' : 'Đăng nhập'}
          </button>
        </form>

        {GOOGLE_CLIENT_ID && GOOGLE_REDIRECT_URI && (
          <button className="btn btn-block" type="button" onClick={startGoogleLogin}>
            Tiếp tục với Google
          </button>
        )}

        <p className="auth-alt">
          Chưa có tài khoản? <Link to="/register">Tạo tài khoản</Link>
        </p>
      </div>
    </main>
  )
}
