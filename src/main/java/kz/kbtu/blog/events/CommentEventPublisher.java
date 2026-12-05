package kz.kbtu.blog.events;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.util.concurrent.TimeUnit;
import kz.kbtu.blog.application.BlogEvents.CommentChanged;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * SIS #4: sends a message to Kafka after a comment is created or deleted. The comment count
 * is then recomputed asynchronously by {@link PostStatsConsumer}, outside the request.
 *
 * <p>The key is the post id, so all events of one post land in the same partition and are
 * consumed in order by one consumer.
 */
@Component
public class CommentEventPublisher {

    public static final String TOPIC = "blog.comment-events";

    private static final Logger log = LoggerFactory.getLogger(CommentEventPublisher.class);

    private final KafkaTemplate<String, String> kafka;
    private final boolean enabled;

    public CommentEventPublisher(
            KafkaTemplate<String, String> kafka, @Value("${app.events.enabled:false}") boolean enabled) {
        this.kafka = kafka;
        this.enabled = enabled;
    }

    // shortcut: an event is lost if Kafka is down at commit time (the count stays stale);
    // a transactional outbox table would make it reliable, upgrade if counts must be exact.
    @TransactionalEventListener
    @CircuitBreaker(name = "kafka", fallbackMethod = "drop")
    public void onCommentChanged(CommentChanged event) throws Exception {
        if (enabled) {
            String postId = String.valueOf(event.postId());
            // Waiting for the ack lets the circuit breaker see broker failures. The timeout
            // bounds how long a request thread can be held when Kafka is slow.
            kafka.send(TOPIC, postId, postId).get(2, TimeUnit.SECONDS);
        }
    }

    private void drop(CommentChanged event, Throwable failure) {
        log.warn("comment event for post {} not published: {}", event.postId(), failure.toString());
    }
}
