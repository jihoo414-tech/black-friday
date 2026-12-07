-- 가격: 정가. 상품마다 하나, 이력 없음 (티켓 03, ADR-007)
CREATE TABLE list_price
(
    product_id BIGINT NOT NULL, -- 카탈로그 상품 ID. 모듈 사이라 외래 키는 걸지 않는다
    amount     BIGINT NOT NULL, -- 원 단위
    PRIMARY KEY (product_id),
    CONSTRAINT list_price_amount_positive CHECK (amount > 0)
);
