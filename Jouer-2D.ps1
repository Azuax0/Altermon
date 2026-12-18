param([switch]$Verifier)
$ErrorActionPreference = 'Stop'
Set-Location -LiteralPath $PSScriptRoot

# Prefer an installed JDK/Maven, with support for the local tools folder.
if (-not $env:JAVA_HOME -or -not (Test-Path -LiteralPath (Join-Path $env:JAVA_HOME 'bin\java.exe'))) {
    $jdk = Get-ChildItem -LiteralPath (Join-Path $env:USERPROFILE 'tools') -Directory -Filter 'jdk-21*' -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($jdk) { $env:JAVA_HOME = $jdk.FullName }
}
$maven = Get-Command mvn.cmd -ErrorAction SilentlyContinue
if ($maven) { $mavenPath = $maven.Source }
else {
    $localMaven = Get-ChildItem -LiteralPath (Join-Path $env:USERPROFILE 'tools') -Directory -Filter 'apache-maven-*' -ErrorAction SilentlyContinue | Sort-Object Name -Descending | Select-Object -First 1
    if ($localMaven) { $mavenPath = Join-Path $localMaven.FullName 'bin\mvn.cmd' }
}
if (-not $mavenPath) { throw 'Installe Java 21 et Maven 3.9, puis relance Jouer-2D.cmd.' }
if ($Verifier) { & $mavenPath test }
else { & $mavenPath compile javafx:run }
exit $LASTEXITCODE
