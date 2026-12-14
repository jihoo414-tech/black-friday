import { useEffect, useState } from 'react'
import { ApiFailure, catalog, formatWon, type ProductListItem } from '../api'
import { productHref } from './routes'

/** 최신 상품부터 한 페이지씩 본다. "더 보기"는 서버가 준 nextCursor를 그대로 넘겨 이어 붙인다. */
export default function ProductListPage() {
  // undefined: 첫 페이지를 불러오는 중
  const [items, setItems] = useState<ProductListItem[]>()
  const [nextCursor, setNextCursor] = useState<string | null>(null)
  const [loadingMore, setLoadingMore] = useState(false)
  const [error, setError] = useState<string>()

  function load(cursor?: string) {
    return catalog
      .products(cursor)
      .then((page) => {
        // 첫 페이지는 바꿔 끼운다. StrictMode가 effect를 두 번 불러도 같은 상품이 두 번 붙지 않는다
        setItems((prev) => (cursor === undefined ? page.items : [...(prev ?? []), ...page.items]))
        setNextCursor(page.nextCursor)
      })
      .catch((e) => {
        if (!(e instanceof ApiFailure)) throw e
        setError(e.error.message)
      })
  }

  useEffect(() => {
    load()
  }, [])

  async function loadMore() {
    if (nextCursor === null) return
    setLoadingMore(true)
    await load(nextCursor)
    setLoadingMore(false)
  }

  return (
    <section className="shop-section" aria-labelledby="product-list-title">
      <header className="shop-head">
        <h1 id="product-list-title">상품</h1>
        <p className="shop-head-note">새로 들어온 상품부터 보여 드립니다.</p>
      </header>

      {items === undefined && !error && <p className="shop-quiet">상품을 불러오고 있습니다…</p>}

      {items?.length === 0 && <p className="shop-quiet">아직 진열된 상품이 없습니다.</p>}

      {items && items.length > 0 && (
        <ul className="rack">
          {items.map((item) => (
            <li key={item.id}>
              <a className="hangtag" href={productHref(item.id)}>
                <span className="hangtag-hole" aria-hidden="true" />
                <span className="hangtag-brand">{item.brandName}</span>
                <span className="hangtag-name">{item.name}</span>
                <span className="hangtag-price">{formatWon(item.listPrice)}</span>
              </a>
            </li>
          ))}
        </ul>
      )}

      {error && (
        <div className="shop-error" role="alert">
          <p>{error}</p>
          <button
            type="button"
            className="shop-text-button"
            onClick={() => {
              setError(undefined)
              load(items ? (nextCursor ?? undefined) : undefined)
            }}
          >
            다시 불러오기
          </button>
        </div>
      )}

      {nextCursor !== null && !error && (
        <button type="button" className="shop-more" onClick={loadMore} disabled={loadingMore}>
          {loadingMore ? '불러오는 중…' : '상품 더 보기'}
        </button>
      )}
    </section>
  )
}
