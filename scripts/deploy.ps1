Set-StrictMode -Version Latest
$ErrorActionPreference = "Stop"

# --- Your Exact Configuration ---
$LocalProjectDir = "C:\Users\apark\UntitledFactory"
$LocalJarPath    = "$LocalProjectDir\dist\server.jar"

$SshKeyPath      = "C:\Users\apark\.ssh\ssh-key-2026-12-10.key"
$VmUser          = "opc"
$VmHost          = "143.47.96.91"
$RemoteDir       = "/home/opc/untitled-factory"
$RemoteJarName   = "server.jar"
$TmuxSession     = "hacktory"
$StartCommand    = "cd '$RemoteDir' && java -Xmx320m -jar $RemoteJarName"

$RemoteTarget    = "$VmUser@$VmHost"
$RemoteJarPath   = "$RemoteDir/$RemoteJarName"

# 1. Compile classes and package runnable JAR locally
Write-Host "Compiling and packaging local server..." -ForegroundColor Cyan
Push-Location $LocalProjectDir
try {
    New-Item -ItemType Directory -Force -Path "out", "dist" | Out-Null

    javac -d out\server -sourcepath src src\com\untitledFactory\server\*.java
    if ($LASTEXITCODE -ne 0) {
        throw "javac failed with exit code $LASTEXITCODE."
    }

    jar cfe dist/server.jar com.untitledFactory.server.Server -C out .
    if ($LASTEXITCODE -ne 0) {
        throw "jar packaging failed with exit code $LASTEXITCODE."
    }
} finally {
    Pop-Location
}

if (-not (Test-Path $LocalJarPath)) {
    throw "Built JAR not found at: $LocalJarPath"
}

# 2. Send "close" + Enter to the target tmux session so Closer triggers SERVER_CLOSING
Write-Host "Sending 'close' to tmux session '$TmuxSession'..." -ForegroundColor Cyan
ssh -i $SshKeyPath $RemoteTarget "tmux send-keys -t '$TmuxSession' 'close' Enter"

# Wait for the running server process to exit before overwriting the JAR
Write-Host "Waiting for server process to exit..." -ForegroundColor Cyan
$MaxWaitSeconds = 20
$Elapsed = 0
while ($Elapsed -lt $MaxWaitSeconds) {
    Start-Sleep -Seconds 1
    $Elapsed++
    $RunningPids = ssh -i $SshKeyPath $RemoteTarget "pgrep -f '[j]ava.*$RemoteJarName' || true"
    if ([string]::IsNullOrWhiteSpace($RunningPids)) {
        break
    }
}

# 3. Ensure remote directory exists and upload the new JAR
Write-Host "Uploading new JAR to $RemoteTarget`:$RemoteJarPath..." -ForegroundColor Cyan
ssh -i $SshKeyPath $RemoteTarget "mkdir -p '$RemoteDir'"
scp -i $SshKeyPath $LocalJarPath "${RemoteTarget}:${RemoteJarPath}"

# 4. Start the new server inside the tmux session (creates session if it doesn't exist)
Write-Host "Starting server in tmux session '$TmuxSession'..." -ForegroundColor Cyan
$RemoteStartScript = "if tmux has-session -t '$TmuxSession' 2>/dev/null; then tmux send-keys -t '$TmuxSession' '$StartCommand' Enter; else tmux new-session -d -s '$TmuxSession' '$StartCommand'; fi"
ssh -i $SshKeyPath $RemoteTarget $RemoteStartScript

Write-Host "Deploy complete." -ForegroundColor Green