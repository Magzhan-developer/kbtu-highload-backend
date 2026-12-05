package kz.kbtu.blog.application;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import kz.kbtu.blog.application.BlogEvents.PostChanged;
import kz.kbtu.blog.cache.PostCache;
import kz.kbtu.blog.domain.Post;
import kz.kbtu.blog.domain.exception.PermissionDeniedException;
import kz.kbtu.blog.domain.exception.ResourceNotFoundException;
import kz.kbtu.blog.persistence.PostRepository;
import kz.kbtu.blog.persistence.PostStatsRepository;
import kz.kbtu.blog.persistence.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PostService {

    private final PostRepository posts;
    private final UserRepository users;
    private final ActorGuard actors;
    private final IdempotencyService idempotency;
    private final PostCache cache;
    private final ApplicationEventPublisher events;
    private final PostStatsRepository stats;

    public PostService(
            PostRepository posts, UserRepository users, ActorGuard actors, IdempotencyService idempotency,
            PostCache cache, ApplicationEventPublisher events, PostStatsRepository stats) {
        this.posts = posts;
        this.users = users;
        this.actors = actors;
        this.idempotency = idempotency;
        this.cache = cache;
        this.events = events;
        this.stats = stats;
    }

    // READ COMMITTED is required by IdempotencyService.replay, so it is stated explicitly.
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public PostView create(long authorId, String idempotencyKey, String title, String content) {
        InputRules.requireTitle(title);
        InputRules.requirePostContent(content);
        UUID key = InputRules.requireIdempotencyKey(idempotencyKey);
        actors.requireKnownUser(authorId);
        return idempotency.execute(
                authorId, OperationType.CREATE_POST, key, RequestHash.of(title, content), PostView.class,
                () -> PostView.from(posts.save(new Post(authorId, title, content, Timestamps.now()))));
    }

    // SIS #4 cache-aside. No @Transactional here: a cache hit must not take a database
    // connection. On a miss, findById runs in the repository's own read-only transaction.
    public PostView get(long postId) {
        Optional<PostView> cached = cache.get(postId);
        if (cached.isPresent()) {
            return cached.get();
        }
        PostView post = PostView.from(findPost(postId));
        cache.put(post);
        return post;
    }

    /**
     * SIS #4: the comment count kept by the Kafka consumer. It is eventually consistent: right
     * after a new comment it can lag behind for as long as the event takes to be processed.
     */
    public long commentCount(long postId) {
        return stats.findCommentCount(postId).orElseGet(() -> {
            findPost(postId); // 404 for an unknown post; a post nobody commented on has 0
            return 0L;
        });
    }

    @Transactional(readOnly = true)
    public CursorPage<PostView> listByAuthor(long authorId, int requestedLimit, String encodedCursor) {
        int limit = CursorPage.resolveLimit(requestedLimit);
        Cursor cursor = Cursor.decodeOrNull(encodedCursor);
        List<Post> rows = cursor == null
                ? posts.findFirstFeedPage(authorId, limit + 1)
                : posts.findFeedPageAfter(authorId, cursor.createdAt(), cursor.id(), limit + 1);
        // Checked only when empty, so normal reads do not pay for an extra query.
        if (rows.isEmpty() && !users.existsById(authorId)) {
            throw new ResourceNotFoundException("user " + authorId + " not found");
        }
        return CursorPage.fromRows(rows, limit, PostView::from,
                post -> new Cursor(post.getCreatedAt(), post.getId()));
    }

    @Transactional
    public PostView update(long actorId, long postId, String title, String content) {
        InputRules.requireTitle(title);
        InputRules.requirePostContent(content);
        actors.requireKnownUser(actorId);
        Post post = findOwnedPost(actorId, postId);
        post.update(title, content, Timestamps.now());
        events.publishEvent(new PostChanged(postId));
        return PostView.from(post);
    }

    @Transactional
    public void delete(long actorId, long postId) {
        actors.requireKnownUser(actorId);
        posts.delete(findOwnedPost(actorId, postId));
        events.publishEvent(new PostChanged(postId));
    }

    private Post findPost(long postId) {
        return posts.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("post " + postId + " not found"));
    }

    private Post findOwnedPost(long actorId, long postId) {
        Post post = findPost(postId);
        if (post.getAuthorId() != actorId) {
            throw new PermissionDeniedException("only the author can change post " + postId);
        }
        return post;
    }
}
