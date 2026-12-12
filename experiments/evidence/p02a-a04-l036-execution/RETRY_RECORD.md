# L-036 Checkpoint A｜执行重试

[Codex Plus / 执行记录] [L-036 Stage A] [5df9cc0cf77a98327d98d0c5590d7d1f27eddc24]

- 官方 only-script ZIP 仅含脚本文件，首次查找 ZIP 内的 META-INF/LICENSE 失败；随后以 Apache 固定发布标签的 POM、NOTICE 和发行脚本页眉核对 Apache-2.0。
- 官方 GitHub HTTPS API 查询发布树遇到速率限制，改为检出固定发布标签，核对返回官方标签所指向的提交身份。
- 独立冷缓存错误摘要用例实际退出 1 且无安装。首轮取证脚本使用逐行查询，Windows PowerShell 将错误信息折行导致检查器退出 1。随后按原始日志跨行核对校验错误和实际退出码，保留原始负例日志。
- 初次数值及回归证明检查将 Enforcer 文本中的 `RequireJavaVersion` 当作小写开头，及将上轮 JSONL 文件格式当作字段差异。检查器已按实际大小写、逐条 JSON 内容和两次本轮结果的原始摘要复核。
- 初次依赖文本比较纳入了以前联网依赖盘点的下载进度与时间行。改为区分项目依赖树及插件解析坐标，332 条受控记录一致；前后日志均保留。
