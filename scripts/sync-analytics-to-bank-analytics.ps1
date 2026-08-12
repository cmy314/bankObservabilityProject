# Sync analytics/ (monorepo) -> F:\bank-analytics (standalone repo)
# Usage from bank-observability-demo root:
#   .\scripts\sync-analytics-to-bank-analytics.ps1
#   .\scripts\sync-analytics-to-bank-analytics.ps1 -Dest F:\bank-analytics

param(
    [string]$Dest = "F:\bank-analytics"
)

$ErrorActionPreference = "Stop"
$Root = Split-Path $PSScriptRoot -Parent
$Src = Join-Path $Root "analytics"
$Dest = [System.IO.Path]::GetFullPath($Dest)

if (-not (Test-Path $Src)) {
    throw "Source not found: $Src"
}
if (-not (Test-Path $Dest)) {
    throw "Dest not found: $Dest (run init-standalone-analytics.ps1 first)"
}

Write-Host "Sync: $Src"
Write-Host "  -> $Dest"

$excludeDirs = @(".venv", "venv", "output", "__pycache__", ".idea", "data", ".git")
$robocopyArgs = @(
    $Src, $Dest, "/E", "/NFL", "/NDL", "/NJH", "/NJS", "/nc", "/ns", "/np"
)
foreach ($d in $excludeDirs) {
    $robocopyArgs += "/XD"
    $robocopyArgs += $d
}
$robocopyArgs += "/XF"
$robocopyArgs += ".env"

& robocopy @robocopyArgs | Out-Null
if ($LASTEXITCODE -ge 8) {
    throw "robocopy failed with exit code $LASTEXITCODE"
}

Write-Host "[OK] Sync complete."
Write-Host "Next (in bank-analytics):"
Write-Host "  cd $Dest"
Write-Host "  git status"
Write-Host "  git add -A && git commit -m 'sync from bank-observability-demo/analytics'"
Write-Host "  git push"
