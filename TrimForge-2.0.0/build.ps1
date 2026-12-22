$ErrorActionPreference = 'Stop'
Write-Host 'Building TrimForge 2.0.0 for Spigot 1.21.1...' -ForegroundColor Cyan
mvn -U clean package
if ($LASTEXITCODE -ne 0) {
    throw 'Maven build failed. Check that Java 21 and Maven are installed.'
}
Write-Host 'Built: target/TrimForge-2.0.0.jar' -ForegroundColor Green
