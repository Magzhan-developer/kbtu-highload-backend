-- SIS #3 step S1: puts back the two composite indexes from V1__create_schema.sql.
--   docker compose exec -T postgres psql -U blog -d blog -f /scripts/sis3/restore-feed-indexes.sql
\timing on
CREATE INDEX IF NOT EXISTS idx_posts_author_feed ON posts (author_id, created_at DESC, id DESC);
CREATE INDEX IF NOT EXISTS idx_comments_post_feed ON comments (post_id, created_at DESC, id DESC);
ANALYZE posts;
ANALYZE comments;
