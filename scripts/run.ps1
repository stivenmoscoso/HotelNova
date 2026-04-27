$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

if (-not (Test-Path ".env")) {
  Write-Host "Missing .env file."
  Write-Host "Create it from .env.example:"
  Write-Host "  Copy-Item .env.example .env"
  exit 1
}

Get-Content ".env" | ForEach-Object {
  $line = $_.Trim()
  if ($line -eq "" -or $line.StartsWith("#")) { return }
  $parts = $line.Split("=", 2)
  if ($parts.Length -ne 2) { return }
  $name = $parts[0].Trim()
  $value = $parts[1].Trim()
  [System.Environment]::SetEnvironmentVariable($name, $value, "Process")
}

Write-Host "Running tests..."
mvn -q test

Write-Host "Starting HotelNova (Swing UI)..."
mvn -q exec:java -Dexec.mainClass=com.hotelnova.Main

