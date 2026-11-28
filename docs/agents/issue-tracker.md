# 이슈 트래커: 로컬 마크다운

이 저장소의 이슈와 명세는 `.scratch/` 아래 마크다운 파일로 관리합니다.

## 규칙

- 기능 하나에 디렉터리 하나: `.scratch/<feature-slug>/`
- 명세는 `.scratch/<feature-slug>/spec.md`
- 구현 이슈는 티켓마다 파일 하나로 `.scratch/<feature-slug>/issues/<NN>-<slug>.md`에 둡니다. 번호는 `01`부터 매기고, 티켓을 한 파일에 몰아 쓰지 않습니다.
- 트리아지 상태는 각 이슈 파일 상단의 `Status:` 줄에 적습니다(역할 문자열은 `triage-labels.md` 참고).
- 댓글과 대화 기록은 파일 맨 아래 `## Comments` 제목 밑에 이어 붙입니다.

## 스킬이 "이슈 트래커에 올려라"라고 할 때

`.scratch/<feature-slug>/` 아래 새 파일을 만듭니다. 디렉터리가 없으면 함께 만듭니다.

## 스킬이 "관련 티켓을 가져와라"라고 할 때

지정된 경로의 파일을 읽습니다. 보통 사용자가 경로나 이슈 번호를 직접 알려줍니다.

## 길찾기(wayfinding) 작업

`/wayfinder`가 사용합니다. **지도(map)**는 파일 하나이고, 티켓마다 **자식(child)** 파일이 하나씩 있습니다.

- **지도**: `.scratch/<effort>/map.md` (Notes / Decisions-so-far / Fog 본문)
- **자식 티켓**: `.scratch/<effort>/issues/NN-<slug>.md`. 번호는 `01`부터, 본문에 질문을 씁니다. `Type:` 줄에 티켓 유형(`research`/`prototype`/`grilling`/`task`)을, `Status:` 줄에 `claimed`/`resolved`를 적습니다.
- **차단 관계**: 상단에 `Blocked by: NN, NN` 줄을 둡니다. 나열된 파일이 모두 `resolved`이면 차단이 풀립니다.
- **프론티어**: `.scratch/<effort>/issues/`에서 열려 있고, 차단되지 않았고, 아무도 맡지 않은 파일을 찾습니다. 번호가 가장 작은 것부터 처리합니다.
- **맡기(claim)**: 작업 전에 `Status: claimed`로 바꾸고 저장합니다.
- **해결(resolve)**: `## Answer` 제목 밑에 답을 붙이고 `Status: resolved`로 바꾼 뒤, `map.md`의 Decisions-so-far에 요지와 링크를 추가합니다.
