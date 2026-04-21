$ErrorActionPreference = "Stop"

$MavenUrl = "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip"
$MavenZip = "apache-maven.zip"
$MavenDir = "apache-maven-3.9.6"

If (-Not (Test-Path $MavenDir)) {
    Write-Host "Downloading local Maven environment..."
    Invoke-WebRequest -Uri $MavenUrl -OutFile $MavenZip
    Expand-Archive -Path $MavenZip -DestinationPath . -Force
    Remove-Item $MavenZip
}

$Mvn = ".\$MavenDir\bin\mvn.cmd"

Write-Host "Installing DB JAR to local Maven repository..."
cmd.exe /c ".\$MavenDir\bin\mvn.cmd install:install-file -Dfile=lib/hrms-database-1.0-SNAPSHOT.jar -DgroupId=com.hrms.db -DartifactId=hrms-database -Dversion=1.0-SNAPSHOT -Dpackaging=jar"

Write-Host "Compiling..."
& $Mvn clean compile

Write-Host "`n=== RUNNING FULL TEST AUTOMATION ==="
cmd.exe /c ".\$MavenDir\bin\mvn.cmd exec:java -Dexec.mainClass=com.pesu.expensesubsystem.FullTest"

Write-Host "`n=== RUNNING SUBSYSTEM GUI ==="
cmd.exe /c ".\$MavenDir\bin\mvn.cmd exec:java -Dexec.mainClass=com.pesu.expensesubsystem.ui.ExpenseManagementApp"

Write-Host "`nPress any key to exit..."
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")
