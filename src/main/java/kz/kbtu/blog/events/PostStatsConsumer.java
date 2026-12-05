package kz.kbtu.blog.events;

import kz.kbtu.blog.persistence.PostStatsRepository;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.ExponentialBackOff;

/**
 * SIS #4 consumer: keeps {@code post_stats.comment_count} up to date.
 *
 * <p>Kafka delivers at least once, so a message can arrive twice. The handler therefore
 * recomputes the count from the comments table instead of adding 1: running it twice gives
 * the same result (it is idempotent).
 *
 * <p>All pods join one consumer group, so the topic's partitions are split between them; when
 * the HPA adds pods, Kafka rebalances and the new pods take over some partitions.
 */
@Configuration
@ConditionalOnProperty("app.events.enabled")
public class PostStatsConsumer {

    static final int PARTITIONS = 6;

    private final PostStatsRepository stats;

    public PostStatsConsumer(PostStatsRepository stats) {
        this.stats = stats;
    }

    @KafkaListener(topics = CommentEventPublisher.TOPIC, groupId = "post-stats")
    public void onCommentEvent(String postId) {
        stats.recomputeCommentCount(Long.parseLong(postId));
    }

    @Bean
    NewTopic commentEventsTopic() {
        return TopicBuilder.name(CommentEventPublisher.TOPIC).partitions(PARTITIONS).replicas(1).build();
    }

    @Bean
    NewTopic commentEventsDeadLetterTopic() {
        return TopicBuilder.name(CommentEventPublisher.TOPIC + ".DLT").partitions(1).replicas(1).build();
    }

    /**
     * Retry with exponential backoff (0.5 s, 1 s, 2 s), then park the message in the dead
     * letter topic, so one bad message cannot block its partition forever.
     */
    @Bean
    DefaultErrorHandler kafkaErrorHandler(KafkaTemplate<String, String> kafka) {
        ExponentialBackOff backOff = new ExponentialBackOff(500, 2);
        backOff.setMaxAttempts(3);
        DefaultErrorHandler handler = new DefaultErrorHandler(new DeadLetterPublishingRecoverer(kafka), backOff);
        // A malformed id never succeeds, so retrying it only wastes time.
        handler.addNotRetryableExceptions(NumberFormatException.class);
        return handler;
    }
}
