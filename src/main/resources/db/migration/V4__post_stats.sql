-- SIS #4: denormalised comment counter, maintained asynchronously from Kafka events.
-- A separate table keeps the counter's frequent updates away from the posts rows.
CREATE TABLE post_stats (
    post_id       BIGINT      PRIMARY KEY REFERENCES posts (id) ON DELETE CASCADE,
    comment_count BIGINT      NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL
);
