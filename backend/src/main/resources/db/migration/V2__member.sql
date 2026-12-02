-- 회원과 재발급 토큰 (ADR-011)
CREATE TABLE member
(
    id            BIGINT       NOT NULL AUTO_INCREMENT,
    email         VARCHAR(255) NOT NULL, -- 저장 전에 소문자로 바꾼다
    password_hash VARCHAR(100) NOT NULL, -- BCrypt(60자). 알고리즘 교체 여유
    role          VARCHAR(20)  NOT NULL, -- CUSTOMER, OPERATOR
    created_at    TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY member_email_uk (email)
);

-- 기기마다 한 행. 원문이 아니라 SHA-256 해시만 저장한다
CREATE TABLE refresh_token
(
    token_hash CHAR(64)     NOT NULL,
    member_id  BIGINT       NOT NULL,
    expires_at TIMESTAMP(6) NOT NULL,
    PRIMARY KEY (token_hash),
    CONSTRAINT refresh_token_member_fk FOREIGN KEY (member_id) REFERENCES member (id)
);
