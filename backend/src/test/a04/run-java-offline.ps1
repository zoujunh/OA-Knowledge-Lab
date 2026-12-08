param(
    [string]$Cache = (Join-Path $env:USERPROFILE '.m2/repository'),
    [switch]$IncludePersistence
)
$ErrorActionPreference = 'Stop'
$repo = (Resolve-Path (Join-Path $PSScriptRoot '../../../..')).Path
$root = Join-Path ([IO.Path]::GetTempPath()) ('oa-a04-' + [guid]::NewGuid().ToString('N'))
[void][IO.Directory]::CreateDirectory($root)
$deps = @(
    'com/fasterxml/jackson/core/jackson-core/2.15.4/jackson-core-2.15.4.jar',
    'com/fasterxml/jackson/core/jackson-databind/2.15.4/jackson-databind-2.15.4.jar',
    'com/fasterxml/jackson/core/jackson-annotations/2.15.4/jackson-annotations-2.15.4.jar',
    'org/junit/jupiter/junit-jupiter-api/5.10.2/junit-jupiter-api-5.10.2.jar',
    'org/junit/jupiter/junit-jupiter-engine/5.10.2/junit-jupiter-engine-5.10.2.jar',
    'org/junit/jupiter/junit-jupiter-params/5.10.2/junit-jupiter-params-5.10.2.jar',
    'org/junit/platform/junit-platform-commons/1.10.2/junit-platform-commons-1.10.2.jar',
    'org/junit/platform/junit-platform-engine/1.10.2/junit-platform-engine-1.10.2.jar',
    'org/junit/platform/junit-platform-launcher/1.10.2/junit-platform-launcher-1.10.2.jar',
    'org/opentest4j/opentest4j/1.3.0/opentest4j-1.3.0.jar',
    'org/apiguardian/apiguardian-api/1.1.2/apiguardian-api-1.1.2.jar'
) | ForEach-Object { (Resolve-Path -LiteralPath (Join-Path $Cache $_)).Path }
$launcher = Join-Path $root 'OfflineA04Tests.java'
@'
import java.io.PrintWriter;
import org.junit.platform.engine.discovery.DiscoverySelectors;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;

public final class OfflineA04Tests {
    public static void main(String[] args) {
        var builder = LauncherDiscoveryRequestBuilder.request()
                .selectors(DiscoverySelectors.selectPackage("com.oaknowledgelab.backend.content"),
                           DiscoverySelectors.selectPackage("com.oaknowledgelab.backend.readiness"));
        if (args.length == 1) {
            builder.selectors(DiscoverySelectors.selectPackage("com.oaknowledgelab.backend.persistence"));
        }
        var request = builder.build();
        var summaryListener = new SummaryGeneratingListener();
        LauncherFactory.create().execute(request, summaryListener, new TestExecutionListener() {
            @Override public void executionFinished(TestIdentifier test, TestExecutionResult result) {
                if (test.isTest()) System.out.println(result.getStatus() + " " + test.getDisplayName());
            }
        });
        var summary = summaryListener.getSummary();
        var output = new PrintWriter(System.out, true);
        summary.printTo(output);
        summary.printFailuresTo(output);
        if (summary.getTestsFoundCount() == 0 || summary.getTotalFailureCount() != 0
                || summary.getTestsSucceededCount() != summary.getTestsFoundCount()) System.exit(1);
    }
}
'@ | Set-Content -LiteralPath $launcher -Encoding utf8NoBOM
$sourcePaths = @(
    (Join-Path $repo 'backend/src/main/java/com/oaknowledgelab/backend/content'),
    (Join-Path $repo 'backend/src/test/java/com/oaknowledgelab/backend/content'),
    (Join-Path $repo 'backend/src/main/java/com/oaknowledgelab/backend/readiness'),
    (Join-Path $repo 'backend/src/test/java/com/oaknowledgelab/backend/readiness')
)
$vmArgs = @()
$testArgs = @()
if ($IncludePersistence) {
    $sourcePaths += @(
        (Join-Path $repo 'backend/src/main/java/com/oaknowledgelab/backend/persistence'),
        (Join-Path $repo 'backend/src/test/java/com/oaknowledgelab/backend/persistence')
    )
    $mockFiles = @(
        'org/mockito/mockito-core/5.7.0/mockito-core-5.7.0.jar',
        'net/bytebuddy/byte-buddy/1.14.13/byte-buddy-1.14.13.jar',
        'net/bytebuddy/byte-buddy-agent/1.14.13/byte-buddy-agent-1.14.13.jar',
        'org/objenesis/objenesis/3.3/objenesis-3.3.jar'
    ) | ForEach-Object { (Resolve-Path -LiteralPath (Join-Path $Cache $_)).Path }
    $deps += $mockFiles
    $vmArgs = @("-javaagent:$($mockFiles[2])")
    $testArgs = @('persistence')
}
$sources = Get-ChildItem -LiteralPath $sourcePaths -File -Filter '*.java' | Select-Object -ExpandProperty FullName
$sep = [IO.Path]::PathSeparator
$cp = $deps -join $sep
& javac -version
& javac --release 17 -encoding UTF-8 -classpath $cp -d $root $launcher @sources
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
& java @vmArgs -classpath (@($root, (Join-Path $repo 'backend/src/test/resources'), $cp) -join $sep) OfflineA04Tests @testArgs
exit $LASTEXITCODE
