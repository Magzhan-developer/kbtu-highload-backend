package kz.kbtu.blog.cache;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.time.Duration;
import java.util.Optional;
import kz.kbtu.blog.application.BlogEvents.PostChanged;
import kz.kbtu.blog.application.PostView;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * SIS #4 cache-aside for GetPost in Redis. Redis is shared by all pods, so an eviction made by
 * one pod is seen by every other pod.
 *
 * <p>The cache is an optimisation, never a dependency: every method has a fallback, and the
 * "redis" circuit breaker stops calling Redis for a while once it keeps failing. With Redis
 * down, reads go to PostgreSQL and requests still succeed, only slower.
 */
@Component
public class PostCache {

    private static final Logger log = LoggerFactory.getLogger(PostCache.class);

    private final StringRedisTemplate redis;
    private final ObjectMapper json;
    private final boolean enabled;
    private final Duration ttl;

    public PostCache(
            StringRedisTemplate redis,
            ObjectMapper json,
            @Value("${app.cache.enabled:false}") boolean enabled,
            @Value("${app.cache.ttl:5m}") Duration ttl) {
        this.redis = redis;
        this.json = json;
        this.enabled = enabled;
        this.ttl = ttl;
    }

    @CircuitBreaker(name = "redis", fallbackMethod = "miss")
    public Optional<PostView> get(long postId) {
        if (!enabled) {
            return Optional.empty();
        }
        String cached = redis.opsForValue().get(key(postId));
        return cached == null ? Optional.empty() : Optional.of(fromJson(cached));
    }

    @CircuitBreaker(name = "redis", fallbackMethod = "skip")
    public void put(PostView post) {
        if (enabled) {
            redis.opsForValue().set(key(post.id()), toJson(post), ttl);
        }
    }

    // After commit: evicting earlier lets a concurrent reader cache the old row again.
    @TransactionalEventListener
    @CircuitBreaker(name = "redis", fallbackMethod = "skipEvict")
    public void onPostChanged(PostChanged event) {
        if (enabled) {
            redis.delete(key(event.postId()));
        }
    }

    private Optional<PostView> miss(long postId, Throwable failure) {
        log.debug("cache read skipped for post {}: {}", postId, failure.toString());
        return Optional.empty();
    }

    private void skip(PostView post, Throwable failure) {
        log.debug("cache write skipped for post {}: {}", post.id(), failure.toString());
    }

    private void skipEvict(PostChanged event, Throwable failure) {
        // The TTL bounds how long the stale copy can live.
        log.warn("cache eviction failed for post {}, stale for up to {}: {}", event.postId(), ttl, failure.toString());
    }

    private PostView fromJson(String value) {
        try {
            return json.readValue(value, PostView.class);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String toJson(PostView post) {
        try {
            return json.writeValueAsString(post);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String key(long postId) {
        return "post:" + postId;
    }
}
