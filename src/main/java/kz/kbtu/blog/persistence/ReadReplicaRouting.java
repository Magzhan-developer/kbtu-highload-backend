package kz.kbtu.blog.persistence;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.util.Map;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.datasource.LazyConnectionDataSourceProxy;
import org.springframework.jdbc.datasource.lookup.AbstractRoutingDataSource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * SIS #3 read replica. When {@code app.datasource.replica.url} is set (env
 * {@code APP_DATASOURCE_REPLICA_URL}), {@code @Transactional(readOnly = true)} methods run on
 * the replica and everything else on the primary.
 *
 * <p>The replica pool copies every setting of the pool Spring Boot built for the primary, so
 * the two only differ in URL. The lazy proxy matters: Spring marks a transaction read-only
 * after it begins, so the physical connection must be chosen at the first SQL statement, not
 * at {@code getConnection()}.
 *
 * <p>Replication is asynchronous: a read right after a write may not see it yet. Writes and
 * the reads inside them (idempotency replay, existence checks) stay on the primary.
 */
@Component
@ConditionalOnProperty("app.datasource.replica.url")
class ReadReplicaRouting implements BeanPostProcessor {

    private final String replicaUrl;

    ReadReplicaRouting(Environment environment) {
        this.replicaUrl = environment.getRequiredProperty("app.datasource.replica.url");
    }

    @Override
    public Object postProcessAfterInitialization(Object bean, String beanName) {
        if (!(bean instanceof HikariDataSource primary)) {
            return bean;
        }
        HikariConfig config = new HikariConfig();
        primary.copyStateTo(config);
        config.setJdbcUrl(replicaUrl);
        config.setPoolName("replica");

        AbstractRoutingDataSource routing = new AbstractRoutingDataSource() {
            @Override
            protected Object determineCurrentLookupKey() {
                return TransactionSynchronizationManager.isCurrentTransactionReadOnly();
            }
        };
        routing.setTargetDataSources(Map.of(Boolean.TRUE, new HikariDataSource(config), Boolean.FALSE, primary));
        routing.setDefaultTargetDataSource(primary);
        routing.afterPropertiesSet();
        return new LazyConnectionDataSourceProxy(routing);
    }
}
