$ErrorActionPreference = "Stop"

$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$backendRoot = Join-Path $repoRoot "backend\ai-daily-news"
$frontendRoot = Join-Path $repoRoot "frontend"
$runtimeRoot = Join-Path $backendRoot "build\run-local"
$dotenvPath = Join-Path $repoRoot ".env"
$localToolPathFile = Join-Path $repoRoot ".local\tool-paths.md"
$backendUrl = "http://127.0.0.1:8080/api/articles"
$likedUrl = "http://127.0.0.1:8080/api/articles/liked"
$frontendUrl = "http://127.0.0.1:5173"

New-Item -ItemType Directory -Force -Path $runtimeRoot | Out-Null

function Get-LocalToolPaths {
    $paths = @{}

    if (-not (Test-Path $localToolPathFile)) {
        return $paths
    }

    Get-Content $localToolPathFile | ForEach-Object {
        $line = $_.Trim()
        if (-not $line -or $line.StartsWith("#")) {
            return
        }

        if ($line -match '^([A-Za-z0-9_\-]+)\s*=\s*(.+)$') {
            $paths[$matches[1].ToLowerInvariant()] = $matches[2].Trim()
        }
    }

    return $paths
}

function Resolve-CommandPath {
    param(
        [Parameter(Mandatory = $true)]
        [string[]]$ToolKeys,
        [string[]]$FallbackCommands = @(),
        [string[]]$FallbackPaths = @()
    )

    $localPaths = Get-LocalToolPaths

    foreach ($key in $ToolKeys) {
        $lookup = $key.ToLowerInvariant()
        if ($localPaths.ContainsKey($lookup) -and (Test-Path $localPaths[$lookup])) {
            return $localPaths[$lookup]
        }
    }

    foreach ($command in $FallbackCommands) {
        $resolved = Get-Command $command -ErrorAction SilentlyContinue
        if ($resolved) {
            return $resolved.Source
        }
    }

    foreach ($path in $FallbackPaths) {
        if (Test-Path $path) {
            return $path
        }
    }

    throw "Unable to resolve required command path. Tried keys: $($ToolKeys -join ', ')"
}

function Import-DotEnv {
    if (-not (Test-Path $dotenvPath)) {
        throw ".env file is required. Copy .env.example to .env and set local MySQL credentials before running the local app."
    }

    $values = @{}
    Get-Content $dotenvPath | ForEach-Object {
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
            $values[$name] = $value
            Set-Item -Path "Env:$name" -Value $value
        }
    }

    return $values
}

function Test-DockerReady {
    param(
        [Parameter(Mandatory = $true)]
        [string]$DockerCli
    )

    try {
        $output = & $DockerCli version --format '{{.Server.Version}}' 2>$null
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

function Get-PortPid {
    param(
        [Parameter(Mandatory = $true)]
        [int]$Port
    )

    $line = netstat -ano | Select-String ":$Port\s+.*LISTENING"
    if (-not $line) {
        return $null
    }

    $tokens = ($line.ToString() -replace '\s+', ' ').Trim().Split(' ')
    return [int]$tokens[-1]
}

function Stop-StalePortProcess {
    param(
        [Parameter(Mandatory = $true)]
        [int]$Port,
        [Parameter(Mandatory = $true)]
        [string]$ExpectedProcessName,
        [Parameter(Mandatory = $true)]
        [string]$HealthUrl
    )

    if (Test-HttpOk -Url $HealthUrl) {
        return
    }

    $portPid = Get-PortPid -Port $Port
    if (-not $portPid) {
        return
    }

    $process = Get-Process -Id $portPid -ErrorAction SilentlyContinue
    if ($process -and $process.ProcessName -ieq $ExpectedProcessName) {
        Stop-Process -Id $portPid -Force
        Start-Sleep -Seconds 2
    }
}

function Start-DetachedPowerShellScript {
    param(
        [Parameter(Mandatory = $true)]
        [string]$ScriptPath
    )

    cmd /c start "" powershell -NoLogo -NoProfile -ExecutionPolicy Bypass -File $ScriptPath | Out-Null
}

function Write-BackendLaunchScript {
    param(
        [Parameter(Mandatory = $true)]
        [hashtable]$EnvValues,
        [Parameter(Mandatory = $true)]
        [string]$GradleUserHome,
        [Parameter(Mandatory = $true)]
        [string]$ScriptPath,
        [Parameter(Mandatory = $true)]
        [string]$LogPath
    )

    $content = @"
`$ErrorActionPreference = 'Stop'
`$env:MYSQL_PORT = '$($EnvValues['MYSQL_PORT'])'
`$env:MYSQL_DATABASE = '$($EnvValues['MYSQL_DATABASE'])'
`$env:MYSQL_USERNAME = '$($EnvValues['MYSQL_USERNAME'])'
`$env:MYSQL_PASSWORD = '$($EnvValues['MYSQL_PASSWORD'])'
`$env:GRADLE_USER_HOME = '$GradleUserHome'
Set-Location '$backendRoot'
.\gradlew.bat bootRun *>> '$LogPath'
"@

    Set-Content -Path $ScriptPath -Value $content -Encoding UTF8
}

function Write-FrontendLaunchScript {
    param(
        [Parameter(Mandatory = $true)]
        [string]$NpmCmd,
        [Parameter(Mandatory = $true)]
        [string]$ScriptPath,
        [Parameter(Mandatory = $true)]
        [string]$LogPath
    )

    $content = @"
`$ErrorActionPreference = 'Stop'
Set-Location '$frontendRoot'
& '$NpmCmd' run dev -- --host 127.0.0.1 --port 5173 *>> '$LogPath'
"@

    Set-Content -Path $ScriptPath -Value $content -Encoding UTF8
}

$envValues = Import-DotEnv
$dockerCli = Resolve-CommandPath -ToolKeys @("docker") -FallbackCommands @("docker")
$dockerDesktop = Resolve-CommandPath -ToolKeys @("docker_desktop", "docker-desktop") -FallbackCommands @() -FallbackPaths @("C:\Program Files\Docker\Docker\Docker Desktop.exe")
$npmCmd = Resolve-CommandPath -ToolKeys @("npm_cmd", "npm") -FallbackCommands @("npm.cmd") -FallbackPaths @("C:\Program Files\nodejs\npm.cmd")

if (-not (Test-DockerReady -DockerCli $dockerCli)) {
    if (-not (Test-Path $dockerDesktop)) {
        throw "Docker Desktop is not available at the expected path."
    }

    Start-Process -FilePath $dockerDesktop | Out-Null
}

for ($i = 0; $i -lt 30; $i++) {
    if (Test-DockerReady -DockerCli $dockerCli) {
        break
    }

    if ($i -eq 29) {
        throw "Docker daemon did not become ready in time."
    }

    Start-Sleep -Seconds 4
}

Push-Location $repoRoot
try {
    & $dockerCli compose up -d mysql | Out-Null
    if ($LASTEXITCODE -ne 0) {
        throw "docker compose up -d mysql failed."
    }
} finally {
    Pop-Location
}

for ($i = 0; $i -lt 24; $i++) {
    try {
        $health = & $dockerCli inspect ai-daily-news-mysql --format '{{json .State.Health.Status}}' 2>$null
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

Stop-StalePortProcess -Port 8080 -ExpectedProcessName "java" -HealthUrl $backendUrl
Stop-StalePortProcess -Port 5173 -ExpectedProcessName "node" -HealthUrl $frontendUrl

if (-not ((Test-HttpOk -Url $backendUrl) -and (Test-HttpOk -Url $likedUrl))) {
    $backendLaunchScript = Join-Path $runtimeRoot "backend-launch.ps1"
    $backendLog = Join-Path $runtimeRoot "backend.log"
    $gradleUserHome = Join-Path $backendRoot ".gradle-user-home"

    Write-BackendLaunchScript -EnvValues $envValues -GradleUserHome $gradleUserHome -ScriptPath $backendLaunchScript -LogPath $backendLog
    Start-DetachedPowerShellScript -ScriptPath $backendLaunchScript
}

for ($i = 0; $i -lt 30; $i++) {
    if ((Test-HttpOk -Url $backendUrl) -and (Test-HttpOk -Url $likedUrl)) {
        break
    }

    if ($i -eq 29) {
        throw "Backend did not become ready in time. Check $runtimeRoot\\backend.log"
    }

    Start-Sleep -Seconds 4
}

if (-not (Test-HttpOk -Url $frontendUrl)) {
    $frontendLaunchScript = Join-Path $runtimeRoot "frontend-launch.ps1"
    $frontendLog = Join-Path $runtimeRoot "frontend.log"

    Write-FrontendLaunchScript -NpmCmd $npmCmd -ScriptPath $frontendLaunchScript -LogPath $frontendLog
    Start-DetachedPowerShellScript -ScriptPath $frontendLaunchScript
}

for ($i = 0; $i -lt 20; $i++) {
    if (Test-HttpOk -Url $frontendUrl) {
        break
    }

    if ($i -eq 19) {
        throw "Frontend did not become ready in time. Check $runtimeRoot\\frontend.log"
    }

    Start-Sleep -Seconds 3
}

Write-Output "frontend=$frontendUrl"
Write-Output "backend=$backendUrl"
Write-Output "liked=$likedUrl"
