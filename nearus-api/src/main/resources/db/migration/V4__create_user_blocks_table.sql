
CREATE TABLE user_blocks (
    blocker_id BIGINT NOT NULL,
    blocked_id BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT pk_user_blocks
        PRIMARY KEY (blocker_id, blocked_id),

    CONSTRAINT fk_user_blocks_blocker
        FOREIGN KEY (blocker_id) REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_blocks_blocked
        FOREIGN KEY (blocked_id) REFERENCES users(id)
        ON DELETE CASCADE,

    CONSTRAINT chk_user_blocks_no_self_block
        CHECK (blocker_id <> blocked_id)
);

CREATE INDEX idx_user_blocks_blocked_id
    ON user_blocks(blocked_id);
