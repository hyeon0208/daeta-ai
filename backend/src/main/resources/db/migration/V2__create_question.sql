CREATE TABLE question (
    id            UUID PRIMARY KEY,
    branch_id     UUID NOT NULL REFERENCES branch (id),
    asker_id      UUID NOT NULL REFERENCES branch_member (id),
    text          VARCHAR(300) NOT NULL,
    department    VARCHAR(20) NOT NULL,
    reveal_delay  VARCHAR(20) NOT NULL,
    asked_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    substitute_id UUID REFERENCES branch_member (id),
    claimed_at    TIMESTAMP WITH TIME ZONE,
    answer_text   VARCHAR(1000),
    answered_at   TIMESTAMP WITH TIME ZONE,
    reveal_at     TIMESTAMP WITH TIME ZONE,
    created_at    TIMESTAMP NOT NULL,
    updated_at    TIMESTAMP NOT NULL
);

CREATE INDEX ix_question_branch_asked_at ON question (branch_id, asked_at);

CREATE TABLE guess (
    id          UUID PRIMARY KEY,
    question_id UUID NOT NULL REFERENCES question (id),
    guesser_id  UUID NOT NULL REFERENCES branch_member (id),
    picked_id   UUID NOT NULL REFERENCES branch_member (id),
    created_at  TIMESTAMP NOT NULL,
    updated_at  TIMESTAMP NOT NULL,
    CONSTRAINT uk_guess_once UNIQUE (question_id, guesser_id)
);
