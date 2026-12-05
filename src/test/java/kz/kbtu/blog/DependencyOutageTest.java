package kz.kbtu.blog;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import kz.kbtu.blog.application.CommentService;
import kz.kbtu.blog.application.PostService;
import kz.kbtu.blog.application.PostView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

/**
 * SIS #4 graceful degradation: Redis and Kafka are switched on but unreachable (nothing listens
 * on port 1). Requests must still succeed from PostgreSQL, and the circuit breakers must open.
 */
@TestPropertySource(properties = {
        "app.cache.enabled=true", "spring.data.redis.port=1",
        "app.events.enabled=true", "spring.kafka.bootstrap-servers=localhost:1",
        "spring.kafka.admin.operation-timeout=2s", "spring.kafka.admin.close-timeout=2s"})
class DependencyOutageTest extends AbstractIntegrationTest {

    @Autowired
    PostService postService;

    @Autowired
    CommentService commentService;

    @Autowired
    CircuitBreakerRegistry breakers;

    @Test
    void readsAndWritesSucceedAndTheBreakersOpenWhileRedisAndKafkaAreDown() {
        PostView post = postService.create(ALICE, newKey(), "Title", "Content");

        for (int i = 0; i < 12; i++) {
            assertThat(postService.get(post.id())).isEqualTo(post);
        }
        assertThat(breakers.circuitBreaker("redis").getState()).isEqualTo(CircuitBreaker.State.OPEN);

        for (int i = 0; i < 10; i++) {
            commentService.create(BOB, newKey(), post.id(), "comment " + i);
        }
        assertThat(breakers.circuitBreaker("kafka").getState()).isEqualTo(CircuitBreaker.State.OPEN);
        assertThat(jdbc.queryForObject("SELECT count(*) FROM comments", Long.class)).isEqualTo(10);
    }
}
