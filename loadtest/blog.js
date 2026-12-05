// SIS #4 load test (k6). Closed model: each virtual user (VU) sends requests back to back,
// so throughput = VUs / latency, and the test finds how much the deployment can serve.
//
// Mix (read-heavy, like a blog): 60% GetPost, 15% author feed, 15% comments page,
// 7% CreateComment, 3% CreatePost. Post ids are skewed (a few posts are "hot"), which is
// what makes a cache useful: P(id <= k) = (k/N)^(1/3), so the top 1% of posts get ~21% of reads.
//
// Env: BASE_URL, POSTS, USERS, STAGES ("60s:100,240s:100,30s:0" = ramp to 100 VUs, hold, ramp down).
import http from 'k6/http';
import { check } from 'k6';

const BASE = __ENV.BASE_URL || 'http://blog-app:8080';
const POSTS = Number(__ENV.POSTS || 100000);
const USERS = Number(__ENV.USERS || 1000);
const STAGES = (__ENV.STAGES || '60s:100,240s:100,30s:0').split(',').map((s) => {
  const [duration, target] = s.split(':');
  return { duration, target: Number(target) };
});

export const options = {
  scenarios: { blog: { executor: 'ramping-vus', startVUs: 0, stages: STAGES, gracefulRampDown: '10s' } },
  summaryTrendStats: ['avg', 'med', 'p(95)', 'p(99)', 'max'],
  // One threshold per operation makes k6 report each operation's latency separately.
  thresholds: {
    'http_req_duration{op:GetPost}': ['p(95)<1000'],
    'http_req_duration{op:AuthorFeed}': ['p(95)<1000'],
    'http_req_duration{op:Comments}': ['p(95)<1000'],
    'http_req_duration{op:CreateComment}': ['p(95)<1000'],
    'http_req_duration{op:CreatePost}': ['p(95)<1000'],
    http_req_failed: ['rate<0.01'],
  },
};

const hotPost = () => 1 + Math.floor(POSTS * Math.pow(Math.random(), 3));
const anyUser = () => 1 + Math.floor(Math.random() * USERS);
const json = (user) => ({
  headers: { 'Content-Type': 'application/json', 'X-User-Id': String(user), 'Idempotency-Key': crypto.randomUUID() },
});

export default function () {
  const r = Math.random();
  let res;
  if (r < 0.60) {
    res = http.get(`${BASE}/api/v1/posts/${hotPost()}`, { tags: { op: 'GetPost', name: 'GetPost' } });
  } else if (r < 0.75) {
    res = http.get(`${BASE}/api/v1/users/${anyUser()}/posts?limit=20`, { tags: { op: 'AuthorFeed', name: 'AuthorFeed' } });
  } else if (r < 0.90) {
    res = http.get(`${BASE}/api/v1/posts/${hotPost()}/comments?limit=20`, { tags: { op: 'Comments', name: 'Comments' } });
  } else if (r < 0.97) {
    const user = anyUser();
    res = http.post(`${BASE}/api/v1/posts/${hotPost()}/comments`, JSON.stringify({ content: `load ${crypto.randomUUID()}` }),
      Object.assign(json(user), { tags: { op: 'CreateComment', name: 'CreateComment' } }));
  } else {
    const user = anyUser();
    res = http.post(`${BASE}/api/v1/posts`, JSON.stringify({ title: 'load test', content: `body ${crypto.randomUUID()}` }),
      Object.assign(json(user), { tags: { op: 'CreatePost', name: 'CreatePost' } }));
  }
  // 404 is a valid answer (e.g. a post deleted meanwhile); anything 5xx or a timeout is a failure.
  check(res, { 'no server error': (x) => x.status > 0 && x.status < 500 });
}

// Prints a compact JSON line that run-load-test.sh extracts from the pod log.
export function handleSummary(data) {
  const m = data.metrics;
  const ops = {};
  for (const op of ['GetPost', 'AuthorFeed', 'Comments', 'CreateComment', 'CreatePost']) {
    const t = m[`http_req_duration{op:${op}}`];
    if (t) ops[op] = { avg: t.values.avg, p95: t.values['p(95)'], p99: t.values['p(99)'], max: t.values.max };
  }
  const summary = {
    requests: m.http_reqs.values.count,
    rps: m.http_reqs.values.rate,
    failed_rate: m.http_req_failed.values.rate,
    latency: { avg: m.http_req_duration.values.avg, p95: m.http_req_duration.values['p(95)'], p99: m.http_req_duration.values['p(99)'] },
    ops,
  };
  return { stdout: `\nSUMMARY_JSON ${JSON.stringify(summary)}\n` };
}
