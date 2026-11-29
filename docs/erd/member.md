# 회원 모듈 ERD

다른 모듈은 `member.id`(고객 ID)를 외래 키 없이 값으로만 가리킨다.

```mermaid
erDiagram
    member ||--o{ refresh_token : "기기마다 하나"

    member {
        BIGINT id PK
        VARCHAR email UK "소문자로 저장"
        VARCHAR password_hash "BCrypt"
        VARCHAR role "CUSTOMER, OPERATOR"
        TIMESTAMP created_at
    }

    refresh_token {
        CHAR token_hash PK "SHA-256, 원문은 저장하지 않음"
        BIGINT member_id FK
        TIMESTAMP expires_at "발급 후 7일"
    }
```
