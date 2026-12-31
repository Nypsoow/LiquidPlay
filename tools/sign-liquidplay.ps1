param(
    [Parameter(Mandatory=$true)][string]$InputApk,
    [Parameter(Mandatory=$true)][string]$OutputApk,
    [string]$SigningDirectory = (Join-Path $PSScriptRoot '../../.liquidplay-signing'),
    [string]$BuildTools = (Join-Path $PSScriptRoot '../../.liquidplay-tools/android-16')
)
$ErrorActionPreference = 'Stop'
$inputPath = (Resolve-Path -LiteralPath $InputApk).Path
$outputPath = [IO.Path]::GetFullPath($OutputApk)
if ($inputPath -eq $outputPath -or (Test-Path -LiteralPath $outputPath)) {
    throw 'Choose a new output file.'
}
$secure = Get-Content -LiteralPath (Join-Path $SigningDirectory 'password.dpapi') | ConvertTo-SecureString
$env:LIQUIDPLAY_KEY_PASSWORD = [Net.NetworkCredential]::new('', $secure).Password
$javaHome = $env:JAVA_HOME
$env:JAVA_HOME = Split-Path (Split-Path (Get-Command keytool.exe).Source)
$aligned = Join-Path ([IO.Path]::GetTempPath()) ([Guid]::NewGuid().ToString() + '.apk')
try {
    & (Join-Path $BuildTools 'zipalign.exe') -P 16 -f 4 $inputPath $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK alignment failed.' }
    & (Join-Path $BuildTools 'apksigner.bat') sign --ks (Join-Path $SigningDirectory 'liquidplay-v1.p12') --ks-key-alias liquidplay-v1 --ks-pass env:LIQUIDPLAY_KEY_PASSWORD --key-pass env:LIQUIDPLAY_KEY_PASSWORD --v4-signing-enabled false --out $outputPath $aligned
    if ($LASTEXITCODE -ne 0) { throw 'APK signing failed.' }
    & (Join-Path $BuildTools 'apksigner.bat') verify --min-sdk-version 30 --max-sdk-version 30 $outputPath
    if ($LASTEXITCODE -ne 0) { throw 'APK verification failed.' }
} finally {
    Remove-Item Env:LIQUIDPLAY_KEY_PASSWORD -ErrorAction SilentlyContinue
    $env:JAVA_HOME = $javaHome
    $secure = $null
    if (Test-Path -LiteralPath $aligned) { Remove-Item -LiteralPath $aligned }
}
