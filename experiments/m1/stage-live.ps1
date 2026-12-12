param(
    [Parameter(Mandatory)][string] $OutputDirectory,
    [Parameter(Mandatory)][string] $JavaHome
)

$ErrorActionPreference = 'Stop'
$checkout = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
$stage = [IO.Path]::GetFullPath($OutputDirectory)
if (Test-Path -LiteralPath $stage) { throw 'Use a new staging directory' }
$javac = Join-Path $JavaHome 'bin/javac.exe'
$cache = Join-Path $env:USERPROFILE '.m2/repository'
$coordinates = @(
    'com/mysql/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar'
    'com/zaxxer/HikariCP/5.0.1/HikariCP-5.0.1.jar'
    'org/slf4j/slf4j-api/2.0.13/slf4j-api-2.0.13.jar'
    'org/junit/jupiter/junit-jupiter-api/5.10.2/junit-jupiter-api-5.10.2.jar'
    'org/junit/platform/junit-platform-commons/1.10.2/junit-platform-commons-1.10.2.jar'
    'org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.jar'
    'org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar'
)
$dependencies = foreach ($coordinate in $coordinates) {
    (Resolve-Path -LiteralPath (Join-Path $cache $coordinate)).Path
}
$build = Join-Path $checkout 'backend/target'
$main = Join-Path $build 'classes/com'
$test = Join-Path $build 'test-classes/com'
if (!(Test-Path -LiteralPath $main) -or !(Test-Path -LiteralPath $test)) {
    throw 'Run Maven clean verify before staging classes'
}
New-Item -Path $stage -ItemType Directory | Out-Null
Copy-Item -LiteralPath $main -Destination $stage -Recurse
Copy-Item -LiteralPath $test -Destination $stage -Recurse -Force
$classPath = (@($stage) + $dependencies) -join [IO.Path]::PathSeparator
& $javac -encoding UTF-8 -cp $classPath -d $stage (Join-Path $PSScriptRoot 'M1Window.java')
if ($LASTEXITCODE) { throw 'M1 window compilation failed' }
foreach ($name in 'persistence/JdbcTransactionalInbox$Domain', 'readiness/M1JointMysqlRuntimeTest') {
    $path = Join-Path $stage "com/oaknowledgelab/backend/$name.class"
    if (!(Test-Path -LiteralPath $path)) { throw "Staged class missing: $name" }
}
[IO.File]::WriteAllText((Join-Path $stage 'classpath.txt'), $classPath)
git -C $checkout rev-parse HEAD
Write-Output 'M1 live classes staged outside Maven target. No database connection was opened.'
