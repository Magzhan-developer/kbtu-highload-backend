-- SIS #3 step S0 ("before"): the naive schema, with only the indexes PRIMARY KEY and UNIQUE
-- create automatically. This is what a first ORM-generated schema usually looks like.
--   docker compose exec -T postgres psql -U blog -d blog -f /scripts/sis3/drop-feed-indexes.sql
-- Undo with restore-feed-indexes.sql. Only valid before V3 (comments not partitioned yet).
DROP INDEX IF EXISTS idx_posts_author_feed;
DROP INDEX IF EXISTS idx_comments_post_feed;
