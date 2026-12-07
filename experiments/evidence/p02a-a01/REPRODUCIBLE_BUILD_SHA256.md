# P02a / A-01｜独立清洁目录重复构建与 JAR SHA-256 比对证据

- **源码基线 Commit**：`2f1892687c7defa011f04b03c3aff268c0ee2428`（`backend/` 零修改）
- **工具链**：Oracle JDK `17.0.12+8-LTS-286`（`C:\Program Files\Java\jdk-17`） + Apache Maven `3.9.9`（`C:\Users\sakura\AppData\Local\oa-knowledge-lab-tools\apache-maven-3.9.9\bin\mvn.cmd`）
- **执行命令**：`mvn clean verify`

## 两次构建执行记录

| 轮次 | 构建目录 | 开始时间 | 结束时间 | 退出码 | Surefire 用例数 | 原始日志 |
|---|---|---|---|---:|---|---|
| 第 1 次（主工作区） | `C:\Users\sakura\Desktop\OA Knowledge Lab\backend` | `2026-12-08T02:18:11.503+08:00` | `2026-12-08T02:18:27.679+08:00` | `0` | 20/20 PASS（0 fail / 0 err / 0 skip） | [build1_mvn_clean_verify.log](build1_mvn_clean_verify.log) |
| 第 2 次（独立清洁目录） | `%TEMP%\oa-a01-clean-rebuild\backend`（detached worktree @ `2f189268`） | `2026-12-08T02:24:31.108+08:00` | `2026-12-08T02:24:39.461+08:00` | `0` | 20/20 PASS（0 fail / 0 err / 0 skip） | [build2_clean_dir_mvn_clean_verify.log](build2_clean_dir_mvn_clean_verify.log) |

## 构建产物 SHA-256 逐字节比对

| 产物文件名 | 字节数 | 第 1 次构建 SHA-256 | 第 2 次清洁目录构建 SHA-256 | 比对结论 |
|---|---:|---|---|---|
| `lab-backend-0.1.0.jar` | 19,779,117 | `6AE2226A26D0FE77BBFCE843BBD067B0D79387749DC8A734AA07D196E5F24A63` | `6AE2226A26D0FE77BBFCE843BBD067B0D79387749DC8A734AA07D196E5F24A63` | **100% 一致（True）** |
| `lab-backend-0.1.0.jar.original` | 17,651 | `289C6D29A172036722412159F922B5D5CB2328E34851B9326AC3B595C7408D34` | `289C6D29A172036722412159F922B5D5CB2328E34851B9326AC3B595C7408D34` | **100% 一致（True）** |

## 归档 Surefire XML 报告

- [TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml](TEST-com.oaknowledgelab.backend.config.LabConfigurationGuardTest.xml)（13 tests, 0 failures, 0 errors, 0 skipped）
- [TEST-com.oaknowledgelab.backend.web.LabWebTest.xml](TEST-com.oaknowledgelab.backend.web.LabWebTest.xml)（7 tests, 0 failures, 0 errors, 0 skipped）
