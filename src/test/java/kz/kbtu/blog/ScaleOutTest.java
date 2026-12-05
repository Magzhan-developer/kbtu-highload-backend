package kz.kbtu.blog;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import kz.kbtu.blog.application.CommentService;
import kz.kbtu.blog.application.CommentView;
import kz.kbtu.blog.application.PostService;
import kz.kbtu.blog.application.PostView;
import kz.kbtu.blog.persistence.PostStatsRepository;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.test.context.TestPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.kafka.ConfluentKafkaContainer;

/** SIS #4: Redis cache-aside and the Kafka comment counter against real Redis and Kafka. */
@TestPropertySource(properties = {"app.cache.enabled=true", "app.events.enabled=true"})
class ScaleOutTest extends AbstractIntegrationTest {

    @ServiceConnection(name = "redis")
    static final GenericContainer<?> REDIS = new GenericContainer<>("redis:7").withExposedPorts(6379);

    @ServiceConnection
    static final ConfluentKafkaContainer KAFKA = new ConfluentKafkaContainer("confluentinc/cp-kafka:7.6.1");

    static {
        REDIS.start();
        KAFKA.start();
    }

    @Autowired
    PostService postService;

    @Autowired
    CommentService commentService;

    @Autowired
    PostStatsRepository stats;

    @Autowired
    StringRedisTemplate redis;

    @Test
    void getCachesThePostAndAnUpdateEvictsIt() {
        PostView post = postService.create(ALICE, newKey(), "Title", "Content");
        assertThat(redis.hasKey("post:" + post.id())).isFalse();

        assertThat(postService.get(post.id())).isEqualTo(post);
        assertThat(redis.hasKey("post:" + post.id())).isTrue();
        // Served from Redis: the row changed in PostgreSQL, but the cached copy is still returned.
        jdbc.update("UPDATE posts SET title = 'changed behind the cache' WHERE id = ?", post.id());
        assertThat(postService.get(post.id()).title()).isEqualTo("Title");

        postService.update(ALICE, post.id(), "New title", "Content");
        assertThat(redis.hasKey("post:" + post.id())).isFalse();
        assertThat(postService.get(post.id()).title()).isEqualTo("New title");
    }

    @Test
    void commentCountIsMaintainedAsynchronouslyThroughKafka() {
        PostView post = postService.create(ALICE, newKey(), "Title", "Content");
        assertThat(postService.commentCount(post.id())).isZero();

        CommentView first = commentService.create(BOB, newKey(), post.id(), "one");
        commentService.create(BOB, newKey(), post.id(), "two");
        awaitCommentCount(post.id(), 2);

        commentService.delete(BOB, first.id());
        awaitCommentCount(post.id(), 1);

        // A redelivered event must not change the result: the consumer recomputes, not adds.
        stats.recomputeCommentCount(post.id());
        stats.recomputeCommentCount(post.id());
        assertThat(postService.commentCount(post.id())).isEqualTo(1);
    }

    private void awaitCommentCount(long postId, long expected) {
        Awaitility.await().atMost(Duration.ofSeconds(30))
                .until(() -> postService.commentCount(postId) == expected);
    }
}
