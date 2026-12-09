# ENV-05 工具链

只读 Get-Command、Java/Maven/Node/npm/Python/Git 版本、现有解释器模块、IDE 注册安装项和 Git 跟踪文件。JAVA_HOME 无效，通过实际 JDK 17 路径运行 Maven 子进程；未改系统环境。构建缓存存在。Git 2.51.0.windows.1，仓库没有可核验的 Wrapper、前端或 lockfile。IDE 项目级配置未实测。

```text
### POWERSHELL
7.6.9
### JAVA_HOME
set/existing=False validJavac=False
### Java PATH
java version "17.0.12" 2024-07-16 LTS
Java(TM) SE Runtime Environment (build 17.0.12+8-LTS-286)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.12+8-LTS-286, mixed mode, sharing)
java version "17.0.12" 2024-07-16 LTS
Java(TM) SE Runtime Environment (build 17.0.12+8-LTS-286)
Java HotSpot(TM) 64-Bit Server VM (build 17.0.12+8-LTS-286, mixed mode, sharing)
javac 17.0.12
local Maven exists=True
Apache Maven 3.9.9 (8e8579a9e76f7d015ee5ec7bfcdc97d260186937)
Maven home: <USER_PROFILE>\AppData\Local\oa-knowledge-lab-tools\apache-maven-3.9.9
Java version: 17.0.12, vendor: Oracle Corporation, runtime: C:\Program Files\Java\jdk-17
Default locale: zh_CN, platform encoding: GBK
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
m2 cache exists=True
### Node
v24.15.0
11.12.1
npm cache exists=True
### Python
 -V:3.14 *        <USER_PROFILE>\AppData\Local\Programs\Python\Python314\python.exe
 -V:3.10          <USER_PROFILE>\AppData\Local\Programs\Python\Python310\python.exe
 -V:3.9           <USER_PROFILE>\AppData\Local\Programs\Python\Python39\python.exe
 -V:Astral/CPython3.13.9 <USER_PROFILE>\AppData\Roaming\uv\python\cpython-3.13.9-windows-x86_64-none\python.exe
3.14.3
venv=available pip=True
torch=False
```

```text
IDE IntelliJ IDEA 2025.2.2 exeExists=True
IDE IntelliJ IDEA Community Edition 2022.1.4 exeExists=True
pip 25.3 from <USER_PROFILE>\AppData\Local\Programs\Python\Python314\Lib\site-packages\pip (python 3.14)
```
