# Configuration
$SourceFile = "shared_resources/maps.yaml"
$TargetDirs = @("dashboard/shared_resources", "data_controller/shared_resources", "discord_bot/shared_resources", "google_api_handler/shared_resources", "tracker/shared_resources")

cd $PWD || exit
cd ../
# Check if source file exists
if (-not (Test-Path $SourceFile)) {
    Write-Error "Error: Source file '$SourceFile' not found!"
    exit 1
}

Write-Host "Copying $SourceFile to directories..." -ForegroundColor Cyan

foreach ($dir in $TargetDirs) {
    # Create directory if it doesn't exist
    New-Item -ItemType Directory -Path $dir -Force | Out-Null

    # Copy with overwrite (force)
    Copy-Item -Path $SourceFile -Destination "$dir\" -Force

    Write-Host "✓ Copied to $dir/" -ForegroundColor Green
}

Write-Host "Done!" -ForegroundColor Cyan
