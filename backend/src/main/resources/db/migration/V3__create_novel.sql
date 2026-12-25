CREATE TABLE writer (
    id              UUID PRIMARY KEY,
    token_hash      VARCHAR(64) NOT NULL,
    last_visited_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL,
    CONSTRAINT uk_writer_token UNIQUE (token_hash)
);

CREATE TABLE novel (
    id              UUID PRIMARY KEY,
    filled_length   INTEGER NOT NULL,
    held_until      TIMESTAMP WITH TIME ZONE,
    last_writer_id  UUID REFERENCES writer (id),
    finished_at     TIMESTAMP WITH TIME ZONE,
    writer_count    INTEGER,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);

CREATE INDEX ix_novel_finished_at ON novel (finished_at, id);

CREATE TABLE turn (
    id              UUID PRIMARY KEY,
    novel_id        UUID NOT NULL REFERENCES novel (id),
    writer_id       UUID NOT NULL REFERENCES writer (id),
    ends_at         TIMESTAMP WITH TIME ZONE NOT NULL,
    written_at      TIMESTAMP WITH TIME ZONE,
    released_at     TIMESTAMP WITH TIME ZONE,
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL
);

CREATE INDEX ix_turn_writer_ends_at ON turn (writer_id, ends_at);

CREATE TABLE sentence (
    id              UUID PRIMARY KEY,
    novel_id        UUID NOT NULL REFERENCES novel (id),
    position        INTEGER NOT NULL,
    text            VARCHAR(160) NOT NULL,
    turn_id         UUID REFERENCES turn (id),
    writer_id       UUID REFERENCES writer (id),
    created_at      TIMESTAMP NOT NULL,
    updated_at      TIMESTAMP NOT NULL,
    CONSTRAINT uk_sentence_position UNIQUE (novel_id, position),
    CONSTRAINT uk_sentence_turn UNIQUE (turn_id)
);

CREATE INDEX ix_sentence_writer ON sentence (writer_id);
