# 도메인 문서

엔지니어링 스킬이 코드베이스를 살펴볼 때 이 저장소의 도메인 문서를 어떻게 읽어야 하는지 정리합니다.

## 살펴보기 전에 읽을 것

- 저장소 루트의 **`GLOSSARY.md`**, 또는
- 루트에 **`GLOSSARY-MAP.md`**가 있으면 그 파일. 컨텍스트별 `GLOSSARY.md`를 가리키므로 주제와 관련된 것을 모두 읽습니다.
- **`docs/adr/`**: 작업할 영역에 해당하는 ADR을 읽습니다. 멀티 컨텍스트 저장소라면 `src/<context>/docs/adr/`의 컨텍스트별 결정도 확인합니다.

이 파일들이 없으면 **말없이 넘어갑니다**. 없다고 알리지도, 미리 만들자고 제안하지도 않습니다. 용어나 결정이 실제로 정해질 때 `/domain-modeling` 스킬(`/grill-with-docs`, `/improve-codebase-architecture`를 통해 호출됨)이 그때그때 만듭니다.

## 파일 구조

단일 컨텍스트 저장소(대부분의 저장소, 이 저장소도 해당):

```
/
├── GLOSSARY.md
├── docs/adr/
│   ├── ADR-001-event-sourced-orders.md
│   └── ADR-002-postgres-for-write-model.md
└── src/
```

멀티 컨텍스트 저장소(루트에 `GLOSSARY-MAP.md`가 있는 경우):

```
/
├── GLOSSARY-MAP.md
├── docs/adr/                          ← 시스템 전체 결정
└── src/
    ├── ordering/
    │   ├── GLOSSARY.md
    │   └── docs/adr/                  ← 컨텍스트별 결정
    └── billing/
        ├── GLOSSARY.md
        └── docs/adr/
```

## 용어집의 어휘를 쓴다

이슈 제목, 리팩터링 제안, 가설, 테스트 이름 등 결과물에서 도메인 개념을 부를 때는 `GLOSSARY.md`에 정의된 용어를 씁니다. 용어집이 피하라고 한 동의어로 바꿔 부르지 않습니다.

필요한 개념이 용어집에 없다면 신호입니다. 프로젝트가 쓰지 않는 말을 지어내고 있거나(다시 생각해 볼 것), 실제로 빈칸이 있는 것입니다(`/domain-modeling`용으로 메모해 둘 것).

## ADR과 충돌하면 알린다

결과물이 기존 ADR과 어긋나면 조용히 덮어쓰지 말고 드러내서 알립니다.

> _ADR-007(이벤트 소싱 주문)과 어긋나지만, 다음 이유로 다시 검토할 만합니다…_
