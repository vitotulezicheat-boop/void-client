param(
    [Parameter(ValueFromRemainingArguments = $true)]
    [string[]] $GradleArguments
)
$ErrorActionPreference = 'Stop'
$GradleVersion = '9.6.0'
# Windows PowerShell 5.1 can treat stderr text as a fatal error under 'Stop'.
$ErrorActionPreference = 'Continue'
$JavaText = (& java -version 2>&1 | Out-String)
$ErrorActionPreference = 'Stop'
if ($JavaText -notmatch 'version "([0-9]+)') {
    throw 'Java was not found. Install a 64-bit JDK 25 and ensure java.exe is on PATH.'
}
$JavaMajor = [int]$Matches[1]
if ($JavaMajor -lt 25) {
    throw "Java 25 or newer is required. Detected Java $JavaMajor. Install JDK 25, set JAVA_HOME, and retry."
}
$BootstrapRoot = Join-Path $env:USERPROFILE '.gradle\bootstrap'
$GradleHome = Join-Path $BootstrapRoot "gradle-$GradleVersion"
$GradleExe = Join-Path $GradleHome 'bin\gradle.bat'
if (-not (Test-Path $GradleExe)) {
    New-Item -ItemType Directory -Force -Path $BootstrapRoot | Out-Null
    $Zip = Join-Path $env:TEMP "gradle-$GradleVersion-bin.zip"
    $Url = "https://services.gradle.org/distributions/gradle-$GradleVersion-bin.zip"
    Write-Host "Downloading Gradle $GradleVersion..."
    Invoke-WebRequest -Uri $Url -OutFile $Zip
    Expand-Archive -LiteralPath $Zip -DestinationPath $BootstrapRoot -Force
    Remove-Item $Zip -Force
}
if (-not $GradleArguments -or $GradleArguments.Count -eq 0) {
    $GradleArguments = @('buildFull', 'buildVisuals')
}
$ErrorActionPreference = 'Continue'
& $GradleExe @GradleArguments
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
Write-Host ''
Write-Host 'Build completed. Check build\libs for the requested JAR(s).'
