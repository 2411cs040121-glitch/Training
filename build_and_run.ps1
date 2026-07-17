# Automated Build & Run script for Blood Bank Management System

$ErrorActionPreference = "Stop"
$workspaceDir = "c:\Users\Sanjay Pabbu\OneDrive\Desktop\Training Project"

function Get-JavaHome {
    if ($env:JAVA_HOME -and (Test-Path "$env:JAVA_HOME\bin\java.exe")) {
        return $env:JAVA_HOME
    }

    $candidatePaths = @(
        "C:\Program Files\sts-5.2.0.RELEASE\plugins\org.eclipse.justj.openjdk.hotspot.jre.full.win32.x86_64_25.0.3.v20260502-0818\jre",
        "C:\Program Files\Eclipse Adoptium\jdk-*",
        "C:\Program Files\Java\jdk-*"
    )

    foreach ($candidate in $candidatePaths) {
        if (-not $candidate) { continue }
        if (Test-Path "$candidate\bin\java.exe") {
            return $candidate
        }

        if ($candidate.Contains("*")) {
            foreach ($match in Get-ChildItem $candidate -ErrorAction SilentlyContinue | Sort-Object Name -Descending) {
                if (Test-Path "$($match.FullName)\bin\java.exe") {
                    return $match.FullName
                }
            }
        }
    }

    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if ($javaCmd) {
        return (Split-Path -Parent (Split-Path -Parent $javaCmd.Source))
    }

    throw "Java runtime was not found. Please install JDK 17+ or set JAVA_HOME."
}

function Get-MavenHome {
    $mavenBinDir = "$workspaceDir\maven\apache-maven-3.9.6"
    if (Test-Path "$mavenBinDir\bin\mvn.cmd") {
        return $mavenBinDir
    }

    $mavenCmd = Get-Command mvn -ErrorAction SilentlyContinue
    if ($mavenCmd) {
        return (Split-Path -Parent $mavenCmd.Source)
    }

    $mavenZip = "$workspaceDir\maven.zip"
    $mavenDest = "$workspaceDir\maven"
    Write-Host "Maven not found. Downloading Apache Maven..."
    Invoke-WebRequest -Uri "https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip" -OutFile $mavenZip
    Expand-Archive -Path $mavenZip -DestinationPath $mavenDest
    Remove-Item $mavenZip -Force
    return "$mavenDest\apache-maven-3.9.6"
}

# 1. Setup Java Environment
$javaDir = Get-JavaHome
$env:JAVA_HOME = $javaDir
$env:Path = "$javaDir\bin;" + $env:Path

Write-Host "Using Java from: $javaDir"
java -version

# 2. Setup Maven
$mavenBinDir = Get-MavenHome
$env:M2_HOME = $mavenBinDir
$env:Path = "$mavenBinDir\bin;" + $env:Path

Write-Host "Using Maven from: $mavenBinDir"
mvn -version

# 3. Stop any stale Java processes that may lock build artifacts
Get-Process java -ErrorAction SilentlyContinue | Stop-Process -Force -ErrorAction SilentlyContinue
Start-Sleep -Seconds 2

# 4. Compile and Package project
if (Test-Path "$workspaceDir\target") {
    Remove-Item "$workspaceDir\target" -Recurse -Force -ErrorAction SilentlyContinue
}

Write-Host "Building project using Maven..."
mvn -DskipTests package
if ($LASTEXITCODE -ne 0) {
    throw "Maven build failed."
}

# 5. Run the Application
$appPort = 8081
$appUrl = "http://127.0.0.1:$appPort"
$jarPath = "$workspaceDir\target\blood-bank-system-0.0.1-SNAPSHOT.jar"
if (Test-Path $jarPath) {
    Write-Host "Build Successful!"
    Write-Host "Application URL: $appUrl"
    Write-Host "Starting Spring Boot application..."
    Start-Job -ScriptBlock {
        param($url, $port)
        for ($i = 0; $i -lt 30; $i++) {
            try {
                if (Test-NetConnection -ComputerName '127.0.0.1' -Port $port -InformationLevel Quiet) {
                    Start-Process $url
                    break
                }
            } catch {
            }
            Start-Sleep -Seconds 1
        }
    } -ArgumentList $appUrl, $appPort | Out-Null
    java -jar $jarPath --server.port=$appPort
} else {
    Write-Error "Build Failed: Jar file not found at $jarPath"
}
