param(
    [Parameter(Mandatory)][string] $OutputDirectory,
    [Parameter(Mandatory)][string] $NodeHome,
    [Parameter(Mandatory)][string] $Python,
    [Parameter(Mandatory)][string] $ReferenceDirectory,
    [Parameter(Mandatory)][string] $Maven,
    [Parameter(Mandatory)][string] $JavaHome
)

$ErrorActionPreference = 'Stop'
$repository = Split-Path -Parent $PSScriptRoot
$node = Join-Path $NodeHome 'node.exe'
$npm = Join-Path $NodeHome 'node_modules/npm/bin/npm-cli.js'
$nodeModule = Join-Path $ReferenceDirectory 'package/lib/canonicalize.js'
$pythonRepository = Join-Path $ReferenceDirectory 'python-reference'
$pythonSource = Join-Path $pythonRepository 'python3/src'
$java = Join-Path $JavaHome 'bin/java.exe'
$output = [IO.Path]::GetFullPath($OutputDirectory)
New-Item -ItemType Directory -Path $output | Out-Null

$pins = [ordered]@{
    'node' = @($node, '48d1892809ac34d21aed7b21b3fbf6d6a4273b34a6637215e02f2d8fcefcb38e')
    'npm-cli' = @($npm, '3ce7cba6f5128dd5f54c98b6a5036b0f850496878cc2e21044b675fe3c594e3e')
    'python' = @($Python, 'cce21c0e8710e304273e98ac4b2b0f5aceb639acbcd2343cbaa5c4e81619c45b')
    'canonicalize-tarball' = @((Join-Path $ReferenceDirectory 'canonicalize-5.1.0.tgz'), 'c6fad63ee98f4c497875a1d3ca66052d276477893e0f32deba1b512088bbc1e2')
    'canonicalize-package' = @((Join-Path $ReferenceDirectory 'package/package.json'), 'ca7454aac0f76429b5d56bbc3bd61fa706fb1088a19f45d64cf38e055fbf4670')
    'canonicalize-node-entry' = @($nodeModule, 'c1d0195af2a0748454b06af8f218e5c90415c19d39154d0058fee8229c12d859')
    'canonicalize-python-entry' = @((Join-Path $pythonSource 'org/webpki/json/Canonicalize.py'), '644508c81fa4afa50e8f6c7626a8cb6ddbd9515b39128c55484222ad336fad35')
    'python-numeric-entry' = @((Join-Path $pythonSource 'org/webpki/json/NumberToJson.py'), 'b8f78dab5bd7cf32cc620df39db18c8a55c777fa8acb69294d1a4d6702ee7e2a')
}
foreach ($name in $pins.Keys) {
    $file, $expected = $pins[$name]
    $actual = (Get-FileHash -Algorithm SHA256 -LiteralPath $file).Hash.ToLowerInvariant()
    if ($actual -cne $expected) { throw "Reference artifact mismatch: $name" }
    "$name $actual" | Add-Content -Encoding utf8 (Join-Path $output 'reference-identity.txt')
}
$commit = & git -C $pythonRepository rev-parse HEAD
if ($LASTEXITCODE -or $commit -cne '32a48195b9b20fe67b1795e39e4509f14d860b45') { throw 'Python reference commit mismatch' }
$modified = & git -C $pythonRepository status --porcelain --untracked-files=all
if ($LASTEXITCODE -or $modified) { throw 'Python reference checkout changed' }
$versions = @{
    node = (& $node --version)
    npm = (& $node $npm --version)
    python = (& $Python --version)
    canonicalize = (Get-Content -Raw (Join-Path $ReferenceDirectory 'package/package.json') | ConvertFrom-Json).version
}
if ($versions.node -ne 'v24.24.0' -or $versions.npm -ne '11.21.3' -or
        $versions.python -ne 'Python 3.14.3' -or $versions.canonicalize -ne '5.1.0') {
    throw 'Reference version mismatch'
}
foreach ($name in ($versions.Keys | Sort-Object)) {
    "$name $($versions[$name])" | Add-Content -Encoding utf8 (Join-Path $output 'reference-identity.txt')
}
"python-commit $commit" | Add-Content -Encoding utf8 (Join-Path $output 'reference-identity.txt')

$oldJava = $env:JAVA_HOME
Push-Location $repository
try {
    $env:JAVA_HOME = $JavaHome
    & $java -version *> (Join-Path $output 'java-version.log')
    if ($LASTEXITCODE) { throw 'Cannot identify Java' }
    & $Maven -v *> (Join-Path $output 'maven-version.log')
    if ($LASTEXITCODE) { throw 'Cannot identify Maven' }
    $numeric = Join-Path $output 'numeric.tsv'
    $cases = Join-Path $output 'formal-cases.json'
    $results = Join-Path $output 'java-results.json'
    & $node scripts/l033-compare-jcs-numbers.mjs $nodeModule $Python $pythonSource $numeric *> (Join-Path $output 'numeric-run.log')
    if ($LASTEXITCODE) { throw 'Pinned independent numeric comparison failed' }
    $reference = Join-Path $output 'node-python-results.jsonl'
    & $node scripts/l033-jcs-verify.mjs $nodeModule $Python $pythonSource $reference $cases *> (Join-Path $output 'reference-run.log')
    if ($LASTEXITCODE) { throw 'Independent reference fixture comparison failed' }
    $verify = @('-o', '-B', '-f', 'backend/pom.xml', '-DargLine=-Xms128m -Xmx512m', '-Dl033.acceptance=true',
        "-Dl033.numericVectors=$numeric", "-Dl033.formalCases=$cases", "-Dl033.javaCases=$results", 'clean', 'verify')
    & $Maven @verify *> (Join-Path $output 'maven-clean-verify.log')
    if ($LASTEXITCODE) { throw 'Maven acceptance failed' }
    & $node scripts/l033-compare-profile-results.mjs $reference $results (Join-Path $output 'three-language-results.jsonl')
    if ($LASTEXITCODE) { throw 'Java/Node/Python comparison failed' }
} finally {
    $env:JAVA_HOME = $oldJava
    Pop-Location
}
