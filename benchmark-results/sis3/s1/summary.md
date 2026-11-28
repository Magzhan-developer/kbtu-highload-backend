# Benchmark summary: gRPC vs REST

All numbers in this file were measured by the benchmark runner. It is generated: edit nothing here.

> **What this comparison means.** The two sides differ in transport (HTTP/2 over one multiplexed
> connection vs HTTP/1.1 with one connection per concurrent request) **and** in serialization
> (Protobuf vs JSON), and in framework (grpc-java on Netty vs Spring MVC on Tomcat). These results
> measure the combination. They do not show how much of any gap comes from Protobuf alone.

## Environment

| Item | Value |
|---|---|
| Started / finished | 2026-11-28T05:11:02.137633400Z / 2026-11-28T05:14:30.548460700Z |
| Client Java / cores | 21.0.9 / 8 |
| Dataset at start | 1003 users, 1303200 posts, 3303200 comments |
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
| GetPost | REST | 4377 | 4128-4403 | 3.62 | 3.29 | 5.89 | 12.54 | 12.14-12.88 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2647 | 2645-2657 | 5.97 | 4.96 | 13.32 | 27.82 | 26.96-27.95 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 3487 | 3453-3613 | 4.55 | 3.99 | 7.73 | 19.55 | 18.39-20.53 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 1022 | 595-1060 | 15.33 | 13.97 | 26.73 | 33.00 | 32.90-55.00 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 1184 | 1152-1220 | 13.31 | 11.31 | 27.81 | 35.41 | 33.56-39.84 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |

### 64 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 3876 | 3868-3957 | 16.21 | 13.57 | 37.37 | 49.93 | 49.27-50.40 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2530 | 2167-2537 | 24.82 | 20.12 | 58.93 | 73.02 | 69.34-82.23 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 3228 | 3157-3259 | 19.59 | 16.22 | 47.04 | 62.13 | 59.34-64.42 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 963 | 959-980 | 65.16 | 70.94 | 100.22 | 122.14 | 113.37-164.88 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 835 | 832-934 | 75.18 | 79.70 | 106.60 | 149.02 | 116.88-168.77 |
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
| GetComments | 0 | 0 | 6688 | 0 | -100.0% | 6688 | 0 |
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
| 1 post | JSON | 1211 | 5.12 | 3.27 |
| 1 post | Protobuf | 1085 | 1.24 | 0.82 |
| 20 posts | JSON | 23128 | 62.61 | 51.94 |
| 20 posts | Protobuf | 21083 | 16.86 | 5.09 |

Raw data: `raw-runs.csv` has one row per run, `summary.csv` has these tables.
