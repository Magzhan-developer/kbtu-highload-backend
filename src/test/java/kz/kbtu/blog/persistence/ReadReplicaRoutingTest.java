package kz.kbtu.blog.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import kz.kbtu.blog.AbstractIntegrationTest;
import kz.kbtu.blog.application.PostService;
import kz.kbtu.blog.application.PostView;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

/** The "replica" is the same test database under another application_name, so each connection shows its pool. */
class ReadReplicaRoutingTest extends AbstractIntegrationTest {

    @DynamicPropertySource
    static void replica(DynamicPropertyRegistry registry) {
        registry.add("app.datasource.replica.url", () -> POSTGRES.getJdbcUrl() + "&ApplicationName=replica");
    }

    @Autowired
    PlatformTransactionManager transactionManager;

    @Autowired
    PostService postService;

    @Test
    void readOnlyTransactionsUseTheReplicaAndOthersThePrimary() {
        assertThat(applicationNameIn(true)).isEqualTo("replica");
        assertThat(applicationNameIn(false)).isNotEqualTo("replica");
        // Outside any transaction (Flyway, plain JdbcTemplate) the primary is used.
        assertThat(jdbc.queryForObject("SELECT current_setting('application_name')", String.class))
                .isNotEqualTo("replica");
    }

    @Test
    void serviceReadsAndWritesWorkThroughTheRouter() {
        PostView created = postService.create(ALICE, newKey(), "Title", "Content");

        assertThat(postService.get(created.id())).isEqualTo(created);
    }

    private String applicationNameIn(boolean readOnly) {
        TransactionTemplate template = new TransactionTemplate(transactionManager);
        template.setReadOnly(readOnly);
        return template.execute(status ->
                jdbc.queryForObject("SELECT current_setting('application_name')", String.class));
    }
}
