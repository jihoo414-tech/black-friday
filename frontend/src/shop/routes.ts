import { useEffect, useState } from 'react'

/** 라우터 없이 주소의 # 뒤만 보고 화면을 고른다. 운영자 화면(OperatorConsole)과 같은 방식이다. */
export type ShopRoute = { name: 'products' } | { name: 'product'; id: string } | { name: 'login' }

export const LOGIN_HREF = '#/login'
export const PRODUCTS_HREF = '#/'

export function productHref(id: number): string {
  return `#/products/${id}`
}

function currentRoute(): ShopRoute {
  const hash = window.location.hash
  if (hash === LOGIN_HREF) return { name: 'login' }
  const match = /^#\/products\/([^/]+)$/.exec(hash)
  if (match) return { name: 'product', id: match[1] }
  return { name: 'products' }
}

export function useShopRoute(): ShopRoute {
  const [route, setRoute] = useState(currentRoute)
  useEffect(() => {
    const onChange = () => {
      setRoute(currentRoute())
      window.scrollTo(0, 0)
    }
    window.addEventListener('hashchange', onChange)
    return () => window.removeEventListener('hashchange', onChange)
  }, [])
  return route
}
