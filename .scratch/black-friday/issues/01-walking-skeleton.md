# 01: 걷는 뼈대

**What to build:** `docker compose up` 한 번으로 Nginx가 React 화면과 `/api`를 같은 도메인으로 내보내고, Spring 앱이 MySQL과 Redis에 연결된 상태로 뜬다. 화면에서 API를 불러 응답을 보여 주는 가장 얇은 한 줄이 끝까지 통한다. 이후 모든 티켓이 쓸 HTTP 테스트 하네스와 테스트 전용 시각 설정, 모듈 경계 검사가 함께 돌아간다.

**Blocked by:** None (can start immediately)

**Status:** ready-for-agent

- [x] Java 21 + Spring Boot + Spring Modulith 앱이 뜨고, 명세의 모듈 10개(가격, 재고, 쿠폰, 주문, 장바구니, 결제, 판매 집계, 카탈로그, 대기열, 회원)가 빈 모듈로 존재한다 (ADR-001, 002, 008)
- [x] Spring Modulith 모듈 경계 검사 테스트가 통과한다
- [x] Docker Compose 하나로 Nginx, Spring 앱, MySQL 8, Redis가 뜬다 (ADR-013)
- [x] React + Vite + TypeScript 화면이 Nginx에서 제공되고, 같은 도메인의 `/api`를 불러 응답을 보여 준다 (ADR-012)
- [x] 실제 앱 + MySQL + Redis를 테스트용 컨테이너로 띄우고 HTTP API를 호출하는 테스트 하네스가 있다
- [x] 테스트 환경에서만 열리는 시각 설정 API로 서버 시각을 정할 수 있고, 운영 환경에서는 열리지 않는다
- [x] README의 안내만으로 로컬 실행이 된다 (P-3)
