param(
    [string]$Version = "0.1.0",
    [switch]$SkipBuild
)

$ErrorActionPreference = "Stop"

$AppName = "Task Manager"
$Vendor = "Farrel AD"
$Module = "com.farrelad.taskmanager/com.farrelad.taskmanager.Main"
$Icon = "packaging/icons/task-icon.ico"
$RuntimeImage = "target/app"
$DistDir = "target/dist"

if (-not $SkipBuild) {
    Write-Host "Building jlink runtime image..." -ForegroundColor Cyan
    .\mvnw.cmd -B clean javafx:jlink
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
}

if (Test-Path $DistDir) {
    Remove-Item -Recurse -Force $DistDir
}
New-Item -ItemType Directory -Path $DistDir | Out-Null

Write-Host "Packaging portable app-image..." -ForegroundColor Cyan
jpackage `
    --type app-image `
    --name $AppName `
    --app-version $Version `
    --vendor $Vendor `
    --icon $Icon `
    --runtime-image $RuntimeImage `
    --module $Module `
    --dest $DistDir

if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

$ZipPath = Join-Path $DistDir "TaskManager-$Version-windows-x64.zip"
Compress-Archive -Path (Join-Path $DistDir $AppName) -DestinationPath $ZipPath -Force
Write-Host "Created portable archive: $ZipPath" -ForegroundColor Green

$HasWix = (Get-Command "candle.exe" -ErrorAction SilentlyContinue) -or (Get-Command "wix.exe" -ErrorAction SilentlyContinue)
if ($HasWix) {
    Write-Host "WiX Toolset detected. Packaging .msi installer..." -ForegroundColor Cyan
    jpackage `
        --type msi `
        --name $AppName `
        --app-version $Version `
        --vendor $Vendor `
        --icon $Icon `
        --win-dir-chooser `
        --win-menu `
        --win-shortcut `
        --win-menu-group $AppName `
        --runtime-image $RuntimeImage `
        --module $Module `
        --dest $DistDir

    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    Write-Host "Created MSI installer in $DistDir" -ForegroundColor Green
} else {
    Write-Host "Note: WiX Toolset not found on PATH; skipping local .msi creation (GitHub Actions builds .msi automatically)." -ForegroundColor Yellow
}
