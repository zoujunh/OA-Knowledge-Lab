# ENV-08 监听与防火墙

Get-NetTCPConnection -State Listen 两次未在 3306、33060、3307、33061、13306、18080、15173、11434 发现监听。Get-NetConnectionProfile、Get-NetFirewallProfile/Rule -PolicyStore ActiveStore 输出选段。

```text
NET_PROFILE Public count=5
FIREWALL Domain Enabled=False Inbound=Block
FIREWALL Private Enabled=False Inbound=Block
FIREWALL Public Enabled=False Inbound=Block
Enabled inbound rule count=869
```

```text
TCP:3306 action=Allow profile=Any remote=Any
TCP:33060 action=Allow profile=Any remote=Any
```

规则筛选覆盖明确列出的端口。命中的旧端口允许规则不能提供防护，三个 profile 均停用。Lab 配置摘要与上轮一致，Classic 回环和禁用 X 未见。服务停止时无监听，只证明当前状态，无远端或回环连接测试。
