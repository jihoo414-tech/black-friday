# 개발 컨벤션

- **브랜치**: GitHub Flow. `main` + 작업 브랜치 `타입/티켓번호-설명` (예: `feat/07-order-reserve`)
- **커밋**: Conventional Commits. `타입(모듈): 한국어 설명` (예: `feat(order): 품절이면 주문 전체를 실패시킨다`)
- **타입**: `feat` `fix` `refactor` `test` `docs` `chore` `perf`
- **합치기**: 티켓 하나 = 브랜치 하나, `main`에 스쿼시 머지. 테스트와 모듈 경계 검사가 통과해야 합친다. 머지 전 그 티켓 파일의 `Status:`를 `resolved`로 바꿔 같은 PR에 넣는다
- **ERD**: 모듈별로 `docs/erd/<모듈>.md`에 Mermaid로, 그 모듈의 테이블을 만드는 티켓에서 함께 그린다. 모듈 사이는 외래 키 없이 ID로만 참조한다
