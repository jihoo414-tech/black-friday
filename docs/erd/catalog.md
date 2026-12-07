# 카탈로그 모듈 ERD

상품 설명만 갖고 가격은 갖지 않는다. 정가는 가격 모듈의 `list_price`에 있다(ADR-007). 다른 모듈은 `product.id`(상품 ID)와 `product_option.id`(옵션 ID)를 외래 키 없이 값으로만 가리킨다.

```mermaid
erDiagram
    brand ||--o{ product : "브랜드가 파는 상품"
    product ||--|{ product_option : "최소 1개"

    brand {
        BIGINT id PK
        VARCHAR name UK "1~100자, 앞뒤 공백 제거"
        TIMESTAMP created_at
    }

    product {
        BIGINT id PK
        BIGINT brand_id FK
        VARCHAR name "1~200자, 앞뒤 공백 제거"
        TIMESTAMP created_at
    }

    product_option {
        BIGINT id PK
        BIGINT product_id FK "UK(product_id, color, size)"
        VARCHAR color "1~50자, 대소문자 구분(utf8mb4_bin)"
        VARCHAR size "1~50자, 대소문자 구분, 하나뿐이면 FREE"
    }
```
