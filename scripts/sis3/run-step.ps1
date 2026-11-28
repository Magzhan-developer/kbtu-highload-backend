# SIS #3: runs one tuning step end to end. Steps must run in order S0 -> S4 on the seeded database.
#   powershell -ExecutionPolicy Bypass -File scripts/sis3/run-step.ps1 -Step S0
#
# S0  naive schema: feed indexes dropped                   (Flyway stops at V2)
# S1  + composite feed indexes                             (Flyway stops at V2)
# S2  + comments hash-partitioned (V3 runs at app start)
# S3  + read replica: readOnly transactions go to :5434
# S4  + PgBouncer (transaction pooling) in front of both
# C8  control for S4: S3 with Hikari shrunk to 8 connections and no PgBouncer, which separates
#     "fewer database connections" from "PgBouncer itself". Run it after S4.
#
# Results: benchmark-results/sis3/<step>/summary.csv (+ explain-<step>.txt for S0-S2).
param([Parameter(Mandatory)][ValidateSet('S0', 'S1', 'S2', 'S3', 'S4', 'C8')][string]$Step)
# Continue, not Stop: Windows PowerShell turns docker's progress output on stderr into errors.
# Failures are caught explicitly through exit codes instead.
$ErrorActionPreference = 'Continue'
Set-Location (Resolve-Path "$PSScriptRoot/../..")

$env:JAVA_HOME = "$env:USERPROFILE\.jdks\ms-21.0.9"
$java = "$env:JAVA_HOME\bin\java.exe"
$jar = 'target/blog-platform-0.1.0-SNAPSHOT.jar'
$out = "benchmark-results/sis3/$($Step.ToLower())"

function Invoke-Psql([string]$file) {
    docker compose exec -T postgres psql -U blog -d blog -v ON_ERROR_STOP=1 -f $file
    if ($LASTEXITCODE -ne 0) { throw "psql $file failed" }
}

# Keep the laptop awake for this process only; a standby once produced 956 s "latencies".
# ES_DISPLAY_REQUIRED is needed too: on Modern Standby laptops the screen turning off is itself standby.
Add-Type -Namespace Sis3 -Name Power -MemberDefinition '[DllImport("kernel32.dll")] public static extern uint SetThreadExecutionState(uint flags);'
[Sis3.Power]::SetThreadExecutionState([uint32]'0x80000003') | Out-Null
$startedAt = Get-Date

foreach ($name in 'DB_URL', 'APP_DATASOURCE_REPLICA_URL', 'SPRING_FLYWAY_TARGET', 'DB_POOL_SIZE') { Remove-Item "Env:$name" -ErrorAction Ignore }
switch ($Step) {
    'S0' { Invoke-Psql /scripts/sis3/drop-feed-indexes.sql; $env:SPRING_FLYWAY_TARGET = '2' }
    'S1' { Invoke-Psql /scripts/sis3/restore-feed-indexes.sql; $env:SPRING_FLYWAY_TARGET = '2' }
    'S2' { }
    'S3' {
        docker compose --profile replica up -d --wait
        if ($LASTEXITCODE -ne 0) { throw 'replica did not start' }
        $env:APP_DATASOURCE_REPLICA_URL = 'jdbc:postgresql://localhost:5434/blog'
    }
    'S4' {
        docker compose --profile pgbouncer up -d --wait
        if ($LASTEXITCODE -ne 0) { throw 'pgbouncer did not start' }
        $env:DB_URL = 'jdbc:postgresql://localhost:6432/blog'
        $env:APP_DATASOURCE_REPLICA_URL = 'jdbc:postgresql://localhost:6432/blog_replica'
    }
    'C8' {
        $env:APP_DATASOURCE_REPLICA_URL = 'jdbc:postgresql://localhost:5434/blog'
        $env:DB_POOL_SIZE = '8' # same number of busy backends per server as PgBouncer's default_pool_size
    }
}

New-Item -ItemType Directory -Force $out | Out-Null
$server = Start-Process $java -ArgumentList '-jar', $jar -PassThru -NoNewWindow `
    -RedirectStandardOutput "$env:TEMP\sis3-server-$Step.log" -RedirectStandardError "$env:TEMP\sis3-server-$Step.err"
try {
    # S2 copies 3M comments into the partitions at startup, which takes minutes.
    $deadline = (Get-Date).AddMinutes(15)
    while ($true) {
        if ($server.HasExited) { throw "server exited, see $env:TEMP\sis3-server-$Step.log" }
        try { Invoke-RestMethod http://localhost:8080/actuator/health | Out-Null; break } catch { }
        if ((Get-Date) -gt $deadline) { throw 'server did not become healthy' }
        Start-Sleep 2
    }

    if ($Step -in 'S0', 'S1', 'S2') {
        docker compose exec -T postgres psql -U blog -d blog -f /scripts/sis3/explain.sql |
            Out-File -Encoding utf8 "benchmark-results/sis3/explain-$($Step.ToLower()).txt"
    }

    # CPU of every container (200% = both CPUs of a database server) and of the whole laptop,
    # sampled every 5 s while the benchmark runs, to show which component is the bottleneck.
    $sampler = Start-Job -ArgumentList (Resolve-Path $out).Path {
        param($dir)
        while ($true) {
            $t = (Get-Date).ToString('o')
            $hostCpu = (Get-CimInstance Win32_Processor | Measure-Object LoadPercentage -Average).Average
            "$t,host,$hostCpu%" | Add-Content "$dir/cpu-samples.csv"
            docker stats --no-stream --format "$t,{{.Name}},{{.CPUPerc}}" | Add-Content "$dir/cpu-samples.csv"
        }
    }

    # Same settings for every step. One attempt with a long timeout, so a slow query shows up
    # in p99 instead of being cut off as a failure at 500 ms.
    $common = '--protocols=REST', '--concurrency=16,64', '--iterations=3', '--max-attempts=1',
        '--attempt-timeout-ms=30000', '--overall-timeout-ms=30000'
    $bench = { param($dir, $more) & $java '-Dloader.main=kz.kbtu.blog.benchmark.BenchmarkMain' -jar $jar @common "--output=$dir" @more
        if ($LASTEXITCODE -ne 0) { throw "benchmark failed ($dir)" } }
    if ($Step -eq 'S0') {
        # Without indexes a feed query costs ~250 ms of 2 CPUs, so 20,000 of them would take hours.
        & $bench $out @('--operations=GetPost,CreatePost,CreateComment', '--requests=20000', '--write-requests=3000', '--warmup=1000')
        # At ~2 req/s, 64 queued clients wait ~32 s each, so the timeout is raised (later options win).
        & $bench "$out-feed" @('--operations=GetAuthorPosts,GetComments', '--requests=300', '--warmup=30', '--prewarm-passes=0',
            '--attempt-timeout-ms=120000', '--overall-timeout-ms=120000')
    } else {
        & $bench $out @('--requests=20000', '--write-requests=3000', '--warmup=1000')
    }
} finally {
    if ($sampler) { Stop-Job $sampler; Remove-Job $sampler }
    Stop-Process -Id $server.Id -Force -ErrorAction Ignore
    [Sis3.Power]::SetThreadExecutionState([uint32]'0x80000000') | Out-Null
}

$sleeps = Get-WinEvent -FilterHashtable @{ LogName = 'System'; Id = 506, 507; StartTime = $startedAt } -ErrorAction Ignore
if ($sleeps) { Write-Warning "The machine entered standby during $Step; its results are not valid. Rerun it." }
Write-Host "$Step done: $out"
