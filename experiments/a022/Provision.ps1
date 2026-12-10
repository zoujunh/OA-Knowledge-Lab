$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.Windows.Forms,System.Drawing
function Read-LabCredential {
    $dialog = [Windows.Forms.Form]::new()
    $dialog.Text = 'OA Knowledge Lab A-02.2'
    $dialog.Width = 550
    $dialog.Height = 215
    $dialog.StartPosition = 'CenterScreen'
    $dialog.TopMost = $true
    $label = [Windows.Forms.Label]::new()
    $label.SetBounds(14,12,505,40)
    $label.Text = 'One-time Lab installation delegation. Target: 127.0.0.1:3307 / oa_knowledge_lab_a022.'
    $account = [Windows.Forms.TextBox]::new()
    $account.SetBounds(14,55,505,26)
    $account.PlaceholderText = 'Lab installation account'
    $password = [Windows.Forms.TextBox]::new()
    $password.SetBounds(14,90,505,26)
    $password.PlaceholderText = 'Lab installation password'
    $password.UseSystemPasswordChar = $true
    $submit = [Windows.Forms.Button]::new()
    $submit.SetBounds(334,125,90,27)
    $submit.Text = 'Continue'
    $submit.DialogResult = 'OK'
    $cancel = [Windows.Forms.Button]::new()
    $cancel.SetBounds(429,125,90,27)
    $cancel.Text = 'Cancel'
    $cancel.DialogResult = 'Cancel'
    $dialog.Controls.AddRange(@($label,$account,$password,$submit,$cancel))
    $dialog.AcceptButton = $submit
    $dialog.CancelButton = $cancel
    try {
        if ($dialog.ShowDialog() -eq 'OK' -and $account.Text -and $password.Text) {
            @($account.Text,$password.Text)
        }
    } finally {
        $password.Clear()
        $dialog.Dispose()
    }
}
$vault = Join-Path $env:LOCALAPPDATA 'OA-A022-Local-Authorization'
$evidence = Join-Path $PSScriptRoot '../../experiments/evidence/p02a-a022-execution'
New-Item -ItemType Directory -Force -Path $evidence | Out-Null
$log = Join-Path $evidence 'PROVISION_AND_MIGRATE.log'
$phase = 'host-and-toolchain'
try {
    if (Test-Path -LiteralPath $vault) { throw 'Existing A-02.2 authorization folder must be reconciled' }
    $service = Get-CimInstance Win32_Service -Filter "Name='MySQL84Lab'"
    if ($service.State -ne 'Running' -or $service.StartName -ine 'NT SERVICE\MySQL84Lab' -or
        $service.PathName -notmatch '--defaults-file="([^"]+)"') { throw 'Lab service changed' }
    $ca = Join-Path (Split-Path $Matches[1]) 'lab-tls/ca-cert.pem'
    $jar = Join-Path $env:USERPROFILE '.m2/repository/com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar'
    if ((Get-FileHash -LiteralPath $jar).Hash -ine 'cef70caf532833c9ab8f41f74773ce22c08bf503fad215c9c2ee1e9db87e759e') {
        throw 'Connector pin failed'
    }
    if ((Get-FileHash -LiteralPath $ca).Hash -ine 'b519b8d48f291ef335e7ef770a6b0d80c73a91bb26d46c81f037de72c2552e31') {
        throw 'CA pin failed'
    }
    $phase = 'local-prompt'
    $credential = Read-LabCredential
    if (!$credential) { 'STOP local prompt cancelled' | Set-Content -LiteralPath $log; exit 2 }
    $phase = 'local-secrets'
    New-Item -ItemType Directory -Path $vault | Out-Null
    $secrets = foreach ($role in @('migrator','runtime','observer','trust')) {
        $secret = [Convert]::ToHexString([Security.Cryptography.RandomNumberGenerator]::GetBytes(36)) + 'a7_'
        ConvertTo-SecureString $secret -AsPlainText -Force | ConvertFrom-SecureString |
            Set-Content -LiteralPath (Join-Path $vault "$role.dpapi") -Encoding utf8
        $secret
    }
    $phase = 'isolated-provisioner'
    $start = [Diagnostics.ProcessStartInfo]::new()
    $start.FileName = 'C:\Program Files\Java\jdk-17\bin\java.exe'
    foreach ($item in @('-cp',$jar,(Join-Path $PSScriptRoot 'A022Provision.java'))) {
        $start.ArgumentList.Add($item)
    }
    $start.UseShellExecute = $false
    $start.RedirectStandardInput = $true
    $start.RedirectStandardOutput = $true
    $start.RedirectStandardError = $true
    $start.CreateNoWindow = $true
    $proc = [Diagnostics.Process]::Start($start)
    $stdout = $proc.StandardOutput.ReadToEndAsync()
    $stderr = $proc.StandardError.ReadToEndAsync()
    $inputs = @($credential) + @($secrets) + @(
        $ca,(Join-Path $vault 'ca-only.p12'),
        (Join-Path $PSScriptRoot '../../backend/db/migrations'),(Join-Path $PSScriptRoot 'migrations.sha256')
    )
    foreach ($item in $inputs) {
        $proc.StandardInput.WriteLine([Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($item)))
    }
    $proc.StandardInput.Close()
    $inputs = $credential = $secrets = $null
    $proc.WaitForExit()
    @("executed_utc=$([DateTimeOffset]::UtcNow.ToString('o'))",$stdout.Result,"exit=$($proc.ExitCode)",
        "stderr_present=$([bool]$stderr.Result)") | Set-Content -LiteralPath $log -Encoding utf8
    exit $proc.ExitCode
} catch {
    "STOP wrapper phase=$phase exception=$($_.Exception.GetType().Name)" | Set-Content -LiteralPath $log -Encoding utf8
    exit 5
}
