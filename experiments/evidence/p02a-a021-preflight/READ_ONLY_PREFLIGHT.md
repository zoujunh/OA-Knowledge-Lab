# A-02.1 只读预检输出（节选与脱敏）

固定源码基线 `fbbe2cd5219152fcdcc9b1eab618ce14899845bf`。2026-12-08（UTC+08:00）。下列为 PowerShell 原始输出中与任务相关的字段，字段次序保留，目录以标签代替。没有调用 MySQL 客户端。

## Windows、旧实例、端口
```text
OS=Microsoft Windows 11 企业版; build=22000; architecture=64 位
Edition=Enterprise; DisplayVersion=21H2; revision=2176
CPU=AMD Ryzen 7 6800H with Radeon Graphics         ; cores=8; logical=16
Visible RAM GiB=15.25
Volume=C; fs=NTFS; freeGiB=152.34
Volume=D; fs=NTFS; freeGiB=296.37
Service=MySQL81; state=Running; identity=NT AUTHORITY\NetworkService; start=Auto; PID=6184; command="<MYSQL81_PROGRAM>/bin/mysqld.exe" --defaults-file="<MYSQL81_CONFIG>/my.ini" MySQL81
PID=6184; exe=; command=
PID=7336; exe=; command=
Port 3306: observed-listeners=1
address=::; port=3306; PID=7336
Port 33060: observed-listeners=1
address=::; port=33060; PID=7336
Port 13306: observed-listeners=0
Port 13360: observed-listeners=0
Name MySQL84Lab exists=False
Name MySQL81 exists=True
java version "17.0.12" 2024-07-16 LTS
Java(TM) SE Runtime Environment (build 17.0.12+8-LTS-286)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.12+8-LTS-286, mixed mode, sharing)
javac 17.0.12
JAVA_HOME defined=True; bin exists=False
```

## 服务控制权限、旧进程父子关系与根 ACL
通过 `OpenSCManagerW(NULL, NULL, access)` 请求能力句柄后立即关闭。第一次 PowerShell 参数封送返回 123，改由原生包装传入 NULL 后得到以下可解释结果。
```text
SC_MANAGER_CONNECT Win32=0
SC_MANAGER_CONNECT plus CREATE_SERVICE Win32=5
MySQL PID=6184; parentPID=1324; imageReadable=False; commandLineReadable=False
MySQL PID=7336; parentPID=6184; imageReadable=False; commandLineReadable=False
Old service configuration readable=True
port=3306
port=3306
datadir=<MYSQL81_DATA>
Root=C:/; ACL readable=True; protected=False; ruleCount=6
Root=D:/; ACL readable=True; protected=False; ruleCount=4
IDEA config roots present=True
```

## 既有工具链、包内依赖和静态 DDL
```text
Maven recorded entry exists=True
JDK java/javac both present=True
IDEA registered SDK metadata present
SDK version=Oracle OpenJDK 17.0.12; matches checked JDK=True
Runtime MySQL driver=0
Runtime pool=0
Runtime migration library=0
Visual C++ x64 runtime: Installed=1; Version=v14.50.35719.00
PASS: DB-00..05 = 16/8/12/13/11/3; 63 tables, 7 auxiliary; all columns, CHECK, PK/UK/indexes and 4 generated columns match.
PASS: FK-01..03 = 102/15/12; 129 RESTRICT FK, 59 composite; WP-07 Appendix A, parent key, type and column order match.
DB-00__stable_roots.sql explicit=35
DB-01__raw_document.sql explicit=26
DB-02__mapping_and_scope.sql explicit=35
DB-03__wiki.sql explicit=41
DB-04__retrieval_and_run.sql explicit=25
DB-05__outcome_and_outbox.sql explicit=11
```
