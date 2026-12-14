import { useEffect, useState } from 'react'
import { ApiFailure, catalog, formatWon, type ProductDetail, type ProductOption } from '../api'
import { PRODUCTS_HREF } from './routes'

type State =
  | { status: 'loading' }
  | { status: 'loaded'; product: ProductDetail }
  | { status: 'failed'; message: string; notFound: boolean }

/** 상품 하나와 옵션을 본다. 옵션을 고르는 UI는 장바구니(06)에서 붙인다. 부르는 쪽이 key={id}로 상품마다 새로 그린다. */
export default function ProductDetailPage({ id }: { id: string }) {
  const [state, setState] = useState<State>({ status: 'loading' })

  useEffect(() => {
    let current = true // 화면을 떠난 뒤 늦게 온 응답은 버린다
    catalog
      .product(id)
      .then((product) => current && setState({ status: 'loaded', product }))
      .catch((e) => {
        if (!(e instanceof ApiFailure)) throw e
        // 숫자가 아닌 주소(400)도 고객에게는 없는 상품과 같다
        const notFound = e.status === 404 || e.status === 400
        if (current) setState({ status: 'failed', message: notFound ? '찾는 상품이 없습니다.' : e.error.message, notFound })
      })
    return () => {
      current = false
    }
  }, [id])

  return (
    <section className="shop-section">
      <a className="shop-back" href={PRODUCTS_HREF}>
        ← 상품 목록
      </a>

      {state.status === 'loading' && <p className="shop-quiet">상품을 불러오고 있습니다…</p>}

      {state.status === 'failed' && (
        <div className="shop-error" role="alert">
          <p>{state.message}</p>
          {state.notFound && <p className="shop-error-note">주소가 바뀌었거나 내려간 상품일 수 있습니다.</p>}
        </div>
      )}

      {state.status === 'loaded' && <Detail product={state.product} />}
    </section>
  )
}

function Detail({ product }: { product: ProductDetail }) {
  const colors = groupByColor(product.options)

  return (
    <article className="detail">
      <header className="detail-title">
        <p className="detail-brand">{product.brandName}</p>
        <h1>{product.name}</h1>
      </header>

      <div className="detail-tag">
        <span className="hangtag-hole" aria-hidden="true" />
        <p className="detail-price-label">정가</p>
        <p className="detail-price">{formatWon(product.listPrice)}</p>

        <h2 className="detail-options-title">옵션 {product.options.length}개</h2>
        <dl className="detail-options">
          {colors.map(([color, sizes]) => (
            <div key={color} className="detail-option-row">
              <dt>{color}</dt>
              <dd>
                <ul>
                  {sizes.map((option) => (
                    <li key={option.id}>{option.size}</li>
                  ))}
                </ul>
              </dd>
            </div>
          ))}
        </dl>
      </div>
    </article>
  )
}

/** 서버가 준 등록 순서를 지키면서, 색상이 처음 나온 자리에 그 색상의 사이즈를 모은다. */
function groupByColor(options: ProductOption[]): [string, ProductOption[]][] {
  const groups = new Map<string, ProductOption[]>()
  for (const option of options) {
    const sizes = groups.get(option.color)
    if (sizes) sizes.push(option)
    else groups.set(option.color, [option])
  }
  return [...groups]
}
