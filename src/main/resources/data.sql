-- =========================================================
-- USER 더미 데이터 (중복 email 있으면 삽입 안 함)
-- =========================================================
INSERT INTO user (email, name, password, created_at)
SELECT 'test@example.com', '테스트유저', '1234', NOW()
    WHERE NOT EXISTS (
    SELECT 1 FROM user WHERE email = 'test@example.com'
);

-- =========================================================
-- NOTE 더미 데이터 (유저 존재 시에만 생성)
-- =========================================================
INSERT INTO note (title, content_html, user_id, created_at, updated_at)
SELECT '테스트 노트 1', '<p>더미 내용입니다</p>', id, NOW(), NOW()
FROM user
WHERE email = 'test@example.com'
  AND NOT EXISTS (SELECT 1 FROM note WHERE title = '테스트 노트 1');

INSERT INTO note (title, content_html, user_id, created_at, updated_at)
SELECT '테스트 노트 2', '<p>두번째 더미 내용입니다</p>', id, NOW(), NOW()
FROM user
WHERE email = 'test@example.com'
  AND NOT EXISTS (SELECT 1 FROM note WHERE title = '테스트 노트 2');

-- =========================================================
-- NOTE_KEYWORD 더미 데이터
-- =========================================================
INSERT INTO note_keyword (note_id, keyword_text, start_offset, end_offset, created_at)
SELECT n.id, 'AI', 0, 2, NOW()
FROM note n
         JOIN user u ON n.user_id = u.id
WHERE u.email = 'test@example.com'
  AND n.title = '테스트 노트 1'
  AND NOT EXISTS (SELECT 1 FROM note_keyword WHERE keyword_text = 'AI');

INSERT INTO note_keyword (note_id, keyword_text, start_offset, end_offset, created_at)
SELECT n.id, 'Spring', 5, 11, NOW()
FROM note n
         JOIN user u ON n.user_id = u.id
WHERE u.email = 'test@example.com'
  AND n.title = '테스트 노트 1'
  AND NOT EXISTS (SELECT 1 FROM note_keyword WHERE keyword_text = 'Spring');

INSERT INTO note_keyword (note_id, keyword_text, start_offset, end_offset, created_at)
SELECT n.id, 'Database', 3, 11, NOW()
FROM note n
         JOIN user u ON n.user_id = u.id
WHERE u.email = 'test@example.com'
  AND n.title = '테스트 노트 2'
  AND NOT EXISTS (SELECT 1 FROM note_keyword WHERE keyword_text = 'Database');

-- =========================================================
-- WRONG_KEYWORD 더미 데이터 (FK 안전하게 id 자동 조회)
-- =========================================================

-- AI
INSERT INTO frequently_wrong_keyword (keyword_id, wrong_count, is_active, consecutive_correct, user_id)
SELECT nk.id, 3, TRUE, 0, u.id
FROM note_keyword nk
         JOIN note n ON nk.note_id = n.id
         JOIN user u ON n.user_id = u.id
WHERE nk.keyword_text = 'AI'
  AND u.email = 'test@example.com'
  AND NOT EXISTS (SELECT 1 FROM frequently_wrong_keyword WHERE keyword_id = nk.id);

-- Spring
INSERT INTO frequently_wrong_keyword (keyword_id, wrong_count, is_active, consecutive_correct, user_id)
SELECT nk.id, 1, TRUE, 0, u.id
FROM note_keyword nk
         JOIN note n ON nk.note_id = n.id
         JOIN user u ON n.user_id = u.id
WHERE nk.keyword_text = 'Spring'
  AND u.email = 'test@example.com'
  AND NOT EXISTS (SELECT 1 FROM frequently_wrong_keyword WHERE keyword_id = nk.id);

-- Database
INSERT INTO frequently_wrong_keyword (keyword_id, wrong_count, is_active, consecutive_correct, user_id)
SELECT nk.id, 5, TRUE, 0, u.id
FROM note_keyword nk
         JOIN note n ON nk.note_id = n.id
         JOIN user u ON n.user_id = u.id
WHERE nk.keyword_text = 'Database'
  AND u.email = 'test@example.com'
  AND NOT EXISTS (SELECT 1 FROM frequently_wrong_keyword WHERE keyword_id = nk.id);
