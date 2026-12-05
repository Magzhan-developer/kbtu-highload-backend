#!/usr/bin/env bash
# Deploys the whole SIS #4 stack to the current kubectl context (Docker Desktop Kubernetes).
#   bash scripts/sis4/deploy.sh
set -euo pipefail
cd "$(dirname "$0")/../.."

kubectl apply -f k8s/metrics-server.yaml
kubectl apply -f k8s/00-namespace.yaml -f k8s/10-postgres.yaml -f k8s/20-redis.yaml -f k8s/30-kafka.yaml
kubectl -n blog rollout status statefulset/postgres --timeout=300s
kubectl -n blog rollout status statefulset/kafka --timeout=300s
kubectl -n blog rollout status deploy/redis --timeout=300s

# Build the jar and the image, then copy the image into the cluster node.
./mvnw -q -DskipTests package
docker build -t blog-platform:sis4 .
bash scripts/sis4/load-image.sh blog-platform:sis4

kubectl apply -f k8s/40-app.yaml
kubectl -n blog rollout status deploy/blog-app --timeout=300s

# The seed is not idempotent (it adds rows), so it runs only once.
if ! kubectl -n blog get job seed >/dev/null 2>&1; then
  kubectl -n blog create configmap seed-sql --from-file=scripts/seed-dataset.sql
  kubectl apply -f k8s/jobs/seed.yaml
  kubectl -n blog wait --for=condition=complete job/seed --timeout=900s
fi
kubectl -n blog get pods,hpa
