# ENV-11 AI 运行时

nvidia-smi 驱动和空闲显存采样如下，13.2 为驱动支持，不代表 Toolkit。

```text
NVIDIA GeForce RTX 3060 Laptop GPU, 595.97, 6144 MiB, 5439 MiB, 33 %
| NVIDIA-SMI 595.97                 Driver Version: 595.97         CUDA Version: 13.2     |
```

nvcc 和标准 Toolkit 安装路径未定位。PATH、常用目录、注册应用、进程、服务和监听均未发现 Ollama。OLLAMA_MODELS unset，默认 manifest 根缺失；未扫私人位置。Python 3.14.3 中未定位 torch。没有下载、请求或推理。

[Ollama Windows](https://docs.ollama.com/windows) · [Ollama GPU](https://docs.ollama.com/gpu)
