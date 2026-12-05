#!/usr/bin/env bash
# Copies a locally built image into the Docker Desktop (kind) node, like `kind load docker-image`.
# Docker Desktop with the classic image store does not share local images with its Kubernetes
# node, so the image is streamed into the node's containerd through a short-lived helper pod
# that mounts the containerd socket. Usage: scripts/sis4/load-image.sh [image]
set -euo pipefail
IMAGE="${1:-blog-platform:sis4}"

kubectl -n kube-system delete pod image-loader --ignore-not-found --wait=true >/dev/null
kubectl -n kube-system apply -f - <<'EOF'
apiVersion: v1
kind: Pod
metadata:
  name: image-loader
spec:
  restartPolicy: Never
  containers:
    - name: ctr
      image: kindest/node:v1.36.1 # has the ctr CLI; already on the node
      command: ["sleep", "600"]
      securityContext: {privileged: true}
      volumeMounts: [{name: sock, mountPath: /run/containerd/containerd.sock}]
  volumes:
    - name: sock
      hostPath: {path: /run/containerd/containerd.sock, type: Socket}
EOF
kubectl -n kube-system wait --for=condition=Ready pod/image-loader --timeout=180s
docker save "$IMAGE" | kubectl -n kube-system exec -i image-loader -- ctr -n k8s.io images import --digests -
kubectl -n kube-system delete pod image-loader --wait=false
echo "loaded $IMAGE"
