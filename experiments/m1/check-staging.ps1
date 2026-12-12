param(
    [Parameter(Mandatory)][string] $StageDirectory,
    [Parameter(Mandatory)][string] $JavaHome
)

$ErrorActionPreference = 'Stop'
$checkout = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$stage = (Resolve-Path -LiteralPath $StageDirectory).Path
$classpath = [IO.File]::ReadAllText((Join-Path $stage 'classpath.txt'))
$java = Join-Path $JavaHome 'bin/java.exe'
$entry = 'com.oaknowledgelab.backend.readiness.M1Window'
$start = [Diagnostics.ProcessStartInfo]::new($java)
foreach ($argument in '-cp',$classpath,$entry,$stage,'--preflight-clean-probe') {
    $start.ArgumentList.Add($argument)
}
$start.UseShellExecute = $false
$start.RedirectStandardInput = $true
$start.RedirectStandardOutput = $true
$process = [Diagnostics.Process]::Start($start)
try {
    $first = $process.StandardOutput.ReadLineAsync()
    if (!$first.Wait(10000) -or $first.Result -ne 'M1 staged JVM waiting for clean') {
        throw 'Staged JVM did not start'
    }
    & (Join-Path $checkout 'backend/mvnw.cmd') -o -B -f (Join-Path $checkout 'backend/pom.xml') clean
    if ($LASTEXITCODE -or (Test-Path (Join-Path $checkout 'backend/target'))) {
        throw 'Maven clean did not remove backend/target'
    }
    $process.StandardInput.WriteLine('target removed')
    $process.StandardInput.Close()
    if (!$process.WaitForExit(20000) -or $process.ExitCode) { throw 'Staged JVM failed after Maven clean' }
    $result = $process.StandardOutput.ReadToEnd()
    if ($result -notmatch 'M1 staged classpath and child exit assertions PASS') { throw 'Staged JVM completion record missing' }
    Write-Output $result
} finally {
    if (!$process.HasExited) { $process.Kill() }
    $process.Dispose()
}

$required = Join-Path $stage 'classes/com/oaknowledgelab/backend/persistence/JdbcTransactionalInbox$Domain.class'
$hidden = "$required.offline-test"
Move-Item -LiteralPath $required -Destination $hidden
try {
    & $java -cp $classpath $entry $stage --preflight
    if ($LASTEXITCODE -ne 1) { throw 'Preflight accepted a changed classpath' }
    Write-Output 'M1 staging rejected a missing class with exit 1 before credential handling'
} finally {
    Move-Item -LiteralPath $hidden -Destination $required
}
& $java -cp $classpath $entry $stage --preflight
if ($LASTEXITCODE) { throw 'Restored stage did not pass' }
