$ErrorActionPreference = "Stop"

Set-Location "$PSScriptRoot/.."

$dist = "dist/sports-academy"

# ==========================================
# 1. Clean previous distribution
# ==========================================

Write-Host "Cleaning previous distribution..."

if (Test-Path "dist") {
    Remove-Item "dist" -Recurse -Force
}

New-Item -ItemType Directory -Force "$dist/lib"
New-Item -ItemType Directory -Force "$dist/data"

# ==========================================
# 2. Build and test the application
# ==========================================

Write-Host "Building and testing application..."

mvn -B clean verify

if ($LASTEXITCODE -ne 0) {
    throw "Maven build failed"
}

# ==========================================
# 3. Copy application JAR
# ==========================================

Write-Host "Copying application JAR..."

Copy-Item `
    "target/SprotsAcademy-0.0.1-SNAPSHOT.jar" `
    "$dist/app.jar"

# ==========================================
# 4. Copy runtime dependencies
# ==========================================

Write-Host "Collecting runtime dependencies..."

$dependencyPath = (Resolve-Path "$dist/lib").Path

mvn -B dependency:copy-dependencies `
    "-DincludeScope=runtime" `
    "-DoutputDirectory=$dependencyPath"

if ($LASTEXITCODE -ne 0) {
    throw "Dependency extraction failed"
}

# Remove generic JavaFX JARs when Windows
# platform-specific versions are available

Get-ChildItem "$dist/lib/javafx-*.jar" |
    Where-Object {
        $_.Name -notmatch '-win\.jar$'
    } |
    ForEach-Object {
        $platformJar = $_.FullName -replace '\.jar$', '-win.jar'

        if (Test-Path $platformJar) {
            Remove-Item $_.FullName
        }
    }

# ==========================================
# 5. Generate custom Java runtime
# ==========================================

Write-Host "Generating Java runtime using jlink..."

if (-not (Test-Path "$env:JAVA_HOME/bin/jlink.exe")) {
    throw "jlink was not found. Check JAVA_HOME."
}

& "$env:JAVA_HOME/bin/jlink.exe" `
    --module-path "$env:JAVA_HOME/jmods" `
    --add-modules java.se,jdk.unsupported,jdk.crypto.ec,jdk.xml.dom,jdk.charsets,jdk.localedata `
    --strip-debug `
    --no-header-files `
    --no-man-pages `
    --output "$dist/runtime"

if ($LASTEXITCODE -ne 0) {
    throw "Runtime generation failed"
}

# ==========================================
# 6. Copy launcher
# ==========================================

Write-Host "Copying application launcher..."

Copy-Item "scripts/run.bat" "$dist/run.bat"

# ==========================================
# 7. Create distributable ZIP
# ==========================================

Write-Host "Creating distributable ZIP..."

Compress-Archive `
    -Path $dist `
    -DestinationPath "dist/sports-academy-windows.zip"

Write-Host ""
Write-Host "Packaging completed successfully!"
Write-Host "Output: dist/sports-academy-windows.zip"