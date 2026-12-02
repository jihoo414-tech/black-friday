-- 카탈로그: 브랜드 (티켓 03)
CREATE TABLE brand
(
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    name       VARCHAR(100) NOT NULL, -- 앞뒤 공백을 지우고 저장한다
    created_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY brand_name_uk (name)
);
