import { useEffect, useId, useState, type FormEvent } from 'react'
import { ApiFailure, auth, type Member } from './api'
import OperatorConsole from './operator/OperatorConsole'
import './styles.css'

type Mode = 'login' | 'signup'

// 서버 검증 메시지는 서버 언어 설정을 따라가므로, 칸마다 화면이 정한 안내를 보여 준다
const FIELD_HINTS: Record<string, string> = {
  email: '이메일 형식으로 입력해 주세요.',
  password: '비밀번호는 8자 이상, 72바이트 이하로 입력해 주세요.',
}

export default function App() {
  // undefined: 아직 확인 중, null: 로그인 안 함
  const [member, setMember] = useState<Member | null>()

  useEffect(() => {
    auth.me().then(setMember).catch(() => setMember(null))
  }, [])

  // 운영자 화면은 운영자로 로그인했을 때만 띄운다. 실제 차단은 서버의 /api/operator/** 역할 검사가 한다
  if (member?.role === 'OPERATOR') {
    return <OperatorConsole member={member} onLoggedOut={() => setMember(null)} />
  }

  return (
    <div className="page">
      <header className="headline">
        <h1>
          블랙
          <br />
          프라이데이
        </h1>
      </header>

      <main className="tag-hanger">
        <section className="tag" aria-live="polite">
          <span className="tag-hole" aria-hidden="true" />
          {member === undefined && <p className="tag-status">로그인 상태를 확인하고 있습니다…</p>}
          {member === null && <AuthForm onLoggedIn={setMember} />}
          {member && <Account member={member} onLoggedOut={() => setMember(null)} />}
        </section>
      </main>
    </div>
  )
}

function AuthForm({ onLoggedIn }: { onLoggedIn: (member: Member) => void }) {
  const [mode, setMode] = useState<Mode>('login')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [pending, setPending] = useState(false)
  const [formError, setFormError] = useState<string>()
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const id = useId()

  function switchMode(next: Mode) {
    setMode(next)
    setFormError(undefined)
    setFieldErrors({})
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    setPending(true)
    setFormError(undefined)
    setFieldErrors({})
    try {
      if (mode === 'signup') await auth.signup(email, password)
      onLoggedIn(await auth.login(email, password)) // 가입하면 바로 로그인까지 한다
    } catch (e) {
      if (!(e instanceof ApiFailure)) throw e
      const fields = e.error.fields ?? []
      if (fields.length > 0) {
        setFieldErrors(Object.fromEntries(fields.map((f) => [f.field, FIELD_HINTS[f.field] ?? f.reason])))
      } else {
        setFormError(e.error.message)
      }
    } finally {
      setPending(false)
    }
  }

  const submitLabel = mode === 'login' ? '로그인' : '가입하고 로그인'

  return (
    <>
      <div className="tabs">
        <button type="button" aria-pressed={mode === 'login'} onClick={() => switchMode('login')}>
          로그인
        </button>
        <button type="button" aria-pressed={mode === 'signup'} onClick={() => switchMode('signup')}>
          가입
        </button>
      </div>

      <form onSubmit={submit} noValidate>
        <div className="field">
          <label htmlFor={`${id}-email`}>이메일</label>
          <input
            id={`${id}-email`}
            type="email"
            autoComplete="email"
            required
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            aria-invalid={fieldErrors.email ? true : undefined}
            aria-describedby={fieldErrors.email ? `${id}-email-error` : undefined}
          />
          {fieldErrors.email && (
            <p className="field-error" id={`${id}-email-error`}>
              {fieldErrors.email}
            </p>
          )}
        </div>

        <div className="field">
          <label htmlFor={`${id}-password`}>비밀번호</label>
          <input
            id={`${id}-password`}
            type="password"
            autoComplete={mode === 'login' ? 'current-password' : 'new-password'}
            required
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            aria-invalid={fieldErrors.password ? true : undefined}
            aria-describedby={`${id}-password-hint`}
          />
          <p className={fieldErrors.password ? 'field-error' : 'field-hint'} id={`${id}-password-hint`}>
            {fieldErrors.password ?? (mode === 'signup' ? '8자 이상으로 정해 주세요.' : ' ')}
          </p>
        </div>

        {formError && (
          <p className="form-error" role="alert">
            {formError}
          </p>
        )}

        <button className="primary" type="submit" disabled={pending}>
          {pending ? `${submitLabel} 중…` : submitLabel}
        </button>
      </form>
    </>
  )
}

function Account({ member, onLoggedOut }: { member: Member; onLoggedOut: () => void }) {
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string>()

  async function logout() {
    setPending(true)
    setError(undefined)
    try {
      await auth.logout()
      onLoggedOut()
    } catch (e) {
      if (!(e instanceof ApiFailure)) throw e
      setError(e.error.message) // 쿠키는 서버 응답으로만 지워지므로, 실패하면 로그인 상태 그대로 둔다
      setPending(false)
    }
  }

  return (
    <div className="account">
      <p className="account-role">{member.role === 'OPERATOR' ? '운영자' : '고객'}</p>
      <p className="account-email">{member.email}</p>
      {error && (
        <p className="form-error" role="alert">
          {error}
        </p>
      )}
      <button className="primary" type="button" onClick={logout} disabled={pending}>
        {pending ? '로그아웃 중…' : '로그아웃'}
      </button>
    </div>
  )
}
