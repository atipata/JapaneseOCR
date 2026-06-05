param(
    [string] $JdkHome = $env:JAVA_HOME,
    [switch] $BundleTesseract,
    [switch] $BundlePaddleOcr,
    [switch] $NoOcrPathSettings,
    [string] $TesseractHome = $env:TESSERACT_HOME,
    [string] $PaddleOcrPython = $env:PADDLEOCR_PYTHON,
    [string] $IconFile = "",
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
$appName = if ($BundleTesseract -and $BundlePaddleOcr) { "Japanese OCR Built In OCR" } elseif ($NoOcrPathSettings) { "Japanese OCR No OCR Paths" } elseif ($BundleTesseract) { "Japanese OCR With OCR" } else { "Japanese OCR" }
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

function Resolve-PaddleOcrPython {
    param([string] $RequestedPaddleOcrPython)

    if (![string]::IsNullOrWhiteSpace($RequestedPaddleOcrPython)) {
        return $RequestedPaddleOcrPython
    }

    $paddleCommand = Get-Command paddleocr.exe -ErrorAction SilentlyContinue
    if ($null -ne $paddleCommand) {
        $candidate = Join-Path (Split-Path -Parent (Split-Path -Parent $paddleCommand.Source)) "python.exe"
        if (Test-Path -LiteralPath $candidate) {
            return $candidate
        }
    }

    $defaultMiniconda = Join-Path $env:USERPROFILE "miniconda3\python.exe"
    if (Test-Path -LiteralPath $defaultMiniconda) {
        return $defaultMiniconda
    }

    throw "Could not find a Python environment with PaddleOCR. Pass -PaddleOcrPython `"C:\path\to\python.exe`"."
}

function Convert-IcoToPng {
    param(
        [string] $SourceIco,
        [string] $DestinationPng
    )

    $bytes = [System.IO.File]::ReadAllBytes($SourceIco)
    if ($bytes.Length -lt 22) {
        throw "Invalid icon file: $SourceIco"
    }

    $reserved = [System.BitConverter]::ToUInt16($bytes, 0)
    $type = [System.BitConverter]::ToUInt16($bytes, 2)
    $count = [System.BitConverter]::ToUInt16($bytes, 4)
    if ($reserved -ne 0 -or $type -ne 1 -or $count -lt 1) {
        throw "Invalid icon file: $SourceIco"
    }

    $bestEntry = $null
    for ($index = 0; $index -lt $count; $index++) {
        $entryOffset = 6 + ($index * 16)
        if ($entryOffset + 15 -ge $bytes.Length) {
            continue
        }

        $width = [int] $bytes[$entryOffset]
        $height = [int] $bytes[$entryOffset + 1]
        if ($width -eq 0) {
            $width = 256
        }
        if ($height -eq 0) {
            $height = 256
        }

        $bitDepth = [System.BitConverter]::ToUInt16($bytes, $entryOffset + 6)
        $imageSize = [int] [System.BitConverter]::ToUInt32($bytes, $entryOffset + 8)
        $imageOffset = [int] [System.BitConverter]::ToUInt32($bytes, $entryOffset + 12)
        if ($imageSize -le 0 -or $imageOffset -lt 0 -or $imageOffset + $imageSize -gt $bytes.Length) {
            continue
        }

        $score = ($width * $height * 1000) + $bitDepth
        if ($null -eq $bestEntry -or $score -gt $bestEntry.Score) {
            $bestEntry = [PSCustomObject]@{
                Width = $width
                Height = $height
                BitDepth = $bitDepth
                Offset = $imageOffset
                Size = $imageSize
                Score = $score
            }
        }
    }

    if ($null -eq $bestEntry) {
        throw "No valid image found inside icon file: $SourceIco"
    }

    $pngSignature = [byte[]](0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)
    $isPng = $bestEntry.Size -ge $pngSignature.Length
    for ($index = 0; $index -lt $pngSignature.Length -and $isPng; $index++) {
        if ($bytes[$bestEntry.Offset + $index] -ne $pngSignature[$index]) {
            $isPng = $false
        }
    }

    if ($isPng) {
        $pngBytes = New-Object byte[] $bestEntry.Size
        [System.Array]::Copy($bytes, $bestEntry.Offset, $pngBytes, 0, $bestEntry.Size)
        [System.IO.File]::WriteAllBytes($DestinationPng, $pngBytes)
        return
    }

    Add-Type -AssemblyName System.Drawing
    $icon = New-Object System.Drawing.Icon -ArgumentList $SourceIco
    $bitmap = $icon.ToBitmap()
    try {
        $bitmap.Save($DestinationPng, [System.Drawing.Imaging.ImageFormat]::Png)
    }
    finally {
        $bitmap.Dispose()
        $icon.Dispose()
    }
}

function New-SquareBitmap {
    param(
        [System.Drawing.Image] $SourceImage,
        [int] $Size
    )

    $bitmap = New-Object System.Drawing.Bitmap -ArgumentList $Size, $Size, ([System.Drawing.Imaging.PixelFormat]::Format32bppArgb)
    $graphics = [System.Drawing.Graphics]::FromImage($bitmap)
    try {
        $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::HighQuality
        $graphics.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
        $graphics.PixelOffsetMode = [System.Drawing.Drawing2D.PixelOffsetMode]::HighQuality
        $graphics.Clear([System.Drawing.Color]::Transparent)

        $scale = [Math]::Min($Size / $SourceImage.Width, $Size / $SourceImage.Height)
        $width = [Math]::Max(1, [int] [Math]::Round($SourceImage.Width * $scale))
        $height = [Math]::Max(1, [int] [Math]::Round($SourceImage.Height * $scale))
        $x = [int] [Math]::Round(($Size - $width) / 2)
        $y = [int] [Math]::Round(($Size - $height) / 2)

        $graphics.DrawImage($SourceImage, $x, $y, $width, $height)
    }
    finally {
        $graphics.Dispose()
    }

    return $bitmap
}

function Convert-PngToIconAssets {
    param(
        [string] $SourcePng,
        [string] $DestinationPng,
        [string] $DestinationIco
    )

    Add-Type -AssemblyName System.Drawing
    $sourceImage = [System.Drawing.Image]::FromFile($SourcePng)
    try {
        $previewBitmap = New-SquareBitmap $sourceImage 256
        try {
            $previewBitmap.Save($DestinationPng, [System.Drawing.Imaging.ImageFormat]::Png)
        }
        finally {
            $previewBitmap.Dispose()
        }

        $entries = New-Object System.Collections.ArrayList
        foreach ($size in @(16, 24, 32, 48, 64, 128, 256)) {
            $bitmap = New-SquareBitmap $sourceImage $size
            $memoryStream = New-Object System.IO.MemoryStream
            try {
                $bitmap.Save($memoryStream, [System.Drawing.Imaging.ImageFormat]::Png)
                [void] $entries.Add([PSCustomObject]@{
                    Size = $size
                    Bytes = $memoryStream.ToArray()
                })
            }
            finally {
                $memoryStream.Dispose()
                $bitmap.Dispose()
            }
        }

        $fileStream = [System.IO.File]::Create($DestinationIco)
        $writer = New-Object System.IO.BinaryWriter $fileStream
        try {
            $writer.Write([UInt16]0)
            $writer.Write([UInt16]1)
            $writer.Write([UInt16]$entries.Count)

            $imageOffset = 6 + (16 * $entries.Count)
            foreach ($entry in $entries) {
                $iconSize = if ($entry.Size -eq 256) { 0 } else { $entry.Size }
                $writer.Write([Byte]$iconSize)
                $writer.Write([Byte]$iconSize)
                $writer.Write([Byte]0)
                $writer.Write([Byte]0)
                $writer.Write([UInt16]1)
                $writer.Write([UInt16]32)
                $writer.Write([UInt32]$entry.Bytes.Length)
                $writer.Write([UInt32]$imageOffset)
                $imageOffset += $entry.Bytes.Length
            }

            foreach ($entry in $entries) {
                $writer.Write([byte[]]$entry.Bytes)
            }
        }
        finally {
            $writer.Dispose()
            $fileStream.Dispose()
        }
    }
    finally {
        $sourceImage.Dispose()
    }
}

function Set-AppIcon {
    param([string] $RequestedIconFile)

    if ([string]::IsNullOrWhiteSpace($RequestedIconFile)) {
        if ((Test-Path -LiteralPath $iconIco) -and (Test-Path -LiteralPath $iconPng)) {
            Write-Host "Using existing icon: $iconIco"
            return
        }
        if (Test-Path -LiteralPath $iconPng) {
            Convert-PngToIconAssets $iconPng $iconPng $iconIco
            Write-Host "Using existing PNG icon: $iconPng"
            return
        }
        & (Join-Path $PSScriptRoot "create-app-icon.ps1")
        if ($LASTEXITCODE -ne 0) {
            throw "Icon generation failed."
        }
        return
    }

    $resolvedIconFile = (Resolve-Path -LiteralPath $RequestedIconFile).Path
    $extension = [System.IO.Path]::GetExtension($resolvedIconFile)

    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $iconIco) | Out-Null

    if ($extension.Equals(".ico", [System.StringComparison]::OrdinalIgnoreCase)) {
        if (!$resolvedIconFile.Equals($iconIco, [System.StringComparison]::OrdinalIgnoreCase)) {
            Copy-Item -LiteralPath $resolvedIconFile -Destination $iconIco -Force
        }
        Convert-IcoToPng $iconIco $iconPng
    } elseif ($extension.Equals(".png", [System.StringComparison]::OrdinalIgnoreCase)) {
        Convert-PngToIconAssets $resolvedIconFile $iconPng $iconIco
    } else {
        throw "Custom app icon must be a .png or .ico file: $resolvedIconFile"
    }

    Write-Host "Using custom icon: $resolvedIconFile"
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

if ($BundlePaddleOcr) {
    $PaddleOcrPython = Resolve-PaddleOcrPython $PaddleOcrPython
    if (!(Test-Path -LiteralPath $PaddleOcrPython)) {
        throw "PaddleOCR Python not found: $PaddleOcrPython"
    }
    Invoke-Native $PaddleOcrPython "-c" "import paddleocr, paddle, paddlex"
}

Set-AppIcon $IconFile

Remove-WorkspaceDirectory $buildDir
if ($Type -eq "app-image") {
    Remove-WorkspaceDirectory (Join-Path $distDir $appName)
}

New-Item -ItemType Directory -Force -Path $classesDir | Out-Null
New-Item -ItemType Directory -Force -Path $packageInputDir | Out-Null
New-Item -ItemType Directory -Force -Path $distDir | Out-Null

if ($BundlePaddleOcr) {
    $paddleOcrRoot = Split-Path -Parent $PaddleOcrPython
    $paddleOcrRuntimeDir = Join-Path $buildDir "paddleocr-runtime"
    Invoke-Native $PaddleOcrPython (Join-Path $root "tools\build-paddleocr-runtime.py") "--source" $paddleOcrRoot "--dest" $paddleOcrRuntimeDir
}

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

if ($BundlePaddleOcr) {
    Copy-Item -LiteralPath $paddleOcrRuntimeDir -Destination (Join-Path $packageInputDir "paddleocr") -Recurse -Force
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

if ($NoOcrPathSettings) {
    $jpackageArgs += @("--java-options", "-Djapaneseocr.hideOcrPathSettings=true")
}

if ($Type -ne "app-image") {
    $jpackageArgs += @("--win-dir-chooser", "--win-menu", "--win-shortcut")
}

Invoke-Native $jpackage @jpackageArgs

if ($Type -eq "app-image") {
    Write-Host "Built app: $(Join-Path $distDir "$appName\$appName.exe")"
} else {
    Write-Host "Built installer in: $distDir"
}
