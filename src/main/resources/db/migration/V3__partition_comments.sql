-- SIS #3: comments becomes a table hash-partitioned by post_id.
--
-- Every comment query in the workload filters by post_id (list, insert, cascade from posts),
-- so the planner prunes to one of 8 partitions. Each partition has its own, 8x smaller
-- indexes, and VACUUM/ANALYZE/REINDEX work one partition at a time.
--
-- Existing rows are copied, so this also upgrades a seeded database (about 1 minute for
-- 3M comments). Flyway runs the whole file in one transaction.

ALTER TABLE comments RENAME TO comments_unpartitioned;
-- Index and constraint names are unique per schema, so free them for the new table.
ALTER TABLE comments_unpartitioned RENAME CONSTRAINT comments_pkey TO comments_unpartitioned_pkey;
ALTER INDEX idx_comments_post_feed RENAME TO idx_comments_unpartitioned_post_feed;

-- Identity columns on partitioned tables need PostgreSQL 17.
CREATE TABLE comments (
    id         BIGINT GENERATED ALWAYS AS IDENTITY,
    post_id    BIGINT      NOT NULL REFERENCES posts (id) ON DELETE CASCADE,
    user_id    BIGINT      NOT NULL REFERENCES users (id),
    content    TEXT        NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
) PARTITION BY HASH (post_id);

CREATE TABLE comments_p0 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 0);
CREATE TABLE comments_p1 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 1);
CREATE TABLE comments_p2 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 2);
CREATE TABLE comments_p3 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 3);
CREATE TABLE comments_p4 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 4);
CREATE TABLE comments_p5 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 5);
CREATE TABLE comments_p6 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 6);
CREATE TABLE comments_p7 PARTITION OF comments FOR VALUES WITH (MODULUS 8, REMAINDER 7);

-- Loading before indexing is faster than maintaining the indexes row by row.
INSERT INTO comments (id, post_id, user_id, content, created_at, updated_at)
OVERRIDING SYSTEM VALUE
SELECT id, post_id, user_id, content, created_at, updated_at FROM comments_unpartitioned;

SELECT setval(pg_get_serial_sequence('comments', 'id'), coalesce(max(id), 0) + 1, false) FROM comments;

-- A unique key on a partitioned table must contain the partition key. id comes first so
-- that update/delete by id alone can still use it (one probe per partition).
ALTER TABLE comments ADD PRIMARY KEY (id, post_id);
CREATE INDEX idx_comments_post_feed ON comments (post_id, created_at DESC, id DESC);

DROP TABLE comments_unpartitioned;

ANALYZE comments;
