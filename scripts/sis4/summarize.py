"""Builds benchmark-results/sis4/summary.md from every <series>/<run>/summary.json.

    python scripts/sis4/summarize.py
"""
import json
import pathlib
import re

ROOT = pathlib.Path(__file__).resolve().parents[2] / "benchmark-results" / "sis4"


def peak_replicas(samples: pathlib.Path) -> str:
    counts = [int(x) for x in re.findall(r"^\S+\t(\d+)\t", samples.read_text(), re.M)] if samples.exists() else []
    return str(max(counts)) if counts else "1"


def hit_ratio(stats: pathlib.Path) -> str:
    if not stats.exists():
        return "-"
    values = dict(line.strip().split(":") for line in stats.read_text().splitlines() if ":" in line)
    hits, misses = int(values["keyspace_hits"]), int(values["keyspace_misses"])
    return f"{100 * hits / (hits + misses):.0f}%" if hits + misses else "-"


rows = ["| Series | Run | RPS | avg ms | p95 ms | p99 ms | GetPost p95 | CreateComment p95 | errors | max pods | cache hits |",
        "|---|---|---:|---:|---:|---:|---:|---:|---:|---:|---:|"]
for summary in sorted(ROOT.glob("*/*/summary.json")):
    run_dir = summary.parent
    s = json.loads(summary.read_text())
    ops = s["ops"]
    rows.append(
        f"| {run_dir.parent.name} | {run_dir.name} | {s['rps']:.0f} | {s['latency']['avg']:.0f} | "
        f"{s['latency']['p95']:.0f} | {s['latency']['p99']:.0f} | {ops['GetPost']['p95']:.0f} | "
        f"{ops['CreateComment']['p95']:.0f} | {100 * s['failed_rate']:.3f}% | "
        f"{peak_replicas(run_dir / 'samples.tsv')} | {hit_ratio(run_dir / 'redis-stats.txt')} |")

(ROOT / "summary.md").write_text("\n".join(rows) + "\n", encoding="utf-8")
print("\n".join(rows))
