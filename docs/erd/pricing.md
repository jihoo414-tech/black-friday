# 가격 모듈 ERD

`list_price.product_id`는 카탈로그의 `product.id`를 외래 키 없이 값으로 가리킨다. 상품마다 정가는 하나이고 이력은 없다. 판매가는 저장하지 않고 조회할 때 계산한다(ADR-007).

```mermaid
erDiagram
    list_price {
        BIGINT product_id PK "카탈로그 상품 ID"
        BIGINT amount "원 단위, 1 이상(CHECK)"
    }
```
