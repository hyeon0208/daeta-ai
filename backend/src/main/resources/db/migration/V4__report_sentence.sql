ALTER TABLE sentence ADD COLUMN review_state VARCHAR(10) NOT NULL DEFAULT 'NONE';
ALTER TABLE sentence ADD COLUMN reported_at TIMESTAMP WITH TIME ZONE;
ALTER TABLE sentence ADD CONSTRAINT ck_sentence_review_state CHECK (review_state IN ('NONE', 'REPORTED', 'KEPT', 'REMOVED'));

ALTER TABLE turn ADD COLUMN reported_at TIMESTAMP WITH TIME ZONE;

-- 신고 기능이 없을 때 운영자가 글만 바꿔 지운 문장.
UPDATE sentence SET review_state = 'REMOVED' WHERE text = '(지운 문장)';
