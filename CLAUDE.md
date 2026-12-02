## 개발 컨벤션

브랜치, 커밋, 머지, ERD 규칙은 `docs/conventions.md` 참고.

## Agent skills

### 이슈 트래커

이슈는 `.scratch/<feature>/` 아래 로컬 마크다운 파일로 관리합니다. `docs/agents/issue-tracker.md` 참고.

### 트리아지 라벨

기본 라벨 다섯 개(`needs-triage`, `needs-info`, `ready-for-agent`, `ready-for-human`, `wontfix`)를 그대로 씁니다. `docs/agents/triage-labels.md` 참고.

### 도메인 문서

단일 컨텍스트: 저장소 루트에 `GLOSSARY.md`와 `docs/adr/`를 하나씩 둡니다. `docs/agents/domain.md` 참고.

ADR을 쓰거나 고칠 때는 스킬의 `ADR-FORMAT.md` 대신 `docs/agents/adr.md`를 따릅니다.
