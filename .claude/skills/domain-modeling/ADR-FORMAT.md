# ADR Format

ADRs live in `docs/adr/` and use sequential numbering: `ADR-001-slug.md`, `ADR-002-slug.md`, etc. The slug is short kebab-case English (e.g. `ADR-001-modular-monolith.md`).

Create the `docs/adr/` directory lazily: only when the first ADR is needed.

Write ADRs in Korean. They are read by people (reviewers, interviewers), so keep them readable: tables and short sentences, one page at most.

## Template

```md
# ADR-{NNN}. {결정을 한 줄로}

| 항목 | 내용 |
|---|---|
| 상태 | 제안됨 / 승인됨 / 대체됨 (ADR-NNN) |
| 날짜 | YYYY-MM-DD |
| 관련 | PRD 요구사항 ID, 관련 ADR |

## 맥락
{왜 이 결정이 필요한가. 관련 PRD 요구사항과 제약. 3~5문장.}

## 고려한 대안
| 기준 | A. ... | B. ... | C. ... |
|---|---|---|---|
| {판단 기준 1} | | | |
| {판단 기준 2} | | | |

{각 대안의 핵심 장단점을 1~2줄씩.}

## 결정
**{선택한 대안}**을 택한다. {핵심 근거 2~3개.}

## 결과
- **장점**: {이 결정으로 얻는 것}
- **단점**: {감수하는 것}
- **후속 과제**: {이 결정 때문에 생기는 할 일, 측정할 것}
```

## Rules

- **고려한 대안** is always required, with at least two alternatives compared on the same criteria.
- The user makes the final decision. Present a recommendation with reasons, then wait for the user's choice before writing **결정**.
- Once accepted, an ADR is not edited. If the decision changes, write a new ADR and mark the old one `대체됨 (ADR-NNN)`.

## Numbering

Scan `docs/adr/` for the highest existing number and increment by one.

## When to write an ADR

Every ADR candidate listed in `docs/PRD.md` section 9 gets an ADR.

For other decisions, offer an ADR when all three are true:

1. **Hard to reverse**: the cost of changing your mind later is meaningful
2. **Surprising without context**: a future reader will look at the code and wonder "why did they do it this way?"
3. **The result of a real trade-off**: there were genuine alternatives and you picked one for specific reasons

### What qualifies

- **Architectural shape.** "We're using a modular monolith."
- **Integration patterns between contexts.** "Ordering and Inventory communicate via domain events, not direct calls."
- **Technology choices that carry lock-in.** Database, message bus, auth provider, deployment target.
- **Boundary and scope decisions.** "Price is owned by the Pricing context; other contexts reference products by ID only."
- **Deliberate deviations from the obvious path.** Anything where a reasonable reader would assume the opposite.
- **Constraints not visible in the code.**
- **Rejected alternatives when the rejection is non-obvious.**
