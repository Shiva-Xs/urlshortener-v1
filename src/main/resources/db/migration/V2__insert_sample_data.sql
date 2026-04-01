-- Seed user: testuser@gmail.com / testuser@123
INSERT INTO users (email, password, name)
VALUES ('testuser@gmail.com', '$2a$10$fCi1MOxN.csMLyG/4.qfyuIJ83HnwizfrokLDh5e8zitzb5wyI2wO', 'Test User');

INSERT INTO short_urls (short_key, original_url, created_by, created_at, expires_at, is_private, click_count)
VALUES ('rs1Aed', 'https://spring.io/guides/gs/spring-boot',              1, TIMESTAMPTZ '2024-07-15 00:00:00+00', NULL, FALSE, 0),
       ('hujfDf', 'https://spring.io/guides/gs/rest-service',             1, TIMESTAMPTZ '2024-07-16 00:00:00+00', NULL, FALSE, 0),
       ('ertcbn', 'https://spring.io/guides/gs/accessing-data-jpa',       1, TIMESTAMPTZ '2024-07-17 00:00:00+00', NULL, FALSE, 0),
       ('edfrtg', 'https://spring.io/guides/gs/securing-web',             1, TIMESTAMPTZ '2024-07-18 00:00:00+00', NULL, TRUE,  0),
       ('vbgtyh', 'https://docs.spring.io/spring-boot/docs/current/reference/htmlsingle', 1, TIMESTAMPTZ '2024-07-19 00:00:00+00', NULL, FALSE, 0),
       ('rtyfgb', 'https://docs.spring.io/spring-security/reference/index.html',          1, TIMESTAMPTZ '2024-07-25 00:00:00+00', NULL, FALSE, 0),
       ('6yfrd4', 'https://www.baeldung.com/spring-boot-security-autoconfiguration',      1, TIMESTAMPTZ '2024-07-28 00:00:00+00', NULL, FALSE, 0),
       ('r5t4tt', 'https://www.baeldung.com/spring-data-jpa-pagination-sorting',          1, TIMESTAMPTZ '2024-07-29 00:00:00+00', NULL, FALSE, 0);
