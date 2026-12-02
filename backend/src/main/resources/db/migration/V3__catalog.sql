-- 카탈로그: 브랜드 (티켓 03)
CREATE TABLE brand
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL, -- 앞뒤 공백을 지우고 저장한다
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY brand_name_uk (name)
);

-- 카탈로그: 상품. 가격은 가격 모듈의 list_price에 있다 (ADR-007)
CREATE TABLE product
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    brand_id   BIGINT       NOT NULL,
    name       VARCHAR(200) NOT NULL, -- 앞뒤 공백을 지우고 저장한다
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT product_brand_fk FOREIGN KEY (brand_id) REFERENCES brand (id)
);

-- 옵션: 색상 하나와 사이즈 하나의 조합. 등록 후 바뀌지 않는다
CREATE TABLE product_option
(
    id         BIGINT      NOT NULL AUTO_INCREMENT,
    product_id BIGINT      NOT NULL,
    color      VARCHAR(50) NOT NULL COLLATE utf8mb4_bin, -- 대소문자를 구분해 자바의 중복 검사와 맞춘다
    size       VARCHAR(50) NOT NULL COLLATE utf8mb4_bin, -- 사이즈가 하나뿐이면 FREE
    PRIMARY KEY (id),
    UNIQUE KEY product_option_product_id_color_size_uk (product_id, color, size),
    CONSTRAINT product_option_product_fk FOREIGN KEY (product_id) REFERENCES product (id)
);
