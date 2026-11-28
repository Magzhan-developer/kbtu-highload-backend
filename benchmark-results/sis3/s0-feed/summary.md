# Benchmark summary: gRPC vs REST

All numbers in this file were measured by the benchmark runner. It is generated: edit nothing here.

> **What this comparison means.** The two sides differ in transport (HTTP/2 over one multiplexed
> connection vs HTTP/1.1 with one connection per concurrent request) **and** in serialization
> (Protobuf vs JSON), and in framework (grpc-java on Netty vs Spring MVC on Tomcat). These results
> measure the combination. They do not show how much of any gap comes from Protobuf alone.

## Environment

| Item | Value |
|---|---|
| Started / finished | 2026-11-28T04:46:28.184541800Z / 2026-11-28T05:10:35.428621100Z |
| Client Java / cores | 21.0.9 / 8 |
| Dataset at start | 1003 users, 1303200 posts, 3303200 comments |
| Requests per run | 300 reads, 5000 writes |
| Warm-up per run | 30 requests, not recorded |
| Iterations | 3, with protocol order alternating |
| Concurrent clients | [16, 64] |
| Sampled ids | 5000 per kind, seed 42 |
| Page size | 20 |
| Retry policy | 1 attempts, 120000 ms per attempt, 120000 ms overall |

## Latency and throughput

Medians across iterations. The difference is gRPC relative to REST: a negative latency change and a
positive throughput change favour gRPC. Compare a difference with the min-max range before trusting it.

### 16 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| GetAuthorPosts | REST | 2 | 2-2 | 6814.89 | 6084.90 | 11097.35 | 11597.36 | 11394.69-12211.95 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 2 | 2-2 | 6305.61 | 5602.38 | 10500.15 | 11182.93 | 10904.85-11451.89 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| CreateComment | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |

### 64 concurrent clients

| Operation | Protocol | Throughput (req/s) | Range | Avg (ms) | p50 (ms) | p95 (ms) | p99 (ms) | p99 range |
|---|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| GetPost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| GetAuthorPosts | REST | 2 | 2-2 | 13446.46 | 15492.42 | 20072.77 | 21282.50 | 21010.10-21785.10 |
| GetAuthorPosts | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| GetComments | REST | 2 | 2-2 | 11964.90 | 13595.51 | 18402.37 | 19486.67 | 19362.86-20179.46 |
| GetComments | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **-100.0%** | | -100.0% | -100.0% | -100.0% | -100.0% | |
| CreatePost | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| CreatePost | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |
| CreateComment | REST | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| CreateComment | gRPC | 0 | 0-0 | 0.00 | 0.00 | 0.00 | 0.00 | 0.00-0.00 |
| | **Difference** | **n/a** | | n/a | n/a | n/a | n/a | |

## Application payload size

Average serialized message bytes only: JSON bodies for REST, Protobuf messages for gRPC. This is **not**
total network traffic. It excludes HTTP headers, the 5-byte gRPC message prefix, HTTP/2 frames and TCP.
Network bytes were not measured.

The request columns are not like for like: REST sends ids in the URL and the idempotency key in a header,
neither of which counts as body bytes, while gRPC carries them inside the Protobuf message.

| Operation | Request REST | Request gRPC | Response REST | Response gRPC | Response change | Total REST | Total gRPC |
|---|---:|---:|---:|---:|---:|---:|---:|
| GetPost | 0 | 0 | 0 | 0 | n/a | 0 | 0 |
| GetAuthorPosts | 0 | 0 | 23257 | 0 | -100.0% | 23257 | 0 |
| GetComments | 0 | 0 | 6640 | 0 | -100.0% | 6640 | 0 |
| CreatePost | 0 | 0 | 0 | 0 | n/a | 0 | 0 |
| CreateComment | 0 | 0 | 0 | 0 | n/a | 0 | 0 |

## Errors and retries

| Concurrency | Operation | Protocol | Requests | Failures | Error rate | Retries |
|---:|---|---|---:|---:|---:|---:|
| 16 | GetPost | REST | 0 | 0 | 0.000% | 0 |
| 16 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | REST | 900 | 0 | 0.000% | 0 |
| 16 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | GetComments | REST | 900 | 0 | 0.000% | 0 |
| 16 | GetComments | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreatePost | REST | 0 | 0 | 0.000% | 0 |
| 16 | CreatePost | gRPC | 0 | 0 | 0.000% | 0 |
| 16 | CreateComment | REST | 0 | 0 | 0.000% | 0 |
| 16 | CreateComment | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetPost | REST | 0 | 0 | 0.000% | 0 |
| 64 | GetPost | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetAuthorPosts | REST | 900 | 440 | 48.889% | 0 |
| 64 | GetAuthorPosts | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | GetComments | REST | 900 | 440 | 48.889% | 0 |
| 64 | GetComments | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | CreatePost | REST | 0 | 0 | 0.000% | 0 |
| 64 | CreatePost | gRPC | 0 | 0 | 0.000% | 0 |
| 64 | CreateComment | REST | 0 | 0 | 0.000% | 0 |
| 64 | CreateComment | gRPC | 0 | 0 | 0.000% | 0 |

## Serialization alone

JSON and Protobuf timed in one process with no network, server or database, on identical data. This is a
simple timing loop rather than JMH, so treat it as indicative. It shows how much of an end-to-end gap
serialization could account for, on one side of one call.

| Payload | Format | Bytes | Serialize (µs) | Parse (µs) |
|---|---|---:|---:|---:|
| 1 post | JSON | 1211 | 4.91 | 3.23 |
| 1 post | Protobuf | 1085 | 1.02 | 0.75 |
| 20 posts | JSON | 23128 | 63.65 | 51.88 |
| 20 posts | Protobuf | 21083 | 17.80 | 6.81 |

Raw data: `raw-runs.csv` has one row per run, `summary.csv` has these tables.
