$ErrorActionPreference = "Stop"

$root = Split-Path -Parent $PSScriptRoot
$assetsDir = Join-Path $root "assets"
$pngFile = Join-Path $assetsDir "app-icon.png"
$icoFile = Join-Path $assetsDir "app-icon.ico"

New-Item -ItemType Directory -Force -Path $assetsDir | Out-Null

Add-Type -AssemblyName System.Drawing

function New-Brush($color) {
    return New-Object System.Drawing.SolidBrush -ArgumentList ([System.Drawing.ColorTranslator]::FromHtml($color))
}

function New-Pen($color, $width) {
    return New-Object System.Drawing.Pen -ArgumentList ([System.Drawing.ColorTranslator]::FromHtml($color)), $width
}

function New-RoundedRectangle($x, $y, $width, $height, $radius) {
    $path = New-Object System.Drawing.Drawing2D.GraphicsPath
    $path.AddArc($x, $y, $radius, $radius, 180, 90)
    $path.AddArc($x + $width - $radius, $y, $radius, $radius, 270, 90)
    $path.AddArc($x + $width - $radius, $y + $height - $radius, $radius, $radius, 0, 90)
    $path.AddArc($x, $y + $height - $radius, $radius, $radius, 90, 90)
    $path.CloseFigure()
    return $path
}

$bitmap = New-Object System.Drawing.Bitmap 256, 256
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)

try {
    $graphics.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $graphics.TextRenderingHint = [System.Drawing.Text.TextRenderingHint]::ClearTypeGridFit
    $graphics.Clear([System.Drawing.Color]::Transparent)

    $background = New-RoundedRectangle 10 10 236 236 42
    $graphics.FillPath((New-Brush "#16191d"), $background)
    $graphics.DrawPath((New-Pen "#2f6fb2" 7), $background)

    $lensBrush = New-Brush "#2f8cff"
    $lensPen = New-Pen "#b9ddff" 8
    $graphics.FillEllipse($lensBrush, 58, 48, 118, 118)
    $graphics.DrawEllipse($lensPen, 58, 48, 118, 118)

    $handlePen = New-Pen "#b9ddff" 17
    $handlePen.StartCap = [System.Drawing.Drawing2D.LineCap]::Round
    $handlePen.EndCap = [System.Drawing.Drawing2D.LineCap]::Round
    $graphics.DrawLine($handlePen, 151, 147, 198, 194)

    $cropPen = New-Pen "#ffffff" 7
    $graphics.DrawLine($cropPen, 48, 190, 48, 154)
    $graphics.DrawLine($cropPen, 48, 190, 84, 190)
    $graphics.DrawLine($cropPen, 208, 66, 208, 102)
    $graphics.DrawLine($cropPen, 208, 66, 172, 66)

    $font = New-Object System.Drawing.Font "Segoe UI", 43, ([System.Drawing.FontStyle]::Bold), ([System.Drawing.GraphicsUnit]::Pixel)
    $textBrush = New-Brush "#ffffff"
    $format = New-Object System.Drawing.StringFormat
    $format.Alignment = [System.Drawing.StringAlignment]::Center
    $format.LineAlignment = [System.Drawing.StringAlignment]::Center
    $textRectangle = New-Object System.Drawing.RectangleF 0, 166, 256, 54
    $graphics.DrawString("OCR", $font, $textBrush, $textRectangle, $format)

    $bitmap.Save($pngFile, [System.Drawing.Imaging.ImageFormat]::Png)

    $pngStream = New-Object System.IO.MemoryStream
    $bitmap.Save($pngStream, [System.Drawing.Imaging.ImageFormat]::Png)
    $pngBytes = $pngStream.ToArray()

    $fileStream = [System.IO.File]::Create($icoFile)
    $writer = New-Object System.IO.BinaryWriter $fileStream
    try {
        $writer.Write([UInt16]0)
        $writer.Write([UInt16]1)
        $writer.Write([UInt16]1)
        $writer.Write([Byte]0)
        $writer.Write([Byte]0)
        $writer.Write([Byte]0)
        $writer.Write([Byte]0)
        $writer.Write([UInt16]1)
        $writer.Write([UInt16]32)
        $writer.Write([UInt32]$pngBytes.Length)
        $writer.Write([UInt32]22)
        $writer.Write($pngBytes)
    }
    finally {
        $writer.Dispose()
        $fileStream.Dispose()
        $pngStream.Dispose()
    }
}
finally {
    $graphics.Dispose()
    $bitmap.Dispose()
}

Write-Host "Wrote $pngFile"
Write-Host "Wrote $icoFile"
