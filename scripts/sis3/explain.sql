-- SIS #3: EXPLAIN (ANALYZE, BUFFERS) for every query of the benchmark workload, with the
-- same SQL the repositories send. Save the output per step, for example:
--   docker compose exec -T postgres psql -U blog -d blog -f /scripts/sis3/explain.sql > benchmark-results/sis3/explain-s0.txt
-- ANALYZE really runs the query, so the writes are wrapped in a rolled-back transaction.
-- Each query runs once unmeasured first, so the plans show warm-cache timings.

\set QUIET on
\pset pager off

-- Worst cases on purpose: the author with most posts and the post with most comments.
SELECT author_id AS author FROM posts GROUP BY author_id ORDER BY count(*) DESC LIMIT 1 \gset
SELECT post_id AS hot_post FROM comments GROUP BY post_id ORDER BY count(*) DESC LIMIT 1 \gset
SELECT max(id) / 2 AS any_post FROM posts \gset
\echo author=:author hot_post=:hot_post any_post=:any_post

\echo
\echo ===== Indexes =====
-- A partitioned index stores nothing itself, so its size is the sum over its partitions.
SELECT tablename, indexname,
       pg_size_pretty(coalesce((SELECT sum(pg_relation_size(relid)) FROM pg_partition_tree(indexname::regclass)),
                               pg_relation_size(indexname::regclass))) AS size
FROM pg_indexes WHERE schemaname = 'public' AND tablename IN ('posts', 'comments')
ORDER BY tablename, indexname;

\echo ===== GetPost (PostRepository.findById) =====
SELECT * FROM posts WHERE id = :any_post \g /dev/null
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF) SELECT * FROM posts WHERE id = :any_post;

\echo ===== GetAuthorPosts first page (PostRepository.findFirstFeedPage) =====
SELECT * FROM posts WHERE author_id = :author ORDER BY created_at DESC, id DESC LIMIT 21 \g /dev/null
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF)
SELECT * FROM posts WHERE author_id = :author ORDER BY created_at DESC, id DESC LIMIT 21;

\echo ===== GetAuthorPosts next page (PostRepository.findFeedPageAfter) =====
SELECT created_at AS cursor_ts, id AS cursor_id FROM posts WHERE author_id = :author
ORDER BY created_at DESC, id DESC OFFSET 100 LIMIT 1 \gset
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF)
SELECT * FROM posts WHERE author_id = :author AND (created_at, id) < (:'cursor_ts', :cursor_id)
ORDER BY created_at DESC, id DESC LIMIT 21;

\echo ===== GetComments first page (CommentRepository.findFirstPage) =====
SELECT * FROM comments WHERE post_id = :hot_post ORDER BY created_at DESC, id DESC LIMIT 21 \g /dev/null
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF)
SELECT * FROM comments WHERE post_id = :hot_post ORDER BY created_at DESC, id DESC LIMIT 21;

\echo ===== CreatePost (INSERT, rolled back) =====
BEGIN;
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF)
INSERT INTO posts (author_id, title, content, created_at, updated_at)
VALUES (:author, 'explain', repeat('x', 1000), now(), now());
ROLLBACK;

\echo ===== CreateComment (INSERT, rolled back; includes the FK checks) =====
BEGIN;
EXPLAIN (ANALYZE, BUFFERS, COSTS OFF)
INSERT INTO comments (post_id, user_id, content, created_at, updated_at)
VALUES (:hot_post, :author, repeat('x', 200), now(), now());
ROLLBACK;
