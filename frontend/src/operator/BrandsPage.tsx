import { useEffect, useId, useState, type FormEvent } from 'react'
import { ApiFailure, operator, type Brand } from '../api'

export default function BrandsPage() {
  // undefined: 불러오는 중
  const [brands, setBrands] = useState<Brand[]>()
  const [loadError, setLoadError] = useState<string>()
  const [addedId, setAddedId] = useState<number>()

  function load() {
    return operator
      .brands()
      .then(setBrands)
      .catch((e) => {
        if (!(e instanceof ApiFailure)) throw e
        setLoadError(e.error.message)
      })
  }

  useEffect(() => {
    load()
  }, [])

  async function onRegistered(brand: Brand) {
    setAddedId(brand.id)
    await load() // 정렬은 서버가 정한 이름순을 그대로 따른다
  }

  return (
    <>
      <header className="page-head">
        <h1>브랜드</h1>
        {brands && <p className="page-count">{brands.length.toLocaleString('ko-KR')}개</p>}
      </header>

      <BrandForm onRegistered={onRegistered} />

      {loadError && (
        <div className="notice" role="alert">
          <p>{loadError}</p>
          <button
            type="button"
            className="text-button"
            onClick={() => {
              setLoadError(undefined)
              load()
            }}
          >
            다시 불러오기
          </button>
        </div>
      )}

      {brands === undefined && !loadError && <p className="quiet">브랜드 목록을 불러오고 있습니다…</p>}

      {brands?.length === 0 && (
        <p className="empty">
          아직 등록한 브랜드가 없습니다. 위 칸에 이름을 넣고 등록하면, 상품을 등록할 때 이 브랜드를 고를 수 있습니다.
        </p>
      )}

      {brands && brands.length > 0 && (
        <table className="ledger">
          <thead>
            <tr>
              <th scope="col">이름</th>
              <th scope="col" className="num">
                브랜드 ID
              </th>
            </tr>
          </thead>
          <tbody>
            {brands.map((brand) => (
              <tr key={brand.id} className={brand.id === addedId ? 'just-added' : undefined}>
                <td>{brand.name}</td>
                <td className="num">{brand.id}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  )
}

function BrandForm({ onRegistered }: { onRegistered: (brand: Brand) => Promise<void> }) {
  const [name, setName] = useState('')
  const [pending, setPending] = useState(false)
  const [error, setError] = useState<string>()
  const [done, setDone] = useState<string>()
  const id = useId()

  async function submit(event: FormEvent) {
    event.preventDefault()
    setPending(true)
    setError(undefined)
    setDone(undefined)
    try {
      const brand = await operator.registerBrand(name)
      setName('')
      setDone(`${brand.name} 브랜드를 등록했습니다.`)
      await onRegistered(brand)
    } catch (e) {
      if (!(e instanceof ApiFailure)) throw e
      setError(e.error.message)
    } finally {
      setPending(false)
    }
  }

  return (
    <form className="inline-add" onSubmit={submit} noValidate>
      <label htmlFor={`${id}-name`}>새 브랜드 이름</label>
      <div className="inline-add-row">
        <input
          id={`${id}-name`}
          value={name}
          maxLength={100}
          autoComplete="off"
          onChange={(e) => setName(e.target.value)}
          aria-invalid={error ? true : undefined}
          aria-describedby={`${id}-status`}
        />
        <button className="solid" type="submit" disabled={pending}>
          {pending ? '등록 중…' : '브랜드 등록'}
        </button>
      </div>
      <p id={`${id}-status`} className={error ? 'field-error' : 'field-hint'} aria-live="polite">
        {error ?? done ?? '이미 있는 이름은 등록할 수 없습니다. 앞뒤 공백은 지워집니다.'}
      </p>
    </form>
  )
}
