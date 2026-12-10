param([switch]$LocalStandardInput, [switch]$Restore, [switch]$FullBuild)
$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$previous = Join-Path $env:LOCALAPPDATA 'OA-A022-Local-Authorization'
$trust = Join-Path $previous 'ca-only.p12'
$log = Join-Path $env:TEMP 'oa-l028-fixture-permissions.log'
$jar = Join-Path $env:USERPROFILE '.m2/repository/com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar'
$javaBin = 'C:/Program Files/Java/jdk-17/bin'
if ((Get-FileHash -LiteralPath $jar).Hash -ine 'cef70caf532833c9ab8f41f74773ce22c08bf503fad215c9c2ee1e9db87e759e') {
    throw 'Connector/J pin failed'
}
$build = Join-Path $env:TEMP ('oa-l028-grants-' + [Guid]::NewGuid().ToString('n'))
New-Item -ItemType Directory -Path $build | Out-Null
$sources = @((Join-Path $repo 'experiments/a022/A022Provision.java'),
    (Join-Path $PSScriptRoot 'L028Provision.java'), (Join-Path $PSScriptRoot 'L028FixturePermissions.java'), (Join-Path $PSScriptRoot 'L028Restore.java'))
& "$javaBin/javac.exe" -cp $jar -d $build @sources
if ($LASTEXITCODE -ne 0) { throw 'Permission tool failed to compile' }
$credential = if ($LocalStandardInput) {
    $user = Read-Host 'Lab installation account'
    $password = Read-Host 'Lab installation password' -AsSecureString
    [pscredential]::new($user, $password)
} else {
    Get-Credential -Message 'MySQL84Lab temporary fixture permissions, 127.0.0.1:3307 / oa_knowledge_lab_a022_l028'
}
if (-not $credential) { 'STOP local credential prompt cancelled' | Set-Content -LiteralPath $log; exit 2 }
$fixtureSecret = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(36)) + 'a7_'
$diagnosticSecret = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(36)) + 'a7_'
$trustSecret = Get-Content -LiteralPath (Join-Path $previous 'trust.dpapi') | ConvertTo-SecureString
$inputs = @($credential.UserName, $credential.GetNetworkCredential().Password,
    [Net.NetworkCredential]::new('', $trustSecret).Password, $fixtureSecret)
function Invoke-PermissionChange([string]$operation, [string[]]$javaArgs = @(), [string]$outputLog = $log) {
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = "$javaBin/java.exe"
    $start.UseShellExecute = $false
    $start.CreateNoWindow = $true
    $start.RedirectStandardInput = $true
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    if ($javaArgs.Count -eq 0) { $javaArgs = @('L028FixturePermissions', $trust, $operation) }
    foreach ($arg in (@('-cp', "$build;$jar") + $javaArgs)) {
        $start.ArgumentList.Add($arg)
    }
    $child = [Diagnostics.Process]::Start($start)
    $stdout = $child.StandardOutput.ReadToEndAsync()
    $stderr = $child.StandardError.ReadToEndAsync()
    foreach ($value in $inputs) {
        $child.StandardInput.WriteLine([Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($value)))
    }
    $child.StandardInput.Close()
    $child.WaitForExit()
    @($stdout.Result, $stderr.Result, "$operation exit=$($child.ExitCode)") |
        Add-Content -LiteralPath $outputLog -Encoding utf8NoBOM
    $child.ExitCode
}
if ($Restore) {
    $archiveDir = Join-Path $env:LOCALAPPDATA ('OA-L028-Restore-' + [Guid]::NewGuid().ToString('n'))
    New-Item -ItemType Directory -Path $archiveDir | Out-Null
    $vault = Join-Path $env:LOCALAPPDATA 'OA-L028-Local-Authorization'
    $localObserver = Get-Content -LiteralPath (Join-Path $vault 'observer.dpapi') | ConvertTo-SecureString
    $readerSecret = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(36)) + 'a7_'
    $inputs += @([Net.NetworkCredential]::new('', $localObserver).Password, $readerSecret)
    $javaArgs = @('L028Restore',$trust,(Join-Path $repo 'backend/db/migrations'),
        (Join-Path $PSScriptRoot 'migrations.sha256'),(Join-Path $archiveDir 'fixture-backup.bin'),
        (Join-Path $archiveDir 'restore-readback.bin'))
    $restoreLog = Join-Path $env:TEMP 'oa-l028-restore.log'
    $exitCode = Invoke-PermissionChange 'restore' $javaArgs $restoreLog
    if ($exitCode -eq 0) {
        ConvertTo-SecureString $readerSecret -AsPlainText -Force | ConvertFrom-SecureString |
            Set-Content -LiteralPath (Join-Path $vault 'restore-reader.dpapi') -Encoding utf8NoBOM
    }
    $inputs = $credential = $fixtureSecret = $readerSecret = $trustSecret = $localObserver = $null
    exit $exitCode
}
$testExit = 1
try {
    $inputs += $diagnosticSecret
    if ((Invoke-PermissionChange 'grant') -ne 0) { throw 'Fixture permissions failed' }
    $env:OA_L028_FIXTURE_SECRET = $fixtureSecret
    $env:OA_L028_DIAGNOSTIC_SECRET = $diagnosticSecret
    $env:OA_L028_RUN_FIXTURE = 'true'
    if ($FullBuild) {
        & (Join-Path $PSScriptRoot 'Test-MySql.ps1') -Verify -Output (Join-Path $env:TEMP 'oa-l028-verify')
    } else {
        & (Join-Path $PSScriptRoot 'Test-MySql.ps1') -Tests 'L028ReceiverMysqlTest' -Output (Join-Path $env:TEMP 'oa-l028-fixture')
    }
    $testExit = $LASTEXITCODE
} finally {
    Remove-Item Env:OA_L028_FIXTURE_SECRET,Env:OA_L028_DIAGNOSTIC_SECRET,Env:OA_L028_RUN_FIXTURE -ErrorAction SilentlyContinue
    $closeExit = Invoke-PermissionChange 'revoke'
    $inputs = $credential = $fixtureSecret = $diagnosticSecret = $trustSecret = $password = $null
    if ($closeExit -ne 0) { throw 'Fixture grant revocation failed; inspect the local log' }
}
exit $testExit
