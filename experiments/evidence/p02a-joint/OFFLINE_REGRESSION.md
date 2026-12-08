# P02a 联合整改｜离线回归原始执行记录

[Codex Plus/本地离线取证] [P02a Joint / PR #9] [083a64543b16fdabc6b6fbe1243a82b0561e75a3]

环境为 Windows PowerShell、JDK 17.0.12、Node v24.15.0、CPython 3.14.3。Java 由 `javac --release 17` 直接写入隔离临时目录，使用既有缓存的 Jackson 2.15.4、JUnit 5.10.2、Mockito 5.7.0 及运行依赖。未运行 Maven、Wrapper 或 Spring Boot。没有连库、迁移、真实并发、模型、Gold、网络副作用或正式环境操作。各组输出按实际运行复制。

| Test ID | 输入和目标 | 结果 |
| --- | --- | --- |
| JR-JAVA-01 | 命令行编译 content、readiness 与 persistence；JUnit 使用合成向量、Authority/Store 替身、JDBC/Receiver mocks。向量逐例比对字节/HEX/摘要、拒绝类别与链路。 | Exit 0，101 pass / 0 fail / 0 skipped |
| JR-NODE-01 | 同一输入 HEX、独立严格结构解析及 ECMAScript 编码。逐例比较字节/HEX/摘要或唯一拒绝类别，并检查拒绝未产出输出。 | Exit 0，41 pass / 0 fail / 0 skipped；另核 8 链路 |
| JR-PY-01 | 同一输入 HEX，独立 JSON pair hooks 与 Python 序列化。逐例对照字节/HEX/摘要或唯一拒绝类别，并检查拒绝未产出输出。 | Exit 0，41 pass / 0 fail / 0 skipped；另核 8 链路 |
| JR-DDL-STATIC-01 | 九份既有 SQL、WP-02 表定义、WP-07 附录 A；不解释或执行 SQL。 | Exit 0，2 组静态断言通过 / 0 fail / 0 skipped |
| JR-RUNTIME-01 | Lab 真实连接身份、63 表迁移/字典/半途失败。 | Not Run，未获 G0-06 |
| JR-RUNTIME-02 | 独立 Lab 非空共享来源、权威读取/撤销、CAS/死锁与 RACE、P1-02 接收端持久化及回滚。 | Not Run，依赖、权限及 G0-06 未满足 |
| JR-BUILD-01 | 完整 Maven/Spring Boot 构建、安装/启动。 | Not Run，未获适用专项授权 |
| JR-GOLD-01 | Gold/Vault 真实访问或越权实验。 | Not Run，保持隔离和原授权边界 |

[输入、预期与单用例 ID](../../../backend/src/test/resources/a04/jcs-golden-vectors.json) · [JUnit 合同测试源码](../../../backend/src/test/java/com/oaknowledgelab/backend/content/JcsContentIdentityTest.java) · [权限、Raw、闭包替身测试源码](../../../backend/src/test/java/com/oaknowledgelab/backend/readiness/ReadinessTest.java)

## JR-JAVA-01

命令 `& 'backend/src/test/a04/run-java-offline.ps1' -IncludePersistence`，退出码 0。

```text
javac 17.0.12
SUCCESSFUL rejectsMissingValidationTokenAndDriftingProfileIdentity()
SUCCESSFUL JCS-OBJ
SUCCESSFUL JCS-UTF16
SUCCESSFUL JCS-ESC
SUCCESSFUL JCS-BINARY64
SUCCESSFUL JCS-INT
SUCCESSFUL JCS-INT-ZERO
SUCCESSFUL JSON-DUP
SUCCESSFUL JSON-NESTED-DUP
SUCCESSFUL JSON-TRAIL
SUCCESSFUL JSON-COMMENT
SUCCESSFUL JSON-ZERO
SUCCESSFUL JSON-TRAILING-COMMA
SUCCESSFUL JSON-NAN
SUCCESSFUL JSON-SURROGATE
SUCCESSFUL JSON-NONCHAR
SUCCESSFUL JSON-DOUBLOVER
SUCCESSFUL JSON-INTEGER-ROUND
SUCCESSFUL JSON-INTEGER-HUGE
SUCCESSFUL JSON-INTEGER-TINY
SUCCESSFUL JSON-PROFILE
SUCCESSFUL JSON-UTF8
SUCCESSFUL JSON-BOM
SUCCESSFUL RFC8785-B-FINITE
SUCCESSFUL RFC8785-B-NAN
SUCCESSFUL RFC8785-B-INFINITY
SUCCESSFUL RFC8785-B-TIE
SUCCESSFUL MAN-INV-A
SUCCESSFUL MAN-INV-B
SUCCESSFUL MAN-SCOPE
SUCCESSFUL MAN-SOURCE
SUCCESSFUL MAN-TOPIC
SUCCESSFUL MAN-ENTRY-0
SUCCESSFUL MAN-ENTRY-1
SUCCESSFUL MAN-BUILD
SUCCESSFUL MAN-BAD-HASH
SUCCESSFUL MAN-MISSING-ARRAY
SUCCESSFUL MAN-EXTRA-ROOT-HASH
SUCCESSFUL MAN-WRONG-TYPE
SUCCESSFUL MAN-UNSORTED
SUCCESSFUL MAN-DUPLICATE
SUCCESSFUL MAN-EXPLICIT-NULL-REQUIRED
SUCCESSFUL boundsBytesDepthNumberAndDecodedScalarsIndependently()
SUCCESSFUL bindsCanonicalizationToTheOwnedBytesAndProfile()
SUCCESSFUL verifiesTheTwoByteStreamsSeparatelyAndKeepsOwnedCopies()
SUCCESSFUL rejectsCorruptCanonicalUtf8EvenWithAMatchingDigest()
SUCCESSFUL rejectsWrongVersionNamespaceAndByteSide()
SUCCESSFUL disabledUnknownAndWrongDomainOrSubjectFailClosed()
SUCCESSFUL rawReaderRechecksAndRejectsRevokedOrReboundAuthorities()
SUCCESSFUL rawReaderDoesNotTouchByteStoreWithoutBodyAuthorization()
SUCCESSFUL sharedSourceIncludesTwoTopicsAndLeavesUnrelatedTopicOut()
SUCCESSFUL staleGenerationPartialCasAndSameTopicNewMembershipAllFail()
SUCCESSFUL rawReaderBindsBothAuthoritiesAndCopiesReusedObjectBuffer()
SUCCESSFUL derivedReadRequiresVisibilityOperationAndSeparateBodyRule()
Java HotSpot(TM) 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
SUCCESSFUL retainedBusinessHandlesCannotExecuteAfterTransactionCallback()
SUCCESSFUL finishBindsPersistedIdentityAndUsesNoMatchAsAStaleOrMismatchedReceipt()
SUCCESSFUL commitsOnceAndClosesTheVerifiedConnection()
SUCCESSFUL recoveryEvidenceUsesAuthoritativeRecordAndAttemptCurrentReads()
SUCCESSFUL jdbcOutboxRejectsInvalidClaimAndFinishArgumentsBeforeOpeningConnections()
SUCCESSFUL recoveryEvidenceDoesNotClassifyCommittedOrSupersededRecordAsUncommitted()
SUCCESSFUL businessJdbcCannotSendTransactionControlThroughStatementMethods()
SUCCESSFUL corruptHashIsDeadLetteredByTheClaimWithoutLeasing()
SUCCESSFUL enqueueAndExpiredClaimUseTheSamePersistedIdentityProjection()
SUCCESSFUL deadlockAndTimeoutRollBackRatherThanBeingClassifiedAsDomainFailure()
SUCCESSFUL failedCommitAndUnconfirmedRollbackRequireReadback()
SUCCESSFUL closeFailureAfterCommitIsClassifiedAndRollbackCloseFailureIsSuppressed()
SUCCESSFUL statementAndResultSetCannotLeakThePhysicalConnection()
SUCCESSFUL unknownOriginClosesTheSessionAndIncompleteApprovalFailsBeforeOpen()
SUCCESSFUL eachOpenedSessionMustMatchExpectedFingerprintAndIndependentOrigin()
SUCCESSFUL sortsByFrozenLayerRankAndUnsignedIdentity()
SUCCESSFUL closureRejectsRecordScopeBeforeTakingAnyLocks()
SUCCESSFUL compositeKeysUseUnambiguousUtf8LengthPrefixesAndAreDeterministic()
SUCCESSFUL enforcesSingleVersusCompositeArityPerEntityToPreventCrossEncodingCollisions()
SUCCESSFUL changedClosureRollsBackRatherThanAddingAnyLock()
SUCCESSFUL keyCannotBypassFactoriesAndRejectsInvalidUtf8AndWrongArity()
SUCCESSFUL pumpDoesNotDeliverOrAcknowledgeAMismatchedClaim()
SUCCESSFUL leaseAndPolicyRejectInvalidBoundaryValues()
SUCCESSFUL persistedEnvelopeCarriesImmutableIdentityAndRejectsProjectionMismatch()
SUCCESSFUL outboxEnvelopeRejectsPhysicalColumnOverflowMalformedUtf8AndNonCanonicalBase64()
SUCCESSFUL alteredPersistedPayloadBytesAreRejectedBeforeReceiverInvocation()
SUCCESSFUL retryKeepsThePersistedProjectionAndUsesTheNewFence()
SUCCESSFUL identityAccessorRejectsPayloadWithAnOtherwiseWellFormedWrongDigest()
SUCCESSFUL expiredLeaseRecoveryRedeliversTheSameProjectionAndKeepsOtherEventsSeparate()
SUCCESSFUL envelopeMustUseUtf8EvenWhenJacksonCouldDetectAnotherEncoding()
SUCCESSFUL uncertainReceiverFailureKeepsTheLeaseForRecovery()
SUCCESSFUL confirmedDuplicateInsertReadsAuthoritativeScopeInAFreshTransaction()
SUCCESSFUL recoverUsesNotReplaySafeEvenWhenRetryAllowedFalse()
SUCCESSFUL recoverTerminatesWithBudgetExhaustedWhenRetryAllowedFalseAndBudgetExhausted()
SUCCESSFUL retryableOutcomeDoesNotGetRewrittenWhenRetryIsDisabled()
SUCCESSFUL expiryIsInsufficientUntilTheOldTransactionEnds()
SUCCESSFUL recoverSucceedsWhenRetryAllowedTrueAndConditionsMet()
SUCCESSFUL overflowingLeaseIsRejectedBeforeAnyRecordOrAttemptIsPersisted()
SUCCESSFUL repeatRequestsDoNotClaimAnotherProcessingAttempt()
SUCCESSFUL recoveryEvidenceRunsOutsideTheRecordLockTransactionAndOwnershipIsRevalidated()
SUCCESSFUL evidenceCannotTransferOwnershipToAnotherRecordIdentity()
SUCCESSFUL outboxJoinsSameCommitAndIsNotWrittenOnFailure()
SUCCESSFUL replaySafePolicyCannotDisableRetryWhileLeavingUnusedAttempts()
SUCCESSFUL replayOrBudgetDenialKeepsOldPointerInTerminalState()
SUCCESSFUL businessRollbackPrecedesSeparateFailureOutcome()
SUCCESSFUL failureEvidenceRunsBeforeOpeningTheFailureControlTransaction()
SUCCESSFUL successReplayIncludesCurrentVisibilityAndNoDuplicateEffects()

Test run finished after 1569 ms
[        10 containers found      ]
[         0 containers skipped    ]
[        10 containers started    ]
[         0 containers aborted    ]
[        10 containers successful ]
[         0 containers failed     ]
[       101 tests found           ]
[         0 tests skipped         ]
[       101 tests started         ]
[         0 tests aborted         ]
[       101 tests successful      ]
[         0 tests failed          ]

Started 2026-12-08T20:52:40.7407255+08:00
Finished 2026-12-08T20:52:45.6221874+08:00
```

## JR-NODE-01

命令 `node backend/src/test/a04/verify-golden-vectors.mjs`，退出码 0。

```text
PASS JCS-OBJ ACCEPT
PASS JCS-UTF16 ACCEPT
PASS JCS-ESC ACCEPT
PASS JCS-BINARY64 ACCEPT
PASS JCS-INT ACCEPT
PASS JCS-INT-ZERO ACCEPT
PASS JSON-DUP REJECT DUPLICATE_KEY
PASS JSON-NESTED-DUP REJECT DUPLICATE_KEY
PASS JSON-TRAIL REJECT JSON_GRAMMAR
PASS JSON-COMMENT REJECT JSON_GRAMMAR
PASS JSON-ZERO REJECT JSON_GRAMMAR
PASS JSON-TRAILING-COMMA REJECT JSON_GRAMMAR
PASS JSON-NAN REJECT JSON_GRAMMAR
PASS JSON-SURROGATE REJECT UNPAIRED_SURROGATE
PASS JSON-NONCHAR REJECT NONCHARACTER
PASS JSON-DOUBLOVER REJECT BINARY64_OVERFLOW
PASS JSON-INTEGER-ROUND REJECT INTEGER_NOT_EXACT
PASS JSON-INTEGER-HUGE REJECT INTEGER_RANGE
PASS JSON-INTEGER-TINY REJECT INTEGER_NOT_EXACT
PASS JSON-PROFILE REJECT SCHEMA_INVALID
PASS JSON-UTF8 REJECT UTF8_INVALID
PASS JSON-BOM REJECT BOM
PASS RFC8785-B-FINITE ACCEPT
PASS RFC8785-B-NAN REJECT JSON_GRAMMAR
PASS RFC8785-B-INFINITY REJECT JSON_GRAMMAR
PASS RFC8785-B-TIE ACCEPT
PASS MAN-INV-A ACCEPT
PASS MAN-INV-B ACCEPT
PASS MAN-SCOPE ACCEPT
PASS MAN-SOURCE ACCEPT
PASS MAN-TOPIC ACCEPT
PASS MAN-ENTRY-0 ACCEPT
PASS MAN-ENTRY-1 ACCEPT
PASS MAN-BUILD ACCEPT
PASS MAN-BAD-HASH REJECT SCHEMA_INVALID
PASS MAN-MISSING-ARRAY REJECT SCHEMA_INVALID
PASS MAN-EXTRA-ROOT-HASH REJECT SCHEMA_INVALID
PASS MAN-WRONG-TYPE REJECT SCHEMA_INVALID
PASS MAN-UNSORTED REJECT SCHEMA_INVALID
PASS MAN-DUPLICATE REJECT SCHEMA_INVALID
PASS MAN-EXPLICIT-NULL-REQUIRED REJECT SCHEMA_INVALID
Node v24.15.0: 16 accept, 25 reject with no output, 8 dependency links, 0 failed, 0 skipped.
Started 2026-12-08T20:52:40.7300057+08:00
Finished 2026-12-08T20:52:40.8298790+08:00
```

## JR-PY-01

命令 `py -3.14 -I -B backend/src/test/a04/verify-golden-vectors.py`，退出码 0。

```text
PASS JCS-OBJ ACCEPT
PASS JCS-UTF16 ACCEPT
PASS JCS-ESC ACCEPT
PASS JCS-BINARY64 ACCEPT
PASS JCS-INT ACCEPT
PASS JCS-INT-ZERO ACCEPT
PASS JSON-DUP REJECT DUPLICATE_KEY
PASS JSON-NESTED-DUP REJECT DUPLICATE_KEY
PASS JSON-TRAIL REJECT JSON_GRAMMAR
PASS JSON-COMMENT REJECT JSON_GRAMMAR
PASS JSON-ZERO REJECT JSON_GRAMMAR
PASS JSON-TRAILING-COMMA REJECT JSON_GRAMMAR
PASS JSON-NAN REJECT JSON_GRAMMAR
PASS JSON-SURROGATE REJECT UNPAIRED_SURROGATE
PASS JSON-NONCHAR REJECT NONCHARACTER
PASS JSON-DOUBLOVER REJECT BINARY64_OVERFLOW
PASS JSON-INTEGER-ROUND REJECT INTEGER_NOT_EXACT
PASS JSON-INTEGER-HUGE REJECT INTEGER_RANGE
PASS JSON-INTEGER-TINY REJECT INTEGER_NOT_EXACT
PASS JSON-PROFILE REJECT SCHEMA_INVALID
PASS JSON-UTF8 REJECT UTF8_INVALID
PASS JSON-BOM REJECT BOM
PASS RFC8785-B-FINITE ACCEPT
PASS RFC8785-B-NAN REJECT JSON_GRAMMAR
PASS RFC8785-B-INFINITY REJECT JSON_GRAMMAR
PASS RFC8785-B-TIE ACCEPT
PASS MAN-INV-A ACCEPT
PASS MAN-INV-B ACCEPT
PASS MAN-SCOPE ACCEPT
PASS MAN-SOURCE ACCEPT
PASS MAN-TOPIC ACCEPT
PASS MAN-ENTRY-0 ACCEPT
PASS MAN-ENTRY-1 ACCEPT
PASS MAN-BUILD ACCEPT
PASS MAN-BAD-HASH REJECT SCHEMA_INVALID
PASS MAN-MISSING-ARRAY REJECT SCHEMA_INVALID
PASS MAN-EXTRA-ROOT-HASH REJECT SCHEMA_INVALID
PASS MAN-WRONG-TYPE REJECT SCHEMA_INVALID
PASS MAN-UNSORTED REJECT SCHEMA_INVALID
PASS MAN-DUPLICATE REJECT SCHEMA_INVALID
PASS MAN-EXPLICIT-NULL-REQUIRED REJECT SCHEMA_INVALID
Python 3.14.3: 16 accept, 25 reject with no output, 8 dependency links, 0 failed, 0 skipped.
Started 2026-12-08T20:52:40.7027675+08:00
Finished 2026-12-08T20:52:40.8763604+08:00
```

## JR-DDL-STATIC-01

命令 `node backend/db/verify-migrations.mjs`，退出码 0。

```text
PASS: DB-00..05 = 16/8/12/13/11/3; 63 tables, 7 auxiliary; all columns, CHECK, PK/UK/indexes and 4 generated columns match.
PASS: FK-01..03 = 102/15/12; 129 RESTRICT FK, 59 composite; WP-07 Appendix A, parent key, type and column order match.
Started 2026-12-08T20:52:40.6950739+08:00
Finished 2026-12-08T20:52:40.8048050+08:00
```
