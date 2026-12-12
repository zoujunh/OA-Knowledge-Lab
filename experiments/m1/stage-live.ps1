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
    'com/fasterxml/jackson/core/jackson-core/2.15.4/jackson-core-2.15.4.jar'
    'com/fasterxml/jackson/core/jackson-annotations/2.15.4/jackson-annotations-2.15.4.jar'
    'com/fasterxml/jackson/core/jackson-databind/2.15.4/jackson-databind-2.15.4.jar'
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
$targetFull = [IO.Path]::GetFullPath($build).TrimEnd('\','/')
if ($stage.Equals($targetFull, [StringComparison]::OrdinalIgnoreCase) -or
    $stage.StartsWith($targetFull + [IO.Path]::DirectorySeparatorChar, [StringComparison]::OrdinalIgnoreCase)) {
    throw 'Stage must be outside backend/target'
}
New-Item -Path (Join-Path $stage 'classes'), (Join-Path $stage 'lib') -ItemType Directory -Force | Out-Null
$classes = (Resolve-Path -LiteralPath (Join-Path $stage 'classes')).Path
$lib = Join-Path $stage 'lib'
Copy-Item -LiteralPath $main -Destination $classes -Recurse
Copy-Item -LiteralPath $test -Destination $classes -Recurse -Force
Copy-Item -LiteralPath $dependencies -Destination $lib
$stagedJars = @(Get-ChildItem -LiteralPath $lib -File | Sort-Object Name | ForEach-Object FullName)
$classPath = (@($classes) + $stagedJars) -join [IO.Path]::PathSeparator
& $javac -encoding UTF-8 -cp $classPath -d $classes (Join-Path $PSScriptRoot 'M1Window.java') (Join-Path $PSScriptRoot 'M1StagedPreflight.java')
if ($LASTEXITCODE) { throw 'M1 window compilation failed' }
$manifest = @(Get-ChildItem -LiteralPath $classes,$lib -Recurse -File | Sort-Object FullName | ForEach-Object {
    $relative = [IO.Path]::GetRelativePath($stage,$_.FullName).Replace('\','/')
    "$((Get-FileHash -Algorithm SHA256 -LiteralPath $_.FullName).Hash.ToLowerInvariant())  $relative"
})
[IO.File]::WriteAllLines((Join-Path $stage 'classpath.sha256'), $manifest)
[IO.File]::WriteAllText((Join-Path $stage 'classpath.txt'), $classPath)
$java = Join-Path $JavaHome 'bin/java.exe'
& $java -cp $classPath com.oaknowledgelab.backend.readiness.M1Window $stage --preflight
if ($LASTEXITCODE) { throw 'M1 staged process failed offline preflight' }
git -C $checkout rev-parse HEAD
