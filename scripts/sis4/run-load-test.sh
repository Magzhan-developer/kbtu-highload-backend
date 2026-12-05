#!/usr/bin/env bash
# Runs one k6 load test inside the cluster and records what the cluster did meanwhile.
#   scripts/sis4/run-load-test.sh <run-name> [stages]
# Output in benchmark-results/sis4/<run-name>/:
#   k6.log        full k6 output          summary.json  the SUMMARY_JSON line
#   samples.tsv   every 5 s: HPA replicas and CPU, per-pod CPU/memory, active DB sessions
set -euo pipefail
NAME="$1"
STAGES="${2:-60s:100,240s:100,30s:0}"
OUT="benchmark-results/sis4/$NAME"
mkdir -p "$OUT"

kubectl -n blog create configmap k6-script --from-file=loadtest/blog.js --dry-run=client -o yaml | kubectl apply -f - >/dev/null
kubectl -n blog delete job k6 --ignore-not-found --wait=true >/dev/null
kubectl apply -f - >/dev/null <<EOF
apiVersion: batch/v1
kind: Job
metadata:
  name: k6
  namespace: blog
spec:
  backoffLimit: 0
  template:
    spec:
      restartPolicy: Never
      containers:
        - name: k6
          image: grafana/k6:1.1.0
          args: ["run", "--quiet", "/scripts/blog.js"]
          env:
            - {name: BASE_URL, value: "http://blog-app:8080"}
            - {name: USERS, value: "1000"}
            - {name: POSTS, value: "100000"}
            - {name: STAGES, value: "$STAGES"}
          resources:
            requests: {cpu: 500m, memory: 256Mi}
            limits: {cpu: "2", memory: 512Mi}
          volumeMounts: [{name: script, mountPath: /scripts}]
      volumes:
        - name: script
          configMap: {name: k6-script}
EOF

sample() {
  printf 'time\thpa_replicas\thpa_cpu\tpods_cpu_mem\tdb_active/total\n'
  while true; do
    local hpa pods db
    hpa=$(kubectl -n blog get hpa blog-app -o jsonpath='{.status.currentReplicas}{"\t"}{.status.currentMetrics[0].resource.current.averageUtilization}%' 2>/dev/null || printf 'n/a\tn/a')
    pods=$(kubectl -n blog top pods --no-headers 2>/dev/null | awk '{printf "%s=%s/%s ", $1, $2, $3}')
    db=$(kubectl -n blog exec postgres-0 -- psql -U blog -d blog -tAc \
      "select count(*) filter (where state='active') || '/' || count(*) from pg_stat_activity where datname='blog'" 2>/dev/null || echo n/a)
    printf '%s\t%s\t%s\t%s\n' "$(date +%H:%M:%S)" "$hpa" "$pods" "$db"
    sleep 5
  done
}
sample > "$OUT/samples.tsv" &
SAMPLER=$!
trap 'kill $SAMPLER 2>/dev/null || true' EXIT

echo "[$NAME] running k6 with stages $STAGES"
kubectl -n blog wait --for=condition=Ready pod -l job-name=k6 --timeout=120s >/dev/null || true
# Run time plus a margin; the job finishes on its own.
kubectl -n blog wait --for=condition=complete job/k6 --timeout=900s >/dev/null \
  || kubectl -n blog wait --for=condition=failed job/k6 --timeout=5s >/dev/null || true
kubectl -n blog logs job/k6 > "$OUT/k6.log"
grep 'SUMMARY_JSON' "$OUT/k6.log" | sed 's/.*SUMMARY_JSON //' > "$OUT/summary.json"
echo "[$NAME] done: $(cat "$OUT/summary.json" | head -c 300)"
