#!/usr/bin/env bash
# The SIS #4 experiment: the same load test in four configurations, one change at a time.
#   A  1 pod, no cache, no HPA        baseline
#   B  1 pod, Redis cache, no HPA     effect of the cache
#   C  Redis cache + HPA (1..4 pods)  effect of horizontal scaling
#   D  like C, while Redis is killed and Kafka is stopped for a minute: resilience
#   E  HPA (1..4 pods), no cache      separates the cache's effect from scaling's
# Every run starts from one freshly restarted pod and an empty cache, so runs are comparable.
#   bash scripts/sis4/run-all.sh <series-dir> [runs]     e.g.  run-all.sh run-2 "A B C E"
set -euo pipefail
cd "$(dirname "$0")/../.."
SERIES="${1:-run-1}"
RUNS="${2:-A B C D}"
STAGES="60s:100,240s:100,30s:0"

reset_app() { # $1 = cache on/off, $2 = hpa on/off
  kubectl apply -f k8s/40-app.yaml >/dev/null # restores the ConfigMap
  # The HPA is added only after the restart: a pod still hot from the previous run would
  # otherwise make it scale up before the load even starts.
  kubectl -n blog delete hpa blog-app --ignore-not-found >/dev/null
  kubectl -n blog patch configmap blog-app -p "{\"data\":{\"APP_CACHE_ENABLED\":\"$1\"}}" >/dev/null
  kubectl -n blog scale deploy blog-app --replicas=1 >/dev/null
  kubectl -n blog rollout restart deploy blog-app >/dev/null
  kubectl -n blog rollout status deploy blog-app --timeout=300s >/dev/null
  # Wait for the old pods to be gone, so they do not distort the first samples.
  while [ "$(kubectl -n blog get pods -l app=blog-app --no-headers | wc -l)" -gt 1 ]; do sleep 3; done
  kubectl -n blog exec deploy/redis -- redis-cli flushall >/dev/null
  kubectl -n blog exec deploy/redis -- redis-cli config resetstat >/dev/null
  sleep 30 # let metrics-server see the new pod's idle CPU (startup burns CPU too)
  if [ "$2" = on ]; then
    kubectl apply -f k8s/40-app.yaml >/dev/null
    sleep 20
  fi
}

# Hit ratio of the run that just finished (keyspace_hits / misses since the reset).
redis_stats() { kubectl -n blog exec deploy/redis -- redis-cli info stats | grep -E 'keyspace_(hits|misses)' > "benchmark-results/sis4/$SERIES/$1/redis-stats.txt"; }

for run in $RUNS; do
  case $run in
    A) reset_app false off; bash scripts/sis4/run-load-test.sh "$SERIES/A-1pod-nocache" "$STAGES" ;;
    B) reset_app true off;  bash scripts/sis4/run-load-test.sh "$SERIES/B-1pod-cache" "$STAGES"; redis_stats B-1pod-cache ;;
    C) reset_app true on;   bash scripts/sis4/run-load-test.sh "$SERIES/C-hpa-cache" "$STAGES"; redis_stats C-hpa-cache ;;
    E) reset_app false on;  bash scripts/sis4/run-load-test.sh "$SERIES/E-hpa-nocache" "$STAGES" ;;
  esac
done
case " $RUNS " in *" D "*) ;; *) echo ALL DONE; exit 0 ;; esac

# D: chaos during the load. Timeline (seconds from the start of k6):
#   60 kill the Redis pod (the Deployment recreates it within seconds, empty)
#   120 stop Kafka (scale to 0), 180 start it again
reset_app true on
kubectl -n blog port-forward deploy/blog-app 18081:8080 >/dev/null 2>&1 &
PF=$!
(
  printf 'time\tevent\n'
  sleep 60;  printf '%s\tkill redis pod\n' "$(date +%H:%M:%S)"; kubectl -n blog delete pod -l app=redis --wait=false >/dev/null
  sleep 60;  printf '%s\tstop kafka\n' "$(date +%H:%M:%S)";     kubectl -n blog scale statefulset kafka --replicas=0 >/dev/null
  sleep 60;  printf '%s\tstart kafka\n' "$(date +%H:%M:%S)";    kubectl -n blog scale statefulset kafka --replicas=1 >/dev/null
) > /tmp/sis4-chaos.tsv &
CHAOS=$!
(
  printf 'time\tcircuit breaker states (from the first pod)\n'
  while true; do
    printf '%s\t%s\n' "$(date +%H:%M:%S)" "$(curl -s --max-time 2 localhost:18081/actuator/prometheus \
      | grep '^resilience4j_circuitbreaker_state{' | grep ' 1.0$' | sed -E 's/.*name="([a-z]+)".*state="([a-z_]+)".*/\1=\2/' | tr '\n' ' ')"
    sleep 5
  done
) > /tmp/sis4-breakers.tsv &
BREAKERS=$!
bash scripts/sis4/run-load-test.sh "$SERIES/D-chaos" "30s:100,210s:100,10s:0"
wait $CHAOS || true
kill $BREAKERS $PF 2>/dev/null || true
cp /tmp/sis4-chaos.tsv benchmark-results/sis4/$SERIES/D-chaos/chaos-events.tsv
cp /tmp/sis4-breakers.tsv benchmark-results/sis4/$SERIES/D-chaos/breakers.tsv
kubectl -n blog logs -l app=blog-app --tail=-1 --prefix | grep -E 'not published|eviction failed|WARN|ERROR' \
  | cut -c1-300 > benchmark-results/sis4/$SERIES/D-chaos/app-warnings.log || true
# Counts that the stopped Kafka could not update stay stale (no outbox, see README).
kubectl -n blog exec postgres-0 -- psql -U blog -d blog -tAc \
  "SELECT count(*) FROM post_stats s WHERE comment_count <> (SELECT count(*) FROM comments c WHERE c.post_id = s.post_id)" \
  > benchmark-results/sis4/$SERIES/D-chaos/stale-counts.txt
echo ALL DONE
