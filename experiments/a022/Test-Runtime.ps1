param(
    [Parameter(Mandatory)][string]$JdkHome,
    [Parameter(Mandatory)][string]$MavenHome
)
$ErrorActionPreference = 'Stop'
$vault = Join-Path $env:LOCALAPPDATA 'OA-A022-Local-Authorization'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$evidence = Join-Path $root 'experiments/evidence/p02a-a022-execution'
New-Item -ItemType Directory -Path $evidence -Force | Out-Null
function Read-Secret([string]$Name) {
    $secure = Get-Content -LiteralPath (Join-Path $vault "$Name.dpapi") | ConvertTo-SecureString
    ([Net.NetworkCredential]::new('',$secure)).Password
}
function Protect-Log([string]$Line) {
    foreach ($sensitive in @($root,$root.Replace('\','/'),$env:USERPROFILE,$env:USERPROFILE.Replace('\','/'),
            $env:COMPUTERNAME,[Environment]::UserName,
            $settings.OA_A022_TRUST_SECRET,$settings.OA_A022_RUNTIME_SECRET,$settings.OA_A022_OBSERVER_SECRET)) {
        $Line = [regex]::Replace($Line,[regex]::Escape($sensitive),'<redacted>', 'IgnoreCase')
    }
    $Line
}
function Test-PackagedWeb {
    $port = 18028
    if (Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue) {
        throw 'The isolated application test port is in use'
    }
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = Join-Path $settings.JAVA_HOME 'bin/java.exe'
    foreach ($argument in @('-jar',(Join-Path $root 'backend/target/lab-backend-0.1.0.jar'),
            '--spring.profiles.active=lab','--lab.runtime.identity=isolated-lab',
            "--server.port=$port",'--lab.a022.jdbc.enabled=true','--spring.main.banner-mode=off')) {
        $start.ArgumentList.Add($argument)
    }
    $start.UseShellExecute = $false
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    $start.CreateNoWindow = $true
    $child = [Diagnostics.Process]::Start($start)
    $stdout = $child.StandardOutput.ReadToEndAsync()
    $stderr = $child.StandardError.ReadToEndAsync()
    $log = Join-Path $evidence 'PACKAGED_APPLICATION_SMOKE.log'
    try {
        $uri = "http://127.0.0.1:$port"
        $until = [DateTimeOffset]::UtcNow.AddSeconds(25)
        do {
            if ($child.HasExited) { throw 'Packaged Lab application failed to start' }
            try {
                $health = Invoke-WebRequest "$uri/api/lab/v1/health" -TimeoutSec 2
                break
            } catch {
                Start-Sleep -Milliseconds 150
            }
        } until ([DateTimeOffset]::UtcNow -ge $until)
        if ($health.StatusCode -ne 200 -or $health.Content -notmatch '"status":"UP"') {
            throw 'Health response failed'
        }
        $listeners = @(Get-NetTCPConnection -OwningProcess $child.Id -LocalPort $port -State Listen)
        if ($listeners.Count -ne 1 -or $listeners[0].LocalAddress -ne '127.0.0.1') {
            throw 'Unexpected HTTP listener'
        }
        $disabled = Invoke-WebRequest "$uri/api/lab/v1/documents" -Method Post -SkipHttpErrorCheck -Body '{}'
        if ($disabled.StatusCode -ne 404) { throw 'Unexpected write route response' }
        @("health=$($health.StatusCode)","write_route=$($disabled.StatusCode)","loopback_only=true",
            "process_id=$($child.Id)") | Set-Content -LiteralPath $log -Encoding utf8
    } finally {
        if (!$child.HasExited) { $child.Kill() }
        [void]$child.WaitForExit(10000)
        Protect-Log $stdout.Result | Add-Content -LiteralPath $log -Encoding utf8
        Protect-Log $stderr.Result | Add-Content -LiteralPath $log -Encoding utf8
    }
}
$settings = @{
    JAVA_HOME=(Resolve-Path -LiteralPath $JdkHome).Path
    OA_A022_RUN_MYSQL='true'
    OA_A022_EVIDENCE_DIR=$evidence
    OA_A022_TRUSTSTORE=(Join-Path $vault 'ca-only.p12')
    OA_A022_TRUST_SECRET=(Read-Secret 'trust')
    OA_A022_RUNTIME_SECRET=(Read-Secret 'runtime')
    OA_A022_OBSERVER_SECRET=(Read-Secret 'observer')
}
$previous = @{}
try {
    foreach ($key in $settings.Keys) {
        $previous[$key] = [Environment]::GetEnvironmentVariable($key,'Process')
        [Environment]::SetEnvironmentVariable($key,$settings[$key],'Process')
    }
    $mvn = Join-Path $MavenHome 'bin/mvn.cmd'
    & $mvn -o -B -ntp '-Dstyle.color=never' -f (Join-Path $root 'backend/pom.xml') clean verify 2>&1 |
        ForEach-Object { Protect-Log ([string]$_) } |
        Set-Content -LiteralPath (Join-Path $evidence 'REAL_RUNTIME_BUILD.log') -Encoding utf8
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    Test-PackagedWeb
    exit 0
} finally {
    foreach ($key in $previous.Keys) { [Environment]::SetEnvironmentVariable($key,$previous[$key],'Process') }
}
