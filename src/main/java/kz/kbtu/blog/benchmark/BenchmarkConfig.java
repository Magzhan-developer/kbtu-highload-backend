package kz.kbtu.blog.benchmark;

import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import kz.kbtu.blog.client.RetryPolicy;

/** Settings for one benchmark, read from arguments such as --requests=20000. */
public record BenchmarkConfig(
        String runId,
        String label,
        int readRequests,
        int writeRequests,
        List<Integer> concurrencyLevels,
        int warmupRequests,
        int prewarmPasses,
        int iterations,
        int sampleSize,
        int pageLimit,
        long seed,
        String restUrl,
        String grpcHost,
        int grpcPort,
        String dbUrl,
        String dbUser,
        String dbPassword,
        Path outputDirectory,
        Path journalFile,
        RetryPolicy retryPolicy,
        List<String> protocols,
        List<String> operations) {

    private static final Path RESULTS_ROOT = Path.of("benchmark-results");
    private static final DateTimeFormatter RUN_ID_TIME =
            DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss").withZone(ZoneOffset.UTC);

    public static BenchmarkConfig parse(String... args) {
        Map<String, String> values = new HashMap<>();
        for (String arg : args) {
            int separator = arg.indexOf('=');
            if (!arg.startsWith("--") || separator < 0) {
                throw new IllegalArgumentException("Expected --name=value but got: " + arg);
            }
            values.put(arg.substring(2, separator), arg.substring(separator + 1));
        }

        RetryPolicy defaults = RetryPolicy.defaults();
        RetryPolicy policy = new RetryPolicy(
                intValue(values, "max-attempts", defaults.maxAttempts()),
                Duration.ofMillis(intValue(values, "attempt-timeout-ms", (int) defaults.attemptTimeout().toMillis())),
                Duration.ofMillis(intValue(values, "overall-timeout-ms", (int) defaults.overallTimeout().toMillis())),
                defaults.baseBackoff(),
                defaults.maxBackoff());

        String runId = values.getOrDefault("run-id", "run-" + RUN_ID_TIME.format(Instant.now()));
        if (!runId.matches("[A-Za-z0-9._-]+")) {
            throw new IllegalArgumentException("run-id may only use letters, digits, '.', '_' and '-': " + runId);
        }
        // By default every run gets its own folder, and unfinished writes are tracked across runs.
        boolean customOutput = values.containsKey("output");
        Path output = customOutput ? Path.of(values.get("output")) : RESULTS_ROOT.resolve(runId);
        Path journal = (customOutput ? output : RESULTS_ROOT).resolve("pending-operations.log");

        BenchmarkConfig config = new BenchmarkConfig(
                runId,
                values.getOrDefault("label", ""),
                intValue(values, "requests", 20_000),
                intValue(values, "write-requests", 5_000),
                Arrays.stream(values.getOrDefault("concurrency", "16,64").split(","))
                        .map(String::trim).map(Integer::valueOf).toList(),
                intValue(values, "warmup", 2_000),
                intValue(values, "prewarm-passes", 3),
                intValue(values, "iterations", 4),
                intValue(values, "sample-size", 5_000),
                intValue(values, "page-limit", 20),
                Long.parseLong(values.getOrDefault("seed", "42")),
                values.getOrDefault("rest-url", "http://localhost:8080"),
                values.getOrDefault("grpc-host", "localhost"),
                intValue(values, "grpc-port", 9090),
                values.getOrDefault("db-url", "jdbc:postgresql://localhost:5432/blog"),
                values.getOrDefault("db-user", "blog"),
                values.getOrDefault("db-password", "blog"),
                output,
                journal,
                policy,
                list(values, "protocols", "REST,gRPC"),
                list(values, "operations", "GetPost,GetAuthorPosts,GetComments,CreatePost,CreateComment"));
        List<String> labels = Arrays.stream(BenchmarkOperation.values()).map(BenchmarkOperation::label).toList();
        if (!labels.containsAll(config.operations()) || !List.of("REST", "gRPC").containsAll(config.protocols())) {
            throw new IllegalArgumentException("--operations may use " + labels + " and --protocols REST, gRPC");
        }
        values.keySet().removeAll(KNOWN_OPTIONS);
        if (!values.isEmpty()) {
            throw new IllegalArgumentException("Unknown options: " + values.keySet());
        }
        return config;
    }

    private static final List<String> KNOWN_OPTIONS = List.of(
            "run-id", "label", "requests", "write-requests", "concurrency", "warmup", "prewarm-passes", "iterations", "sample-size",
            "page-limit", "seed", "rest-url", "grpc-host", "grpc-port", "db-url", "db-user", "db-password",
            "output", "max-attempts", "attempt-timeout-ms", "overall-timeout-ms", "protocols", "operations");

    /** Comma-separated names, for example --protocols=REST or --operations=GetPost,GetComments. */
    private static List<String> list(Map<String, String> values, String name, String defaultValue) {
        return Arrays.stream(values.getOrDefault(name, defaultValue).split(",")).map(String::trim).toList();
    }

    private static int intValue(Map<String, String> values, String name, int defaultValue) {
        String value = values.get(name);
        return value == null ? defaultValue : Integer.parseInt(value);
    }
}
