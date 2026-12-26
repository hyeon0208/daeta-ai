ALTER TABLE sentence ADD COLUMN review_state VARCHAR(10) NOT NULL DEFAULT 'NONE';
ALTER TABLE sentence ADD COLUMN reported_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE sentence ADD CONSTRAINT ck_sentence_review_state CHECK (review_state IN ('NONE', 'REPORTED', 'KEPT', 'REMOVED'));

ALTER TABLE turn ADD COLUMN reported_at TIMESTAMP WITH TIME ZONE;

-- 신고 기능이 없을 때 운영자가 글만 바꿔 지운 문장.
UPDATE sentence SET review_state = 'REMOVED' WHERE text = '(지운 문장)';
UPDATE novel
SET last_writer_id = (
    SELECT s.writer_id FROM sentence s
    WHERE s.novel_id = novel.id AND s.review_state <> 'REMOVED'
    ORDER BY s.position DESC
    LIMIT 1
)
WHERE finished_at IS NULL AND id IN (SELECT novel_id FROM sentence WHERE review_state = 'REMOVED');
