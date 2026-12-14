


INSERT IGNORE INTO member (username, password, name, role)
WITH RECURSIVE n AS (SELECT 1 AS i UNION ALL SELECT i + 1 FROM n WHERE i < 30)
SELECT CONCAT('user', LPAD(i, 2, '0')),
       '$2a$10$NVoiGbQTms7n8bJ2PZszWuUg7c333QXBefQL7fyD4EoslBooOBS4m',
       CONCAT('테스트', LPAD(i, 2, '0')), 'USER'
FROM n;


INSERT INTO posts (title, content, member_id, created_at, view_count, capacity, applied_count)
SELECT t.title, t.content, m.id, NOW(), 0, t.capacity, 0
FROM member m
JOIN (
    SELECT '[13주차] 모집글 D - 선착순 1명 특강' AS title, '단 1명만 모집합니다. 30명이 동시에 신청하면?' AS content, 1 AS capacity
    UNION ALL SELECT '[13주차] 모집글 E - 선착순 5명 스터디', '5명까지 모집합니다. 30명이 동시에 신청하면?', 5
    UNION ALL SELECT '[13주차] 모집글 F - 연습 (정원 30명)', '연습문제 1 : G 와 함께 신청합니다.', 30
    UNION ALL SELECT '[13주차] 모집글 G - 연습 (정원 30명)', '연습문제 1 : F 와 함께 신청합니다.', 30
) t
WHERE m.username = 'admin';


SELECT p.id, p.title, p.capacity AS 정원, p.applied_count AS 신청인원,
       (SELECT COUNT(*) FROM enrollments e WHERE e.post_id = p.id) AS 실제신청,
       (SELECT COUNT(*) - COUNT(DISTINCT e.member_id) FROM enrollments e WHERE e.post_id = p.id) AS 중복
FROM posts p
WHERE p.title LIKE '[13주차]%';







SHOW INDEX FROM enrollments WHERE Non_unique = 0 AND Key_name <> 'PRIMARY';
