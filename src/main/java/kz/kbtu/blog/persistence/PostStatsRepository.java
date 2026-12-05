package kz.kbtu.blog.persistence;

import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

/** SIS #4: comment counters, written by the Kafka consumer and read by GET /posts/{id}/stats. */
@Repository
public class PostStatsRepository {

    private final JdbcTemplate jdbc;

    public PostStatsRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /**
     * Sets the count to the real number of comments. Idempotent, so duplicate or reordered
     * events are harmless. The count is an index-only scan of idx_comments_post_feed. A post
     * that was deleted meanwhile matches no row and is skipped.
     */
    public void recomputeCommentCount(long postId) {
        jdbc.update("""
                INSERT INTO post_stats (post_id, comment_count, updated_at)
                SELECT p.id, (SELECT count(*) FROM comments c WHERE c.post_id = p.id), now()
                FROM posts p WHERE p.id = ?
                ON CONFLICT (post_id) DO UPDATE
                SET comment_count = EXCLUDED.comment_count, updated_at = EXCLUDED.updated_at
                """, postId);
    }

    public Optional<Long> findCommentCount(long postId) {
        return jdbc.queryForList("SELECT comment_count FROM post_stats WHERE post_id = ?", Long.class, postId)
                .stream().findFirst();
    }
}
