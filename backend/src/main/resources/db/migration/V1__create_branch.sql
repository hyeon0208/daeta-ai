CREATE TABLE branch (
    id               UUID PRIMARY KEY,
    invite_code      VARCHAR(22) NOT NULL,
    name             VARCHAR(20) NOT NULL,
    last_activity_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at       TIMESTAMP NOT NULL,
    updated_at       TIMESTAMP NOT NULL,
    CONSTRAINT uk_branch_invite_code UNIQUE (invite_code)
);

CREATE TABLE branch_member (
    id               UUID PRIMARY KEY,
    branch_id        UUID NOT NULL REFERENCES branch (id),
    nickname         VARCHAR(10) NOT NULL,
    nickname_key     VARCHAR(255) NOT NULL,
    owner            BOOLEAN NOT NULL,
    token_hash       VARCHAR(64) NOT NULL,
    age_confirmed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    joined_at        TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at       TIMESTAMP NOT NULL,
    updated_at       TIMESTAMP NOT NULL,
    CONSTRAINT uk_branch_member_nickname UNIQUE (branch_id, nickname_key),
    CONSTRAINT uk_branch_member_token UNIQUE (token_hash)
);
