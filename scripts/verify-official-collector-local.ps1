$ErrorActionPreference = "Stop"

$repoRoot = Split-Path -Parent $PSScriptRoot
$backendDir = Join-Path $repoRoot "backend/ai-daily-news"
$evidenceDir = Join-Path $repoRoot "docs/generator/outputs"
$articlesEvidence = Join-Path $evidenceDir "articles.json"
$bootOut = Join-Path $repoRoot "backend-run.log"
$bootErr = Join-Path $repoRoot "backend-run.err"

New-Item -ItemType Directory -Force -Path $evidenceDir | Out-Null

Write-Host "[1/3] Starting backend..."
$backendProcess = Start-Process `
  -FilePath "C:\WINDOWS\System32\WindowsPowerShell\v1.0\powershell.exe" `
  -ArgumentList "-Command", "Set-Location '$backendDir'; .\gradlew.bat bootRun" `
  -RedirectStandardOutput $bootOut `
  -RedirectStandardError $bootErr `
  -PassThru

try {
    $ready = $false
    for ($i = 0; $i -lt 24; $i++) {
        Start-Sleep -Seconds 5
        try {
            $status = Invoke-WebRequest -Uri "http://127.0.0.1:8080/api/articles" -UseBasicParsing -TimeoutSec 10
            if ($status.StatusCode -eq 200) {
                $ready = $true
                break
            }
        } catch {
        }
    }

    if (-not $ready) {
        throw "Backend did not become reachable on http://127.0.0.1:8080/api/articles"
    }

    Write-Host "[2/3] Fetching articles..."
    $articles = Invoke-RestMethod -Uri "http://127.0.0.1:8080/api/articles" -TimeoutSec 60
    $articles | ConvertTo-Json -Depth 6 | Set-Content -Path $articlesEvidence -Encoding UTF8

    Write-Host "[3/3] Done. Evidence file:"
    Write-Host " - $articlesEvidence"
} finally {
    if ($backendProcess -and -not $backendProcess.HasExited) {
        Stop-Process -Id $backendProcess.Id
    }
}
