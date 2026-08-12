# Copy analytics/ to a standalone Git repo (sibling of bank-observability-demo).
# Usage from repo root:
#   .\scripts\init-standalone-analytics.ps1
#   .\scripts\init-standalone-analytics.ps1 -Dest F:\bank-analytics

param(
    [string]$Dest = (Join-Path (Split-Path $PSScriptRoot -Parent) "..\bank-analytics")
)

$ErrorActionPreference = "Stop"
$Root = Split-Path $PSScriptRoot -Parent
$Src = Join-Path $Root "analytics"
$Dest = [System.IO.Path]::GetFullPath($Dest)

if (-not (Test-Path $Src)) {
    throw "Source not found: $Src"
}

Write-Host "Source: $Src"
Write-Host "Dest:   $Dest"

New-Item -ItemType Directory -Force -Path $Dest | Out-Null

$excludeDirs = @(".venv", "venv", "output", "__pycache__", ".idea", "data")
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

Push-Location $Dest
try {
    if (-not (Test-Path ".git")) {
        git init
        git add .
        $msg = "Initial import: bank-analytics standalone from bank-observability-demo/analytics"
        git commit -m $msg
        Write-Host "[OK] git init and first commit done."
    }
    else {
        Write-Warning "Dest already has .git; skipped git init."
    }

    Write-Host ""
    Write-Host "Next steps:"
    Write-Host ('  1) cd ' + $Dest)
    Write-Host '  2) python -m venv .venv'
    Write-Host '  3) .\.venv\Scripts\Activate.ps1'
    Write-Host '  4) pip install -r requirements.txt'
    Write-Host '  5) copy .env.example .env   # then edit paths'
    Write-Host '  6) git remote add origin YOUR_REMOTE_URL'
    Write-Host '  7) git branch -M main; git push -u origin main'
    Write-Host '  See analytics/docs/独立仓库迁移.md (or docs/ in new repo) for submodule notes.'
}
finally {
    Pop-Location
}
