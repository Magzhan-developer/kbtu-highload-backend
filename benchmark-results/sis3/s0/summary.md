# Benchmark summary: gRPC vs REST

All numbers in this file were measured by the benchmark runner. It is generated: edit nothing here.

> **What this comparison means.** The two sides differ in transport (HTTP/2 over one multiplexed
> connection vs HTTP/1.1 with one connection per concurrent request) **and** in serialization
> (Protobuf vs JSON), and in framework (grpc-java on Netty vs Spring MVC on Tomcat). These results
> measure the combination. They do not show how much of any gap comes from Protobuf alone.

## Environment

| Item | Value |
|---|---|
| Started / finished | 2026-11-28T04:44:41.134372800Z / 2026-11-28T04:46:27.750076500Z |
| Client Java / cores | 21.0.9 / 8 |
| Dataset at start | 1003 users, 1279200 posts, 3279200 comments |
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
| GetPost | REST | 4299 | 3787-4421 | 3.70 | 3.32 | 6.52 | 11.97 | 11.88-12.27 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| GetComments | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| CreatePost | REST | 855 | 674-1250 | 18.35 | 17.11 | 30.02 | 39.26 | 31.78-51.24 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 1197 | 1184-1224 | 13.09 | 10.97 | 27.05 | 33.49 | 33.10-35.54 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |

### 64 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 4032 | 3960-4112 | 15.61 | 13.23 | 37.17 | 51.95 | 50.66-53.42 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| GetComments | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| CreatePost | REST | 1082 | 1000-1087 | 57.44 | 60.13 | 90.86 | 99.68 | 99.17-106.03 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 876 | 863-1038 | 71.79 | 76.83 | 110.40 | 166.04 | 101.76-172.38 |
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
| GetAuthorPosts | 0 | 0 | 0 | 0 | n/a | 0 | 0 |
| GetComments | 0 | 0 | 0 | 0 | n/a | 0 | 0 |
| CreatePost | 1043 | 0 | 1159 | 0 | -100.0% | 2202 | 0 |
| CreateComment | 214 | 0 | 347 | 0 | -100.0% | 561 | 0 |

## Errors and retries

| Concurrency | Operation | Protocol | Requests | Failures | Error rate | Retries |
|---:|---|---|---:|---:|---:|---:|
| 16 | GetPost | REST | 60000 | 0 | 0.000% | 0 |
| 16 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | REST | 0 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetComments | REST | 0 | 0 | 0.000% | 0 |
| 16 | GetComments | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreatePost | REST | 9000 | 0 | 0.000% | 0 |
| 16 | CreatePost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreateComment | REST | 9000 | 0 | 0.000% | 0 |
| 16 | CreateComment | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetPost | REST | 60000 | 0 | 0.000% | 0 |
| 64 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetAuthorPosts | REST | 0 | 0 | 0.000% | 0 |
| 64 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetComments | REST | 0 | 0 | 0.000% | 0 |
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
| 1 post | JSON | 1211 | 4.72 | 3.78 |
| 1 post | Protobuf | 1085 | 1.07 | 0.77 |
| 20 posts | JSON | 23128 | 65.01 | 53.37 |
| 20 posts | Protobuf | 21083 | 16.53 | 5.54 |

Raw data: `raw-runs.csv` has one row per run, `summary.csv` has these tables.
