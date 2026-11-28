# Benchmark summary: gRPC vs REST

All numbers in this file were measured by the benchmark runner. It is generated: edit nothing here.

> **What this comparison means.** The two sides differ in transport (HTTP/2 over one multiplexed
> connection vs HTTP/1.1 with one connection per concurrent request) **and** in serialization
> (Protobuf vs JSON), and in framework (grpc-java on Netty vs Spring MVC on Tomcat). These results
> measure the combination. They do not show how much of any gap comes from Protobuf alone.

## Environment

| Item | Value |
|---|---|
| Started / finished | 2026-11-28T05:17:29.577062600Z / 2026-11-28T05:21:05.146730900Z |
| Client Java / cores | 21.0.9 / 8 |
| Dataset at start | 1003 users, 1327200 posts, 3327200 comments |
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
| GetPost | REST | 4465 | 3717-4605 | 3.54 | 3.22 | 5.89 | 10.37 | 9.36-14.22 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2455 | 2435-2521 | 6.44 | 5.15 | 14.99 | 31.47 | 30.57-33.21 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 3187 | 3138-3214 | 4.95 | 4.09 | 9.52 | 24.70 | 24.53-25.02 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 888 | 539-1167 | 17.57 | 15.91 | 29.46 | 40.87 | 36.79-119.71 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 1181 | 1138-1198 | 13.32 | 11.05 | 30.10 | 39.07 | 38.16-40.26 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |

### 64 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 4014 | 3998-4110 | 15.62 | 13.18 | 37.06 | 49.29 | 46.86-50.84 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetAuthorPosts | REST | 2385 | 2324-2493 | 26.09 | 21.26 | 59.98 | 71.64 | 68.33-74.42 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 3010 | 2756-3075 | 20.79 | 16.84 | 50.25 | 61.71 | 60.22-67.39 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 1004 | 947-1006 | 62.05 | 67.61 | 97.52 | 110.33 | 105.74-120.83 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreateComment | REST | 927 | 916-938 | 67.28 | 74.95 | 100.08 | 113.59 | 113.51-144.50 |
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
| GetComments | 0 | 0 | 6757 | 0 | -100.0% | 6757 | 0 |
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
| 1 post | JSON | 1211 | 4.57 | 3.20 |
| 1 post | Protobuf | 1085 | 1.09 | 0.76 |
| 20 posts | JSON | 23128 | 67.93 | 50.91 |
| 20 posts | Protobuf | 21083 | 17.41 | 7.58 |

Raw data: `raw-runs.csv` has one row per run, `summary.csv` has these tables.
