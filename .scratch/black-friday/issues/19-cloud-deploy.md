# 19: 클라우드 배포

**What to build:** 로컬과 같은 Compose 파일로 VM 한 대에 배포해, 외부 URL에서 HTTPS로 접속할 수 있다. 이후 티켓은 끝날 때마다 배포 환경에서 확인할 수 있다.

**Blocked by:** 01 걷는 뼈대

**Status:** ready-for-agent

- [ ] 클라우드 제공자와 VM 사양을 정한다 (ADR-013 후속 과제)
- [ ] 로컬과 같은 Compose 파일로 VM에 배포된다
- [ ] 외부 URL에서 HTTPS로 화면과 `/api`에 접속된다 (DEP-1)
- [ ] 배포 환경에서는 테스트 전용 시각 설정 API가 열리지 않는다
- [ ] 다시 배포하는 방법이 README에 있다
