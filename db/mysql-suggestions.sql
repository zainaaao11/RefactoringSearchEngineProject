CREATE TABLE IF NOT EXISTS search_suggestions (
    id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
    query_text LONGTEXT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_as_cs NOT NULL,
    query_key BINARY(32) GENERATED ALWAYS AS (UNHEX(SHA2(query_text, 256))) STORED,
    PRIMARY KEY (id),
    UNIQUE KEY unique_suggestion (query_key)
) ENGINE=InnoDB;
