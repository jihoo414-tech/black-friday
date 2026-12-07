import { useEffect, useState } from 'react'
import { ApiFailure, auth, type Member } from '../api'
import BrandsPage from './BrandsPage'
import ProductNewPage from './ProductNewPage'
import './operator.css'

const ROUTES = {
  brands: '#/operator/brands',
  newProduct: '#/operator/products/new',
} as const

type Route = keyof typeof ROUTES

function currentRoute(): Route {
  return window.location.hash === ROUTES.newProduct ? 'newProduct' : 'brands'
}

/** 라우터 없이 주소의 # 뒤만 보고 화면을 고른다. 운영자 화면이 둘뿐이라 이것으로 충분하다. */
function useRoute(): Route {
  const [route, setRoute] = useState(currentRoute)
  useEffect(() => {
    const onChange = () => setRoute(currentRoute())
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])
  return route
}

export default function OperatorConsole({ member, onLoggedOut }: { member: Member; onLoggedOut: () => void }) {
  const route = useRoute()

  return (
    <div className="console">
      <aside className="console-nav">
        <p className="console-mark">
          블랙
          <br />
          프라이데이
        </p>
        <p className="console-area">운영</p>

        <nav aria-label="운영 메뉴">
          <a href={ROUTES.brands} aria-current={route === 'brands' ? 'page' : undefined}>
            브랜드 등록
          </a>
          <a href={ROUTES.newProduct} aria-current={route === 'newProduct' ? 'page' : undefined}>
            상품 등록
          </a>
        </nav>

        <LogoutBox member={member} onLoggedOut={onLoggedOut} />
      </aside>

      <main className="console-main">
        {route === 'brands' && <BrandsPage />}
        {route === 'newProduct' && <ProductNewPage />}
      </main>
    </div>
  )
}

function LogoutBox({ member, onLoggedOut }: { member: Member; onLoggedOut: () => void }) {
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string>()

  async function logout() {
    setPending(true)
    setError(undefined)
    try {
      await auth.logout()
      window.location.hash = ''
      onLoggedOut()
    } catch (e) {
      if (!(e instanceof ApiFailure)) throw e
      setError(e.error.message)
      setPending(false)
    }
  }

  return (
    <div className="console-account">
      <p className="console-email">{member.email}</p>
      {error && (
        <p className="console-account-error" role="alert">
          {error}
        </p>
      )}
      <button type="button" onClick={logout} disabled={pending}>
        {pending ? '로그아웃 중…' : '로그아웃'}
      </button>
    </div>
  )
}
