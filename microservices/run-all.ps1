$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$preferredJava = Join-Path $env:USERPROFILE ".vscode\extensions\redhat.java-1.54.0-win32-x64\jre\21.0.10-win32-x86_64\bin\java.exe"
$java = if (Test-Path $preferredJava) { $preferredJava } else { "java" }

$env:CONFIG_SERVER_URL = "http://localhost:8888"
$env:EUREKA_URL = "http://localhost:8761/eureka/"
$env:CONFIG_REPO = "file:$($root.Replace('\','/'))/config-repository"

$services = @(
    @{ Name = "discovery-server"; Port = 8761; Wait = 25 },
    @{ Name = "config-server"; Port = 8888; Wait = 20 },
    @{ Name = "user-service"; Port = 8081; Wait = 45 },
    @{ Name = "product-service"; Port = 8082; Wait = 45 },
    @{ Name = "order-service"; Port = 8083; Wait = 45 },
    @{ Name = "api-gateway"; Port = 8080; Wait = 45 }
)

function Test-Health {
    param([int]$Port)

    try {
        $response = Invoke-WebRequest -UseBasicParsing "http://localhost:$Port/actuator/health" -TimeoutSec 5
        return $response.StatusCode -eq 200
    } catch {
        return $false
    }
}

function Wait-Health {
    param(
        [string]$Name,
        [int]$Port,
        [int]$Seconds
    )

    $deadline = (Get-Date).AddSeconds($Seconds)
    while ((Get-Date) -lt $deadline) {
        if (Test-Health -Port $Port) {
            Write-Host "$Name is UP on port $Port"
            return $true
        }
        Start-Sleep -Seconds 2
    }

    Write-Warning "$Name did not become healthy on port $Port. Check $Name\run.err.log and $Name\run.out.log"
    return $false
}

foreach ($service in $services) {
    if (Test-Health -Port $service.Port) {
        Write-Host "$($service.Name) is already running on port $($service.Port)"
        continue
    }

    $serviceDir = Join-Path $root $service.Name
    $jar = Join-Path $serviceDir "target\$($service.Name)-1.0.0.jar"
    if (-not (Test-Path $jar)) {
        throw "Jar not found: $jar"
    }

    Write-Host "Starting $($service.Name)..."
    Start-Process `
        -FilePath $java `
        -ArgumentList @("-jar", $jar) `
        -WorkingDirectory $serviceDir `
        -RedirectStandardOutput (Join-Path $serviceDir "run.out.log") `
        -RedirectStandardError (Join-Path $serviceDir "run.err.log") `
        -WindowStyle Hidden

    [void](Wait-Health -Name $service.Name -Port $service.Port -Seconds $service.Wait)
}

Write-Host ""
Write-Host "API Gateway:      http://localhost:8080"
Write-Host "Eureka Dashboard: http://localhost:8761"
Write-Host "Config Server:    http://localhost:8888/user-service/default"
