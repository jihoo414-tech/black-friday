export type ApiError = {
  code: string
  message: string
  fields?: { field: string; reason: string }[] | null
}

type ApiResponse<T> = { success: boolean; data: T; error: ApiError | null }

export class ApiFailure extends Error {
  readonly status: number
  readonly error: ApiError

  constructor(status: number, error: ApiError) {
    super(error.message)
    this.status = status
    this.error = error
  }
}

// 이 요청들의 401은 토큰 만료가 아니라 결과 자체다. 여기서 재발급을 시도하면 끝없이 돈다
const NO_REFRESH = ['/api/auth/login', '/api/auth/signup', '/api/auth/refresh', '/api/auth/logout']

// 동시에 여러 요청이 401을 받아도 재발급은 한 번만 보낸다
let refreshing: Promise<boolean> | null = null

function refreshOnce(): Promise<boolean> {
  refreshing ??= fetch('/api/auth/refresh', { method: 'POST' })
    .then((res) => res.ok)
    .catch(() => false)
    .finally(() => {
      refreshing = null
    })
  return refreshing
}

function send(path: string, method: 'GET' | 'POST', body?: unknown): Promise<Response> {
  return fetch(path, {
    method,
    headers: body === undefined ? undefined : { 'Content-Type': 'application/json' },
    body: body === undefined ? undefined : JSON.stringify(body),
  })
}

/** 접근 토큰이 만료돼 401을 받으면 재발급한 뒤 한 번 더 보낸다. 토큰은 httpOnly 쿠키라 브라우저가 알아서 싣는다. */
async function call<T>(path: string, method: 'GET' | 'POST' = 'GET', body?: unknown): Promise<T> {
  let res = await send(path, method, body)
  if (res.status === 401 && !NO_REFRESH.includes(path) && (await refreshOnce())) {
    res = await send(path, method, body)
  }

  const json = (await res.json().catch(() => null)) as ApiResponse<T> | null
  if (!res.ok || !json?.success) {
    throw new ApiFailure(res.status, json?.error ?? { code: 'NETWORK', message: '서버에 연결하지 못했습니다. 잠시 뒤 다시 시도해 주세요.' })
  }
  return json.data
}

export type Member = { id: number; email: string; role: 'CUSTOMER' | 'OPERATOR' }

export const auth = {
  me: () => call<Member>('/api/auth/me'),
  signup: (email: string, password: string) => call<{ id: number; email: string }>('/api/auth/signup', 'POST', { email, password }),
  login: (email: string, password: string) => call<Member>('/api/auth/login', 'POST', { email, password }),
  logout: () => call<null>('/api/auth/logout', 'POST'),
}

export type Brand = { id: number; name: string }

export type ProductOption = { id: number; color: string; size: string }

export type Product = { id: number; brandId: number; name: string; listPrice: number; options: ProductOption[] }

export type RegisterProduct = {
  brandId: number | null
  name: string
  listPrice: number | null
  options: { color: string; size: string }[]
}

export const operator = {
  brands: () => call<Brand[]>('/api/operator/brands'),
  registerBrand: (name: string) => call<Brand>('/api/operator/brands', 'POST', { name }),
  registerProduct: (product: RegisterProduct) => call<Product>('/api/operator/products', 'POST', product),
}

export type ProductListItem = { id: number; brandName: string; name: string; listPrice: number }

/** nextCursor가 null이면 더 볼 상품이 없다. 값은 해석하지 않고 다음 요청에 그대로 넘긴다. */
export type ProductPage = { items: ProductListItem[]; nextCursor: string | null }

export type ProductDetail = ProductListItem & { options: ProductOption[] }

export const catalog = {
  products: (cursor?: string) =>
    call<ProductPage>(cursor === undefined ? '/api/products' : `/api/products?cursor=${encodeURIComponent(cursor)}`),
  product: (id: string) => call<ProductDetail>(`/api/products/${encodeURIComponent(id)}`),
}

export function formatWon(amount: number): string {
  return `${amount.toLocaleString('ko-KR')}원`
}
