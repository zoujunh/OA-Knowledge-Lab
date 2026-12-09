[CmdletBinding()]
param(
    [Parameter(Mandatory)]
    [string]$JdkHome,

    [Parameter(Mandatory)]
    [string]$MavenHome,

    [switch]$CheckOnly
)

$ErrorActionPreference = 'Stop'
$jdk = (Resolve-Path -LiteralPath $JdkHome).ProviderPath
$maven = (Resolve-Path -LiteralPath $MavenHome).ProviderPath
$java = Join-Path $jdk 'bin\java.exe'
$javac = Join-Path $jdk 'bin\javac.exe'
$launcher = Join-Path $maven 'bin\mvn.cmd'
foreach ($executable in $java, $javac, $launcher) {
    if (-not (Test-Path -LiteralPath $executable -PathType Leaf)) {
        throw "Required executable missing: $executable"
    }
}

$previousJavaHome = $env:JAVA_HOME
try {
    $env:JAVA_HOME = $jdk
    $javaVersion = (& $java --version | Out-String).Trim()
    if ($LASTEXITCODE -ne 0 -or $javaVersion -notmatch '(?m)^(java|openjdk) 17(?:\.|\s)') {
        throw 'The backend requires JDK 17.'
    }
    $javacVersion = (& $javac -version | Out-String).Trim()
    if ($LASTEXITCODE -ne 0 -or $javacVersion -notmatch '^javac 17(?:\.|\s|$)') {
        throw 'javac must come from the selected JDK 17.'
    }
    $mavenVersion = (& $launcher --version | Out-String).Trim()
    if ($LASTEXITCODE -ne 0 -or $mavenVersion -notmatch '(?m)^Apache Maven 3\.9\.9(?:\s|$)') {
        throw 'The backend requires Apache Maven 3.9.9.'
    }
    if ($mavenVersion -notmatch '(?m)^Java version: 17(?:\.|,)' -or
        $mavenVersion -notmatch ('(?im)runtime:\s*' + [regex]::Escape($jdk) + '\s*$')) {
        throw 'Maven did not select the requested JDK 17.'
    }

    Write-Output $javaVersion, $javacVersion, $mavenVersion
    if (-not $CheckOnly) {
        & $launcher -o -B -ntp '-Dstyle.color=never' -f (Join-Path $PSScriptRoot 'pom.xml') clean verify
        if ($LASTEXITCODE -ne 0) {
            exit $LASTEXITCODE
        }
    }
} finally {
    $env:JAVA_HOME = $previousJavaHome
}
