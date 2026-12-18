param([switch]$Tour)
$ErrorActionPreference = 'Stop'
$projectRoot = Split-Path -Parent $PSScriptRoot
$godotExe = Join-Path $PSScriptRoot 'godot\Godot_v4.5.1-stable_win64_console.exe'
$godotGuiExe = Join-Path $PSScriptRoot 'godot\Godot_v4.5.1-stable_win64.exe'
foreach ($requiredExe in @($godotExe, $godotGuiExe)) {
    if (-not (Test-Path -LiteralPath $requiredExe -PathType Leaf)) { throw "Godot 4.5.1 introuvable : $requiredExe" }
}
$artifactDir = Join-Path $projectRoot 'artifacts'
New-Item -ItemType Directory -Path $artifactDir -Force | Out-Null
function Invoke-GodotCheck([string]$LogName, [string[]]$GodotArguments) {
    $logPath = Join-Path $artifactDir $LogName
    & $godotExe --path $projectRoot --log-file $logPath @GodotArguments
    $code = $LASTEXITCODE
    if ($code -ne 0) { throw "Godot a termine avec le code $code. Voir $logPath" }
    if (-not (Test-Path -LiteralPath $logPath -PathType Leaf)) { throw "Godot n'a pas cree le journal : $logPath" }
    if (Select-String -LiteralPath $logPath -Pattern 'SCRIPT ERROR:|ERROR:|Parse Error:|Failed Tests: [1-9]' -Quiet) {
        throw "Erreur detectee dans $logPath"
    }
}
Invoke-GodotCheck 'import-final.log' @('--headless', '--editor', '--quit')
Invoke-GodotCheck 'gut-final.log' @('--headless', '--fixed-fps', '60', '-s', 'addons/gut/gut_cmdln.gd', '-gdir=res://tests', '-gexit')
if ($Tour) {
    Invoke-GodotCheck 'visual-tour.log' @('--', '--tour')
}
Write-Host 'Validation terminee avec succes.'
