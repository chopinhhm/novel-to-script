DROP TABLE IF EXISTS novel_record;

CREATE TABLE novel_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    original_text CLOB NOT NULL,
    script_text CLOB NOT NULL,
    roles VARCHAR(1000),
    scenes VARCHAR(1000),
    analysis_summary VARCHAR(2000),
    engine_name VARCHAR(100),
    confidence_score INT DEFAULT 0,
    dialogue_count INT DEFAULT 0,
    narration_count INT DEFAULT 0,
    create_time TIMESTAMP NOT NULL
);
