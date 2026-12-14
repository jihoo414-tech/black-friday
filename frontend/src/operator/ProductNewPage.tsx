import { useEffect, useId, useState, type FormEvent } from 'react'
import { ApiFailure, operator, type Brand, type Product } from '../api'

type OptionRow = { key: number; color: string; size: string }
type Field = 'brandId' | 'name' | 'listPrice' | 'options'

// 서버 검증 메시지는 서버 언어 설정을 따라가므로 @Valid 실패는 화면이 정한 안내를 보여 준다
const FIELD_HINTS: Record<Field, string> = {
  brandId: '브랜드를 골라 주세요.',
  name: '상품 이름을 입력해 주세요.',
  listPrice: '정가를 원 단위 숫자로 입력해 주세요.',
  options: '옵션을 하나 이상 입력해 주세요.',
}

// 도메인 에러는 서버 메시지가 한국어로 정해져 있다. 어느 칸 옆에 보일지만 정한다
const CODE_FIELDS: Record<string, Field> = {
  CATALOG_BRAND_NOT_FOUND: 'brandId',
  CATALOG_INVALID_PRODUCT_NAME: 'name',
  PRICING_INVALID_MONEY: 'listPrice',
  CATALOG_INVALID_OPTION: 'options',
  CATALOG_OPTION_REQUIRED: 'options',
  CATALOG_DUPLICATE_OPTION: 'options',
}

// 옵션 줄의 React key. 화면에만 쓰는 값이라 모듈 안에서 하나씩 늘린다
let nextRowKey = 1
const newRow = (): OptionRow => ({ key: nextRowKey++, color: '', size: '' })

const won = (amount: number) => `${amount.toLocaleString('ko-KR')}원`

export default function ProductNewPage() {
  const [brands, setBrands] = useState<Brand[]>()
  const [brandsError, setBrandsError] = useState<string>()
  const [registered, setRegistered] = useState<Product>()
  const [lastBrandId, setLastBrandId] = useState('')

  useEffect(() => {
    operator
      .brands()
      .then(setBrands)
      .catch((e) => {
        if (!(e instanceof ApiFailure)) throw e
        setBrandsError(e.error.message)
      })
  }, [])

  const brandName = (id: number) => brands?.find((b) => b.id === id)?.name ?? `브랜드 ${id}`

  return (
    <>
      <header className="page-head">
        <h1>상품 등록</h1>
      </header>

      {brandsError && (
        <p className="notice" role="alert">
          {brandsError}
        </p>
      )}

      {registered ? (
        <Registered product={registered} brandName={brandName(registered.brandId)} onNext={() => setRegistered(undefined)} />
      ) : (
        <ProductForm
          brands={brands}
          initialBrandId={lastBrandId}
          onRegistered={(product) => {
            setLastBrandId(String(product.brandId)) // 같은 브랜드 상품을 이어서 등록하는 경우가 많다
            setRegistered(product)
          }}
        />
      )}
    </>
  )
}

function ProductForm({
  brands,
  initialBrandId,
  onRegistered,
}: {
  brands: Brand[] | undefined
  initialBrandId: string
  onRegistered: (product: Product) => void
}) {
  const [brandId, setBrandId] = useState(initialBrandId)
  const [name, setName] = useState('')
  const [priceDigits, setPriceDigits] = useState('')
  const [rows, setRows] = useState<OptionRow[]>(() => [newRow()])
  const [pending, setPending] = useState(false)
  const [errors, setErrors] = useState<Partial<Record<Field, string>>>({})
  const [formError, setFormError] = useState<string>()
  const id = useId()

  const price = priceDigits === '' ? null : Number(priceDigits)
  const brand = brands?.find((b) => String(b.id) === brandId)

  function updateRow(key: number, change: Partial<OptionRow>) {
    setRows((current) => current.map((row) => (row.key === key ? { ...row, ...change } : row)))
  }

  async function submit(event: FormEvent) {
    event.preventDefault()
    setPending(true)
    setErrors({})
    setFormError(undefined)
    try {
      onRegistered(
        await operator.registerProduct({
          brandId: brandId === '' ? null : Number(brandId),
          name,
          listPrice: price,
          options: rows.map(({ color, size }) => ({ color, size })),
        }),
      )
    } catch (e) {
      if (!(e instanceof ApiFailure)) throw e
      const fields = e.error.fields ?? []
      const field = CODE_FIELDS[e.error.code]
      if (fields.length > 0) {
        setErrors(
          Object.fromEntries(
            fields.map((f) => {
              const key = (f.field.startsWith('options') ? 'options' : f.field) as Field
              return [key, FIELD_HINTS[key] ?? f.reason]
            }),
          ),
        )
      } else if (field) {
        setErrors({ [field]: e.error.message })
      } else {
        setFormError(e.error.message)
      }
      setPending(false)
    }
  }

  const describedBy = (field: Field) => (errors[field] ? `${id}-${field}-error` : `${id}-${field}-hint`)
  const message = (field: Field, hint: string) => (
    <p id={describedBy(field)} className={errors[field] ? 'field-error' : 'field-hint'}>
      {errors[field] ?? hint}
    </p>
  )

  return (
    <div className="product-new">
      <form className="sheet" onSubmit={submit} noValidate>
        <section className="sheet-row">
          <div className="sheet-label">
            <h2>브랜드</h2>
            <p>상품을 파는 브랜드입니다.</p>
          </div>
          <div className="sheet-fields">
            <label className="visually-hidden" htmlFor={`${id}-brand`}>
              브랜드
            </label>
            <select
              id={`${id}-brand`}
              value={brandId}
              onChange={(e) => setBrandId(e.target.value)}
              disabled={!brands}
              aria-invalid={errors.brandId ? true : undefined}
              aria-describedby={describedBy('brandId')}
            >
              <option value="">{brands ? '브랜드를 고르세요' : '브랜드를 불러오는 중…'}</option>
              {brands?.map((b) => (
                <option key={b.id} value={b.id}>
                  {b.name}
                </option>
              ))}
            </select>
            {brands?.length === 0 ? (
              <p className="field-hint" id={describedBy('brandId')}>
                등록한 브랜드가 없습니다. <a href="#/operator/brands">브랜드를 먼저 등록하세요.</a>
              </p>
            ) : (
              message('brandId', '목록에 없으면 브랜드 화면에서 먼저 등록합니다.')
            )}
          </div>
        </section>

        <section className="sheet-row">
          <div className="sheet-label">
            <h2>상품 이름</h2>
            <p>고객이 목록과 상세에서 보는 이름입니다.</p>
          </div>
          <div className="sheet-fields">
            <label className="visually-hidden" htmlFor={`${id}-name`}>
              상품 이름
            </label>
            <input
              id={`${id}-name`}
              value={name}
              maxLength={200}
              autoComplete="off"
              onChange={(e) => setName(e.target.value)}
              aria-invalid={errors.name ? true : undefined}
              aria-describedby={describedBy('name')}
            />
            {message('name', '200자까지 입력할 수 있습니다.')}
          </div>
        </section>

        <section className="sheet-row">
          <div className="sheet-label">
            <h2>정가</h2>
            <p>세일이 없을 때 파는 가격입니다. 원 단위로 입력합니다.</p>
          </div>
          <div className="sheet-fields">
            <label className="visually-hidden" htmlFor={`${id}-price`}>
              정가
            </label>
            <div className="money-input">
              <input
                id={`${id}-price`}
                inputMode="numeric"
                autoComplete="off"
                value={price === null ? '' : price.toLocaleString('ko-KR')}
                onChange={(e) => setPriceDigits(e.target.value.replace(/\D/g, '').replace(/^0+(?=\d)/, '').slice(0, 13))}
                aria-invalid={errors.listPrice ? true : undefined}
                aria-describedby={describedBy('listPrice')}
              />
              <span aria-hidden="true">원</span>
            </div>
            {message('listPrice', '1원 이상이어야 합니다.')}
          </div>
        </section>

        <section className="sheet-row">
          <div className="sheet-label">
            <h2>옵션</h2>
            <p>색상과 사이즈 조합을 한 줄에 하나씩 넣습니다. 사이즈가 하나뿐이면 FREE로 씁니다.</p>
          </div>
          <div className="sheet-fields">
            <table className="option-grid" aria-describedby={describedBy('options')}>
              <thead>
                <tr>
                  <th scope="col">색상</th>
                  <th scope="col">사이즈</th>
                  <th scope="col">
                    <span className="visually-hidden">삭제</span>
                  </th>
                </tr>
              </thead>
              <tbody>
                {rows.map((row, index) => (
                  <tr key={row.key}>
                    <td>
                      <input
                        aria-label={`${index + 1}번째 옵션 색상`}
                        value={row.color}
                        maxLength={50}
                        autoComplete="off"
                        onChange={(e) => updateRow(row.key, { color: e.target.value })}
                        aria-invalid={errors.options ? true : undefined}
                      />
                    </td>
                    <td>
                      <input
                        aria-label={`${index + 1}번째 옵션 사이즈`}
                        value={row.size}
                        maxLength={50}
                        autoComplete="off"
                        onChange={(e) => updateRow(row.key, { size: e.target.value })}
                        aria-invalid={errors.options ? true : undefined}
                      />
                    </td>
                    <td>
                      <button
                        type="button"
                        className="row-remove"
                        aria-label={`${index + 1}번째 옵션 삭제`}
                        disabled={rows.length === 1}
                        onClick={() => setRows((current) => current.filter((r) => r.key !== row.key))}
                      >
                        ×
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
            <button type="button" className="text-button" onClick={() => setRows((current) => [...current, newRow()])}>
              옵션 한 줄 추가
            </button>
            {message('options', '같은 색상과 사이즈 조합은 한 번만 넣을 수 있습니다.')}
          </div>
        </section>

        <div className="sheet-submit">
          {formError && (
            <p className="form-error" role="alert">
              {formError}
            </p>
          )}
          <button className="solid" type="submit" disabled={pending}>
            {pending ? '상품 등록 중…' : '상품 등록'}
          </button>
        </div>
      </form>

      <TagPreview brandName={brand?.name} name={name.trim()} price={price} rows={rows} />
    </div>
  )
}

/** 고객 화면의 행택과 같은 모양으로, 입력한 값이 어떻게 보일지 미리 보여 준다. */
function TagPreview({ brandName, name, price, rows }: { brandName?: string; name: string; price: number | null; rows: OptionRow[] }) {
  const options = rows.map((r) => ({ key: r.key, color: r.color.trim(), size: r.size.trim() })).filter((r) => r.color || r.size)

  return (
    <figure className="preview">
      <figcaption>고객에게 보일 행택</figcaption>
      <div className="preview-tag" aria-hidden="true">
        <span className="preview-hole" />
        <p className={brandName ? 'preview-brand' : 'preview-brand is-empty'}>{brandName ?? '브랜드'}</p>
        <p className={name ? 'preview-name' : 'preview-name is-empty'}>{name || '상품 이름'}</p>
        <p className={price ? 'preview-price' : 'preview-price is-empty'}>{price ? won(price) : '정가'}</p>
        <ul className="preview-options">
          {options.length === 0 && <li className="is-empty">색상 / 사이즈</li>}
          {options.map((o) => (
            <li key={o.key}>
              {o.color || '색상'} / {o.size || '사이즈'}
            </li>
          ))}
        </ul>
      </div>
    </figure>
  )
}

function Registered({ product, brandName, onNext }: { product: Product; brandName: string; onNext: () => void }) {
  return (
    <section className="registered" aria-live="polite">
      <h2>상품을 등록했습니다</h2>
      <dl className="registered-facts">
        <div>
          <dt>상품 ID</dt>
          <dd className="num">{product.id}</dd>
        </div>
        <div>
          <dt>브랜드</dt>
          <dd>{brandName}</dd>
        </div>
        <div>
          <dt>상품 이름</dt>
          <dd>{product.name}</dd>
        </div>
        <div>
          <dt>정가</dt>
          <dd className="num">{won(product.listPrice)}</dd>
        </div>
      </dl>

      <table className="ledger">
        <caption>옵션 {product.options.length}개</caption>
        <thead>
          <tr>
            <th scope="col">색상</th>
            <th scope="col">사이즈</th>
            <th scope="col" className="num">
              옵션 ID
            </th>
          </tr>
        </thead>
        <tbody>
          {product.options.map((o) => (
            <tr key={o.id}>
              <td>{o.color}</td>
              <td>{o.size}</td>
              <td className="num">{o.id}</td>
            </tr>
          ))}
        </tbody>
      </table>

      <button className="solid" type="button" onClick={onNext}>
        다른 상품 등록
      </button>
    </section>
  )
}
