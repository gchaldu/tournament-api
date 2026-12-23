# Verifica el entorno, el harness y el codigo, en ese orden.
Set-Location (Join-Path $PSScriptRoot "..")

Write-Host "1/3 Entorno"
$dockerRunning = $false
if (Get-Command docker -ErrorAction SilentlyContinue) {
    & docker info *> $null
    $dockerRunning = $LASTEXITCODE -eq 0
}
if (-not $dockerRunning) {
    Write-Host "[ERROR] Docker no esta corriendo. Abrilo y volve a ejecutar el script."
    exit 1
}
Write-Host "[OK] Docker esta corriendo"

Write-Host "2/3 Harness"
$requiredFiles = @(
    "AGENTS.md"
    "opencode.json"
    "docs/constitution.md"
    ".opencode/commands/spec.md"
    ".opencode/commands/design.md"
    ".opencode/commands/tasks.md"
    ".opencode/commands/apply.md"
    ".opencode/commands/verify.md"
    "sdd/templates/spec.md"
    "sdd/templates/design.md"
    "sdd/templates/tasks.md"
    "sdd/templates/progress.md"
    "sdd/templates/verification.md"
    "config/pmd/ruleset.xml"
)
foreach ($requiredFile in $requiredFiles) {
    if (-not (Test-Path $requiredFile -PathType Leaf)) {
        Write-Host "[ERROR] Falta $requiredFile"
        exit 1
    }
}
foreach ($skillDirectory in Get-ChildItem ".agents/skills" -Directory) {
    $skillFile = ".agents/skills/$($skillDirectory.Name)/SKILL.md"
    if (-not (Test-Path $skillFile -PathType Leaf)) {
        Write-Host "[ERROR] Falta $skillFile"
        exit 1
    }
}
Write-Host "[OK] El harness esta completo"

Write-Host "3/3 Codigo"
& .\mvnw.cmd verify
exit $LASTEXITCODE
