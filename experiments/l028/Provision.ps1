$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$vault = Join-Path $env:LOCALAPPDATA 'OA-L028-Local-Authorization'
$oldVault = Join-Path $env:LOCALAPPDATA 'OA-A022-Local-Authorization'
$trust = Join-Path $oldVault 'ca-only.p12'
$previousTrustSecret = Join-Path $oldVault 'trust.dpapi'
$jar = Join-Path $env:USERPROFILE '.m2/repository/com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar'
$javaBin = 'C:/Program Files/Java/jdk-17/bin'
$log = Join-Path $env:TEMP 'oa-l028-provision.log'
if (Test-Path -LiteralPath $vault) { throw 'Existing L-028 authorization directory requires reconciliation' }
if ((Get-FileHash -LiteralPath $jar).Hash -ine 'cef70caf532833c9ab8f41f74773ce22c08bf503fad215c9c2ee1e9db87e759e') {
    throw 'Connector/J pin failed'
}
$service = Get-CimInstance Win32_Service -Filter "Name='MySQL84Lab'"
if ($service.State -ne 'Running' -or $service.StartName -ine 'NT SERVICE\MySQL84Lab') { throw 'Lab service identity changed' }
$labListeners = @(Get-NetTCPConnection -State Listen -LocalPort 3307 -ErrorAction Stop)
if ($labListeners.Count -ne 1 -or $labListeners[0].LocalAddress -ne '127.0.0.1') {
    throw 'Unexpected Lab listener'
}
$listenerPid = $labListeners[0].OwningProcess
$listener = Get-CimInstance Win32_Process -Filter "ProcessId=$listenerPid"
if ($listener.Name -ine 'mysqld.exe' -or
    ($listener.ProcessId -ne $service.ProcessId -and $listener.ParentProcessId -ne $service.ProcessId)) {
    throw 'Lab listener does not belong to the service'
}
if (-not (Get-NetFirewallProfile -Name Public).Enabled) { throw 'Public firewall profile is disabled' }
if (-not (Test-Path -LiteralPath $trust) -or -not (Test-Path -LiteralPath $previousTrustSecret)) {
    throw 'Missing prior Lab TLS material'
}
& node (Join-Path $repo 'backend/db/verify-migrations.mjs') inbox64
if ($LASTEXITCODE -ne 0) { throw 'Static migration gate failed' }

$build = Join-Path $env:TEMP ('oa-l028-provision-' + [Guid]::NewGuid().ToString('N'))
New-Item -ItemType Directory -Path $build | Out-Null
& "$javaBin/javac.exe" -cp $jar -d $build (Join-Path $repo 'experiments/a022/A022Provision.java') (Join-Path $PSScriptRoot 'L028Provision.java')
if ($LASTEXITCODE -ne 0) { throw 'Provisioner compilation failed' }

$credential = Get-Credential -Message 'MySQL84Lab installation delegate for isolated oa_knowledge_lab_a022_l028 at 127.0.0.1:3307'
if (-not $credential) { 'STOP local credential prompt cancelled' | Set-Content -LiteralPath $log; exit 2 }
New-Item -ItemType Directory -Path $vault | Out-Null
$secrets = foreach ($role in @('migrator','receiver','observer')) {
    $secret = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(36)) + 'a7_'
    ConvertTo-SecureString $secret -AsPlainText -Force | ConvertFrom-SecureString |
        Set-Content -LiteralPath (Join-Path $vault "$role.dpapi") -Encoding utf8NoBOM
    $secret
}

$secureTrust = Get-Content -LiteralPath $previousTrustSecret | ConvertTo-SecureString
$inputs = @($credential.UserName, $credential.GetNetworkCredential().Password) + @($secrets) +
    @([Net.NetworkCredential]::new('', $secureTrust).Password)
$start = [Diagnostics.ProcessStartInfo]::new()
$start.FileName = "$javaBin/java.exe"
$start.UseShellExecute = $false
$start.CreateNoWindow = $true
$start.RedirectStandardInput = $true
$start.RedirectStandardOutput = $true
$start.RedirectStandardError = $true
foreach ($arg in @('-cp', "$build;$jar", 'L028Provision', $trust, (Join-Path $repo 'backend/db/migrations'),
    (Join-Path $PSScriptRoot 'migrations.sha256'))) { $start.ArgumentList.Add($arg) }
$process = [Diagnostics.Process]::Start($start)
$stdout = $process.StandardOutput.ReadToEndAsync()
$stderr = $process.StandardError.ReadToEndAsync()
foreach ($value in $inputs) {
    $process.StandardInput.WriteLine([Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($value)))
}
$process.StandardInput.Close()
$inputs = $credential = $secrets = $secret = $value = $null
$process.WaitForExit()
@($stdout.Result, $stderr.Result, ('exit=' + $process.ExitCode)) | Set-Content -LiteralPath $log -Encoding utf8NoBOM
exit $process.ExitCode
