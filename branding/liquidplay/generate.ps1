param()
$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Drawing
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$source = [Drawing.Image]::FromFile((Join-Path $PSScriptRoot 'liquidplay-brand.png'))
$res = Join-Path $root 'app/src/main/res'
function New-Canvas([int]$width, [int]$height) {
    return [Drawing.Bitmap]::new($width, $height, [Drawing.Imaging.PixelFormat]::Format32bppArgb)
}
function Get-Graphics($bitmap) {
    $g = [Drawing.Graphics]::FromImage($bitmap)
    $g.SmoothingMode = [Drawing.Drawing2D.SmoothingMode]::AntiAlias
    $g.InterpolationMode = [Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $g.PixelOffsetMode = [Drawing.Drawing2D.PixelOffsetMode]::HighQuality
    return $g
}
function Save-Png($bitmap, [string]$path) {
    [IO.Directory]::CreateDirectory((Split-Path $path)) | Out-Null
    $bitmap.Save($path, [Drawing.Imaging.ImageFormat]::Png)
}
try {
    if ($source.Width -ne 1672 -or $source.Height -ne 941) { throw 'Unexpected reference dimensions' }
    # Isolate the rounded brand tile from the supplied artwork.
    $crop = New-Canvas 372 372
    $cg = Get-Graphics $crop
    $cg.DrawImage($source, [Drawing.Rectangle]::new(0,0,372,372), [Drawing.Rectangle]::new(232,278,372,372), [Drawing.GraphicsUnit]::Pixel)
    $cg.Dispose()
    $mark = New-Canvas 1024 1024
    $mg = Get-Graphics $mark
    $path = [Drawing.Drawing2D.GraphicsPath]::new()
    $d = 560
    $path.AddArc(0,0,$d,$d,180,90)
    $path.AddArc(1023-$d,0,$d,$d,270,90)
    $path.AddArc(1023-$d,1023-$d,$d,$d,0,90)
    $path.AddArc(0,1023-$d,$d,$d,90,90)
    $path.CloseFigure()
    $brush = [Drawing.TextureBrush]::new($crop)
    $brush.ScaleTransform(1024.0/372,1024.0/372)
    $mg.FillPath($brush,$path)
    $brush.Dispose(); $path.Dispose(); $mg.Dispose(); $crop.Dispose()
    Save-Png $mark (Join-Path $PSScriptRoot 'app-icon-1024.png')
    $internal = New-Canvas 256 256
    $ig = Get-Graphics $internal
    $ig.DrawImage($mark,0,0,256,256)
    $ig.Dispose()
    Save-Png $internal (Join-Path $res 'drawable-nodpi/liquidplay_mark.png')
    $internal.Dispose()
    foreach ($density in @(@('mdpi',48),@('hdpi',72),@('xhdpi',96),@('xxhdpi',144),@('xxxhdpi',192))) {
        $icon = New-Canvas $density[1] $density[1]
        $g = Get-Graphics $icon
        $g.DrawImage($mark,0,0,$density[1],$density[1])
        $g.Dispose()
        # Replace the existing launcher PNG at each Android density.
        $target = Join-Path $res ("mipmap-" + $density[0] + '/ic_launcher.png')
        $icon.Save($target + '.tmp',[Drawing.Imaging.ImageFormat]::Png)
        $icon.Dispose()
        [IO.File]::Copy($target + '.tmp',$target,$true)
        [IO.File]::Delete($target + '.tmp')
    }
    $fg = New-Canvas 432 432
    $g = Get-Graphics $fg
    $g.DrawImage($mark,82,82,268,268)
    $g.Dispose()
    Save-Png $fg (Join-Path $res 'drawable-nodpi/liquidplay_foreground.png')
    $fg.Dispose(); $mark.Dispose()
    foreach ($size in @(@(320,180),@(1280,720))) {
        $banner = New-Canvas $size[0] $size[1]
        $g = Get-Graphics $banner
        $g.DrawImage($source,[Drawing.Rectangle]::new(0,0,$size[0],$size[1]),[Drawing.Rectangle]::new(0,0,1672,940),[Drawing.GraphicsUnit]::Pixel)
        $g.Dispose()
        $target = if ($size[0] -eq 320) { Join-Path $res 'drawable-mdpi/liquidplay_banner.png' } else { Join-Path $res 'drawable-nodpi/liquidplay_banner.png' }
        Save-Png $banner $target
        $banner.Dispose()
    }
} finally { $source.Dispose() }
