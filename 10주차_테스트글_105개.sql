




SET @author = (SELECT id FROM member WHERE username = 'admin');
SET SESSION cte_max_recursion_depth = 200;

INSERT INTO posts (title, content, member_id, created_at, view_count)
WITH RECURSIVE seq(n) AS (SELECT 1 UNION ALL SELECT n + 1 FROM seq WHERE n < 105)
SELECT CONCAT('테스트 글 ', n),
       CONCAT('페이징 확인용 ', n, '번째 글입니다.', IF(n % 8 = 0, ' 이번 주 스프링 스터디 모집 공지', '')),
       @author, NOW() - INTERVAL (106 - n) MINUTE, 0
FROM seq;


SELECT COUNT(*) FROM posts;



