package kz.kbtu.blog.application;

/**
 * SIS #4 in-process events. Services publish them inside their transaction; listeners act
 * only after a successful commit (@TransactionalEventListener), so a rolled-back write never
 * evicts the cache or reaches Kafka.
 */
public final class BlogEvents {

    private BlogEvents() {
    }

    /** A post was updated or deleted, so its cached copy is stale. */
    public record PostChanged(long postId) {
    }

    /** A comment of this post was created or deleted, so its comment count changed. */
    public record CommentChanged(long postId) {
    }
}
