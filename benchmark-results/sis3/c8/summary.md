# Benchmark summary: gRPC vs REST

All numbers in this file were measured by the benchmark runner. It is generated: edit nothing here.

> **What this comparison means.** The two sides differ in transport (HTTP/2 over one multiplexed
> connection vs HTTP/1.1 with one connection per concurrent request) **and** in serialization
> (Protobuf vs JSON), and in framework (grpc-java on Netty vs Spring MVC on Tomcat). These results
> measure the combination. They do not show how much of any gap comes from Protobuf alone.

## Environment

| Item | Value |
|---|---|
| Started / finished | 2026-11-28T05:36:03.461246500Z / 2026-11-28T05:39:53.019364400Z |
| Client Java / cores | 21.0.9 / 8 |
| Dataset at start | 1003 users, 1399200 posts, 3399200 comments |
| Requests per run | 20000 reads, 3000 writes |
| Warm-up per run | 1000 requests, not recorded |
| Iterations | 3, with protocol order alternating |
| Concurrent clients | [16, 64] |
| Sampled ids | 5000 per kind, seed 42 |
| Page size | 20 |
| Retry policy | 1 attempts, 30000 ms per attempt, 30000 ms overall |

## Latency and throughput

Medians across iterations. The difference is gRPC relative to REST: a negative latency change and a
positive throughput change favour gRPC. Compare a difference with the min-max range before trusting it.

### 16 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 3354 | 3268-3676 | 4.75 | 4.34 | 7.61 | 12.65 | 11.58-13.53 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2532 | 2425-2545 | 6.28 | 5.76 | 10.23 | 16.36 | 16.14-16.95 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 2990 | 2870-3101 | 5.32 | 4.95 | 8.46 | 13.17 | 12.06-17.50 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 866 | 719-1074 | 18.15 | 16.91 | 28.43 | 46.60 | 32.38-53.16 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 1080 | 989-1143 | 14.63 | 13.45 | 22.13 | 27.01 | 24.42-52.73 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |

### 64 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 3506 | 3210-3572 | 18.07 | 16.54 | 30.64 | 50.70 | 47.41-51.83 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2189 | 2185-2324 | 28.90 | 25.94 | 51.88 | 77.21 | 72.98-81.41 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 2605 | 2501-2643 | 24.38 | 21.61 | 42.31 | 66.25 | 62.76-82.23 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 1037 | 985-1111 | 60.56 | 54.15 | 101.21 | 152.02 | 122.98-191.78 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 1084 | 1050-1097 | 57.70 | 53.28 | 93.72 | 116.62 | 109.00-122.28 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |

## Application payload size

Average serialized message bytes only: JSON bodies for REST, Protobuf messages for gRPC. This is **not**
total network traffic. It excludes HTTP headers, the 5-byte gRPC message prefix, HTTP/2 frames and TCP.
Network bytes were not measured.

The request columns are not like for like: REST sends ids in the URL and the idempotency key in a header,
neither of which counts as body bytes, while gRPC carries them inside the Protobuf message.

| Operation | Request REST | Request gRPC | Response REST | Response gRPC | Response change | Total REST | Total gRPC |
|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | 0 | 0 | 1156 | 0 | -100.0% | 1156 | 0 |
| GetAuthorPosts | 0 | 0 | 23257 | 0 | -100.0% | 23257 | 0 |
| GetComments | 0 | 0 | 6826 | 0 | -100.0% | 6826 | 0 |
| CreatePost | 1043 | 0 | 1159 | 0 | -100.0% | 2202 | 0 |
| CreateComment | 214 | 0 | 347 | 0 | -100.0% | 561 | 0 |

## Errors and retries

| Concurrency | Operation | Protocol | Requests | Failures | Error rate | Retries |
|---:|---|---|---:|---:|---:|---:|
| 16 | GetPost | REST | 60000 | 0 | 0.000% | 0 |
| 16 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | REST | 60000 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetComments | REST | 60000 | 0 | 0.000% | 0 |
| 16 | GetComments | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreatePost | REST | 9000 | 0 | 0.000% | 0 |
| 16 | CreatePost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreateComment | REST | 9000 | 0 | 0.000% | 0 |
| 16 | CreateComment | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetPost | REST | 60000 | 0 | 0.000% | 0 |
| 64 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetAuthorPosts | REST | 60000 | 0 | 0.000% | 0 |
| 64 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetComments | REST | 60000 | 0 | 0.000% | 0 |
| 64 | GetComments | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | CreatePost | REST | 9000 | 0 | 0.000% | 0 |
| 64 | CreatePost | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | CreateComment | REST | 9000 | 0 | 0.000% | 0 |
| 64 | CreateComment | gRPC | 0 | 0 | 0.000% | 0 |

## Serialization alone

JSON and Protobuf timed in one process with no network, server or database, on identical data. This is a
simple timing loop rather than JMH, so treat it as indicative. It shows how much of an end-to-end gap
serialization could account for, on one side of one call.

| Payload | Format | Bytes | Serialize (µs) | Parse (µs) |
|---|---|---:|---:|---:|
| 1 post | JSON | 1211 | 4.60 | 3.58 |
| 1 post | Protobuf | 1085 | 1.10 | 1.81 |
| 20 posts | JSON | 23128 | 80.47 | 54.49 |
| 20 posts | Protobuf | 21083 | 17.05 | 5.83 |

Raw data: `raw-runs.csv` has one row per run, `summary.csv` has these tables.
