# 顺序执行 V1～V5 Locust 无头压测，并写入 validation_run_log.txt
# 用法（在 load-test 目录下）：
#   .\scripts\run_validation_scenarios.ps1 -BaselineUsers 50 -PeakUsers 140

param(
    [int]$BaselineUsers = 50,
    [int]$PeakUsers = 140,
    [string]$HostUrl = "http://localhost:8080",
    [string]$LogFile = "validation_run_log.txt"
)

$ErrorActionPreference = "Stop"
$loadTestRoot = Split-Path $PSScriptRoot -Parent
Set-Location $loadTestRoot

function Write-Log($msg) {
    $line = "$(Get-Date -Format o)  $msg"
    Add-Content -Path $LogFile -Value $line
    Write-Host $line
}

function Run-Locust($users, $spawnRate, $runTime, $userClass, $tag) {
    Write-Log "$tag start users=$users spawn=$spawnRate runtime=$runTime class=$userClass"
    locust -f locustfile.py --host=$HostUrl $userClass `
        --headless -u $users -r $spawnRate --run-time $runTime
    Write-Log "$tag end"
}

Write-Log "VALIDATION_RUN_BEGIN baseline=$BaselineUsers peak=$PeakUsers"

Run-Locust -users $BaselineUsers -spawnRate 5 -runTime "30m" -userClass "ZenodoValidationUser" -tag "V1_NORMAL"
Run-Locust -users $BaselineUsers -spawnRate 5 -runTime "5m" -userClass "ZenodoValidationUser" -tag "V2_BURST_WARMUP"
Run-Locust -users $PeakUsers -spawnRate 30 -runTime "5m" -userClass "ZenodoValidationUser" -tag "V2_BURST_SPIKE"
Run-Locust -users $PeakUsers -spawnRate 10 -runTime "25m" -userClass "ZenodoValidationUser" -tag "V3_SUSTAINED"

$step = [math]::Max(10, [int](($PeakUsers - $BaselineUsers) / 5))
for ($i = 1; $i -le 5; $i++) {
    $u = [math]::Min($BaselineUsers + $step * $i, $PeakUsers + 20)
    Run-Locust -users $u -spawnRate 8 -runTime "5m" -userClass "ZenodoValidationUser" -tag "V4_TREND_STEP$i"
}

Run-Locust -users $BaselineUsers -spawnRate 5 -runTime "10m" -userClass "DegradedBurstUser" -tag "V5_DEGRADED_RT"

Write-Log "VALIDATION_RUN_END"
Write-Host ""
Write-Host "下一步："
Write-Host "  1) 按 $LogFile 更新 validation_scenarios.json 的 start/end"
Write-Host "  2) Grafana 导出 analytics/output/prometheus_validation.csv"
Write-Host "  3) python analytics/infer_from_joblib.py ..."
Write-Host "  4) python load-test/scripts/merge_validation_labels.py ..."
