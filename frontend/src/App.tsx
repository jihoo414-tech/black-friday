import { useEffect, useState } from 'react'

type ApiResponse<T> = { success: boolean; data: T; error: { code: string; message: string } | null }
type ServerTime = { now: string }

// 걷는 뼈대: 화면 → Nginx → /api 가 끝까지 통하는지 보여 준다
export default function App() {
  const [now, setNow] = useState<string>()
  const [error, setError] = useState<string>()

  useEffect(() => {
    fetch('/api/server-time')
      .then((res) => {
        if (!res.ok) throw new Error(`HTTP ${res.status}`)
        return res.json() as Promise<ApiResponse<ServerTime>>
      })
      .then((body) => setNow(body.data.now))
      .catch((e: Error) => setError(e.message))
  }, [])

  return (
    <main>
      <h1>블랙프라이데이</h1>
      {error && <p role="alert">서버 시각을 불러오지 못했습니다: {error}</p>}
      {!error && <p>서버 시각: {now ? new Date(now).toLocaleString('ko-KR') : '불러오는 중…'}</p>}
    </main>
  )
}
