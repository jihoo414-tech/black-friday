-- Spring Modulith 2.2 이벤트 발행 기록 (ADR-006 아웃박스). spring-modulith-events-jdbc v2 schema-mysql.sql 기준
CREATE TABLE event_publication
(
    id                     BINARY(16)    NOT NULL,
    listener_id            VARCHAR(512)  NOT NULL,
    event_type             VARCHAR(512)  NOT NULL,
    serialized_event       VARCHAR(4000) NOT NULL,
    publication_date       TIMESTAMP(6)  NOT NULL,
    completion_date        TIMESTAMP(6)  NULL,
    status                 VARCHAR(20),
    completion_attempts    INT           NOT NULL,
    last_resubmission_date TIMESTAMP(6)  NULL,
    PRIMARY KEY (id),
    INDEX event_publication_by_completion_date_idx (completion_date)
);
