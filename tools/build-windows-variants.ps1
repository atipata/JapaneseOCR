param(
    [string] $JdkHome = $env:JAVA_HOME,
    [string] $TesseractHome = $env:TESSERACT_HOME,
    [string] $IconFile = ""
)

$ErrorActionPreference = "Stop"

$scriptDir = $PSScriptRoot
$buildScript = Join-Path $scriptDir "build-windows-app.ps1"

$commonArgs = @{}
if (![string]::IsNullOrWhiteSpace($JdkHome)) {
    $commonArgs["JdkHome"] = $JdkHome
}
if (![string]::IsNullOrWhiteSpace($IconFile)) {
    $commonArgs["IconFile"] = $IconFile
}

Write-Host "Building version without bundled OCR..."
& $buildScript @commonArgs
if ($LASTEXITCODE -ne 0) {
    throw "Build without bundled OCR failed."
}

$ocrArgs = @{} + $commonArgs
if (![string]::IsNullOrWhiteSpace($TesseractHome)) {
    $ocrArgs["TesseractHome"] = $TesseractHome
}

Write-Host "Building version with bundled Tesseract OCR..."
& $buildScript @ocrArgs -BundleTesseract
if ($LASTEXITCODE -ne 0) {
    throw "Build with bundled OCR failed."
}

Write-Host "Built both versions:"
Write-Host "  dist\Japanese OCR"
Write-Host "  dist\Japanese OCR With OCR"
