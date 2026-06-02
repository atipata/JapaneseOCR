param(
    [string] $JdkHome = $env:JAVA_HOME,
    [switch] $BundleTesseract,
    [string] $TesseractHome = $env:TESSERACT_HOME,
    [ValidateSet("app-image", "exe", "msi")]
    [string] $Type = "app-image"
)

$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$rootPath = (Resolve-Path -LiteralPath $root).Path
$buildDir = Join-Path $root "build"
$classesDir = Join-Path $buildDir "classes"
$packageInputDir = Join-Path $buildDir "package-input"
$distDir = Join-Path $root "dist"
$jarName = "JapaneseOCR.jar"
$jarFile = Join-Path $packageInputDir $jarName
$appName = if ($BundleTesseract) { "Japanese OCR With OCR" } else { "Japanese OCR" }
$iconPng = Join-Path $root "assets\app-icon.png"
$iconIco = Join-Path $root "assets\app-icon.ico"

function Resolve-JdkHome {
    param([string] $RequestedJdkHome)

    if (![string]::IsNullOrWhiteSpace($RequestedJdkHome)) {
        return $RequestedJdkHome
    }

    $defaultJdk = "C:\Program Files\Java\jdk-23"
    if (Test-Path -LiteralPath (Join-Path $defaultJdk "bin\javac.exe")) {
        return $defaultJdk
    }

    $javacCommand = Get-Command javac.exe -ErrorAction SilentlyContinue
    if ($null -ne $javacCommand) {
        return Split-Path -Parent (Split-Path -Parent $javacCommand.Source)
    }

    throw "Could not find a JDK. Set JAVA_HOME or pass -JdkHome `"C:\Program Files\Java\jdk-23`"."
}

function Resolve-TesseractHome {
    param([string] $RequestedTesseractHome)

    if (![string]::IsNullOrWhiteSpace($RequestedTesseractHome)) {
        return $RequestedTesseractHome
    }

    $defaultTesseract = "C:\Program Files\Tesseract-OCR"
    if (Test-Path -LiteralPath (Join-Path $defaultTesseract "tesseract.exe")) {
        return $defaultTesseract
    }

    throw "Could not find Tesseract. Install Tesseract OCR or pass -TesseractHome `"C:\Program Files\Tesseract-OCR`"."
}

function Remove-WorkspaceDirectory {
    param([string] $Path)

    if (!(Test-Path -LiteralPath $Path)) {
        return
    }

    $resolvedPath = (Resolve-Path -LiteralPath $Path).Path
    if (!$resolvedPath.StartsWith($rootPath, [System.StringComparison]::OrdinalIgnoreCase)) {
        throw "Refusing to remove path outside workspace: $resolvedPath"
    }

    Remove-Item -LiteralPath $resolvedPath -Recurse -Force
}

function Invoke-Native {
    param(
        [Parameter(Mandatory = $true)]
        [string] $FilePath,
        [Parameter(ValueFromRemainingArguments = $true)]
        [string[]] $Arguments
    )

    & $FilePath @Arguments
    if ($LASTEXITCODE -ne 0) {
        throw "Command failed with exit code ${LASTEXITCODE}: $FilePath"
    }
}

$JdkHome = Resolve-JdkHome $JdkHome
$javac = Join-Path $JdkHome "bin\javac.exe"
$jar = Join-Path $JdkHome "bin\jar.exe"
$jpackage = Join-Path $JdkHome "bin\jpackage.exe"

if (!(Test-Path -LiteralPath $javac) -or !(Test-Path -LiteralPath $jar) -or !(Test-Path -LiteralPath $jpackage)) {
    throw "JDK tools not found in $JdkHome"
}

if ($BundleTesseract) {
    $TesseractHome = Resolve-TesseractHome $TesseractHome
    if (!(Test-Path -LiteralPath (Join-Path $TesseractHome "tesseract.exe"))) {
        throw "tesseract.exe not found in $TesseractHome"
    }
    foreach ($languageFile in @("eng.traineddata", "jpn.traineddata", "jpn_vert.traineddata")) {
        $trainedDataFile = Join-Path $TesseractHome "tessdata\$languageFile"
        if (!(Test-Path -LiteralPath $trainedDataFile)) {
            throw "Required OCR language file not found: $trainedDataFile"
        }
    }
}

& (Join-Path $PSScriptRoot "create-app-icon.ps1")

Remove-WorkspaceDirectory $buildDir
if ($Type -eq "app-image") {
    Remove-WorkspaceDirectory (Join-Path $distDir $appName)
}

New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
New-Item -ItemType Directory -Force -Path $packageInputDir | Out-Null
New-Item -ItemType Directory -Force -Path $distDir | Out-Null

$sourcesFile = Join-Path $buildDir "sources.txt"
$sourceFiles = Get-ChildItem -Path (Join-Path $root "main\src") -Recurse -Filter *.java |
    Sort-Object FullName |
    ForEach-Object { $_.FullName }
$utf8NoBom = New-Object System.Text.UTF8Encoding $false
[System.IO.File]::WriteAllLines($sourcesFile, [string[]] $sourceFiles, $utf8NoBom)

Invoke-Native $javac "--release" "23" "-encoding" "UTF-8" "-d" $classesDir "@$sourcesFile"
Invoke-Native $jar "--create" "--file" $jarFile "--main-class" "Main" "-C" $classesDir "."

Copy-Item -LiteralPath (Join-Path $root "global-hotkey-listener.ps1") -Destination $packageInputDir -Force
Copy-Item -LiteralPath (Join-Path $root "furigana-dictionary.tsv") -Destination $packageInputDir -Force
Copy-Item -LiteralPath $iconPng -Destination $packageInputDir -Force

if ($BundleTesseract) {
    $tesseractDestination = Join-Path $packageInputDir "tesseract"
    New-Item -ItemType Directory -Force -Path $tesseractDestination | Out-Null
    Get-ChildItem -LiteralPath $TesseractHome -Force |
        Copy-Item -Destination $tesseractDestination -Recurse -Force
}

$jpackageArgs = @(
    "--type", $Type,
    "--name", $appName,
    "--app-version", "1.0.0",
    "--vendor", "Japanese OCR",
    "--input", $packageInputDir,
    "--main-jar", $jarName,
    "--main-class", "Main",
    "--dest", $distDir,
    "--icon", $iconIco,
    "--java-options", "--enable-native-access=ALL-UNNAMED"
)

if ($Type -ne "app-image") {
    $jpackageArgs += @("--win-dir-chooser", "--win-menu", "--win-shortcut")
}

Invoke-Native $jpackage @jpackageArgs

if ($Type -eq "app-image") {
    Write-Host "Built app: $(Join-Path $distDir "$appName\$appName.exe")"
} else {
    Write-Host "Built installer in: $distDir"
}
