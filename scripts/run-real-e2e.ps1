$ErrorActionPreference = "Stop"

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$frontendRoot = Join-Path $repoRoot "frontend"
$backendRoot = Join-Path $repoRoot "backend\\ai-daily-news"
$backendUrl = "http://127.0.0.1:8080/api/articles"
$likedUrl = "http://127.0.0.1:8080/api/articles/liked"
$dockerDesktop = "C:\\Program Files\\Docker\\Docker\\Docker Desktop.exe"
$dotenvPath = Join-Path $repoRoot ".env"

function Import-DotEnv {
  param(
    [Parameter(Mandatory = $true)]
    [string]$Path
  )

  if (-not (Test-Path $Path)) {
    throw ".env file is required. Copy .env.example to .env and set local MySQL credentials before running real E2E."
  }

  Get-Content $Path | ForEach-Object {
    $line = $_.Trim()
    if (-not $line -or $line.StartsWith("#")) {
      return
    }

    $parts = $line -split "=", 2
    if ($parts.Length -ne 2) {
      return
    }

    $name = $parts[0].Trim()
    $value = $parts[1].Trim()
    if ($name) {
      Set-Item -Path "Env:$name" -Value $value
    }
  }
}

function Test-DockerReady {
  try {
    $output = & docker version --format '{{.Server.Version}}' 2>$null
    return $LASTEXITCODE -eq 0 -and -not [string]::IsNullOrWhiteSpace(($output | Out-String).Trim())
  } catch {
    return $false
  }
}

function Test-HttpOk {
  param(
    [Parameter(Mandatory = $true)]
    [string]$Url
  )

  try {
    $response = Invoke-WebRequest -Uri $Url -UseBasicParsing -TimeoutSec 10
    return $response.StatusCode -ge 200 -and $response.StatusCode -lt 500
  } catch {
    return $false
  }
}

Write-Host "Ensuring MySQL is running..."
Import-DotEnv -Path $dotenvPath

if (-not (Test-DockerReady)) {
  if (-not (Test-Path $dockerDesktop)) {
    throw "Docker Desktop is not available at the expected path."
  }

  Write-Host "Starting Docker Desktop..."
  Start-Process -FilePath $dockerDesktop | Out-Null
}

Write-Host "Waiting for Docker daemon..."
for ($i = 0; $i -lt 30; $i++) {
  if (Test-DockerReady) {
    break
  }

  if ($i -eq 29) {
    throw "Docker daemon did not become ready in time."
  }

  Start-Sleep -Seconds 4
}

Push-Location $repoRoot
try {
  try {
    & docker compose up -d mysql | Out-Null
    if ($LASTEXITCODE -ne 0) {
      throw "docker compose up -d mysql failed."
    }
  } catch {
    throw "docker compose up -d mysql failed."
  }
} finally {
  Pop-Location
}

Write-Host "Waiting for MySQL health..."
for ($i = 0; $i -lt 24; $i++) {
  try {
    $health = & docker inspect ai-daily-news-mysql --format '{{json .State.Health.Status}}' 2>$null
    if ($LASTEXITCODE -eq 0 -and $health -match "healthy") {
      break
    }
  } catch {
  }

  if ($i -eq 23) {
    throw "MySQL did not become healthy in time."
  }

  Start-Sleep -Seconds 5
}

if (-not (Test-HttpOk -Url $backendUrl)) {
  Write-Host "Starting backend..."
  Start-Process `
    -FilePath "C:\\WINDOWS\\System32\\WindowsPowerShell\\v1.0\\powershell.exe" `
    -WorkingDirectory $backendRoot `
    -ArgumentList @("-Command", ".\\gradlew.bat bootRun") | Out-Null
}

Write-Host "Waiting for backend..."
for ($i = 0; $i -lt 30; $i++) {
  if ((Test-HttpOk -Url $backendUrl) -and (Test-HttpOk -Url $likedUrl)) {
    break
  }

  if ($i -eq 29) {
    throw "Backend did not become ready in time."
  }

  Start-Sleep -Seconds 4
}

Write-Host "Running real Playwright smoke..."
$playwright = Join-Path $frontendRoot "node_modules\\.bin\\playwright.cmd"
Push-Location $frontendRoot
try {
  & $playwright test "tests/e2e/app.real.spec.ts" --config "playwright.config.ts" --project=chromium --workers=1
  exit $LASTEXITCODE
} finally {
  Pop-Location
}
