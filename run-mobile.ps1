$ErrorActionPreference = 'Stop'

$physicalInterfaces = Get-NetAdapter -Physical |
    Where-Object { $_.Status -eq 'Up' } |
    Select-Object -ExpandProperty ifIndex
$hostAddress = Get-NetIPAddress -AddressFamily IPv4 |
    Where-Object { $_.InterfaceIndex -in $physicalInterfaces -and $_.AddressState -eq 'Preferred' -and $_.IPAddress -notmatch '^(127\.|169\.254\.)' } |
    Select-Object -First 1 -ExpandProperty IPAddress

if (-not $hostAddress) {
    Write-Error 'Не удалось определить локальный IPv4-адрес компьютера.'
    exit 1
}

Push-Location $PSScriptRoot
try {
    docker compose up --build -d
    if ($LASTEXITCODE -ne 0) {
        throw 'Не удалось запустить Docker Compose.'
    }
}
finally {
    Pop-Location
}

Write-Host ''
Write-Host 'Откройте эту ссылку на телефоне, подключённом к той же Wi-Fi сети:' -ForegroundColor Green
Write-Host "http://${hostAddress}:8080" -ForegroundColor Cyan
Write-Host 'Не используйте localhost на телефоне: он указывает на сам телефон.'
