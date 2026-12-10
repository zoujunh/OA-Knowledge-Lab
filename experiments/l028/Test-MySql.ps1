param(
    [string]$MavenHome = (Join-Path $env:LOCALAPPDATA 'oa-knowledge-lab-tools/apache-maven-3.9.9'),
    [string]$Output = (Join-Path $env:TEMP 'oa-l028-evidence'),
    [string]$Tests = 'L028DictionaryTest',
    [switch]$Verify
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path (Join-Path $PSScriptRoot '../..')).Path
$previous = Join-Path $env:LOCALAPPDATA 'OA-A022-Local-Authorization'
$vault = Join-Path $env:LOCALAPPDATA 'OA-L028-Local-Authorization'
New-Item -ItemType Directory -Path $Output -Force | Out-Null
function Read-Secret($path) {
    $secure = Get-Content -LiteralPath $path | ConvertTo-SecureString
    [Net.NetworkCredential]::new('', $secure).Password
}
$env:JAVA_HOME = 'C:/Program Files/Java/jdk-17'
$env:OA_A022_TRUSTSTORE = Join-Path $previous 'ca-only.p12'
$env:OA_A022_TRUST_SECRET = Read-Secret (Join-Path $previous 'trust.dpapi')
$env:OA_L028_OBSERVER_SECRET = Read-Secret (Join-Path $vault 'observer.dpapi')
$env:OA_L028_RECEIVER_SECRET = Read-Secret (Join-Path $vault 'receiver.dpapi')
if ($Tests -match 'L028RestoreTest' -or $Verify) {
    $env:OA_L028_RESTORE_SECRET = Read-Secret (Join-Path $vault 'restore-reader.dpapi')
    $env:OA_L028_RUN_RESTORE = 'true'
}
$env:OA_L028_RUN_MYSQL = 'true'
$env:OA_L028_EVIDENCE_DIR = (Resolve-Path $Output).Path
try {
    $goals = if ($Verify) { @('clean','verify') } else { @("-Dtest=$Tests", 'test') }
    & (Join-Path $MavenHome 'bin/mvn.cmd') -o -f (Join-Path $root 'backend/pom.xml') @goals |
        ForEach-Object {
            $_.Replace($root,'<repo>').Replace($env:USERPROFILE,'<profile>')
        } | Tee-Object -FilePath (Join-Path $Output 'REAL_MYSQL_TEST.log')
    $buildCode = $LASTEXITCODE
    if ($buildCode -ne 0) { exit $buildCode }
    $dictionaries = @()
    if ($Verify -or $Tests -match 'L028DictionaryTest') { $dictionaries += 'PHYSICAL_DICTIONARY' }
    if ($Verify -or $Tests -match 'L028RestoreTest') { $dictionaries += 'RESTORE_PHYSICAL_DICTIONARY' }
    foreach ($name in $dictionaries) {
        $dictionary = Join-Path $Output "$name.json"
        $reconciliation = Join-Path $Output ($name + '_RECONCILIATION.json')
        & node (Join-Path $root 'backend/db/reconcile-physical-dictionary.mjs') --inbox64 $dictionary $reconciliation
        if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    }
    exit 0
} finally {
    Remove-Item Env:OA_A022_TRUST_SECRET,Env:OA_L028_OBSERVER_SECRET,Env:OA_L028_RECEIVER_SECRET,Env:OA_L028_RESTORE_SECRET -ErrorAction SilentlyContinue
}
