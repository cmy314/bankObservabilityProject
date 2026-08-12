# 图表索引说明

本目录图表均采用 **[Mermaid](https://mermaid.js.org/)** 语法编写，兼容：

- VS Code / Cursor（插件：**Markdown Preview Mermaid Support**）
- Typora、JetBrains IDE Markdown 预览
- GitHub / GitLab 仓库内 Markdown 渲染

若学校要求 **Visio / PlantUML / Draw.io**，可将下文代码复制到 [mermaid.live](https://mermaid.live) 导出 PNG/SVG。

| 文件 | 内容 |
|------|------|
| [**部署架构图-论文版.drawio**](./部署架构图-论文版.drawio) | **部署专图（推荐）**：docker-compose、端口、监控告警、离线分析；简洁适合论文插图 |
| [**系统总体架构图-三模块数据流.drawio**](./系统总体架构图-三模块数据流.drawio) | **推荐（论文用）**：三模块分色、①～⑬ 数据流；ML 仅 v2021（IF + 短窗容量） |
| [**bank-observability.drawio**](./bank-observability.drawio) | Draw.io 简要版（多页）：系统架构、DFD 上下文、ML 数据流 |
| [**thesis-硕士论文图表-详细版.drawio**](./thesis-硕士论文图表-详细版.drawio) | **硕士论文粒度（推荐）**：多页含 **顶层用例、按网关/认证/八大微服务泳道的模块化用例、观测与机器学习用例细化、分层架构与时序示例、DFD 一层分解、ER（bank_demo）**；diagrams.net 打开后分页导出 PNG/SVG，图号建议在 Word 中统一加注 |
| [架构与时序与DFD.md](./架构与时序与DFD.md) | **推荐**：Mermaid 完整总体架构（三模块+编号数据流）、DFD、时序 |
| [用例与ER图.md](./用例与ER图.md) | Mermaid：用例、ER |

## Draw.io / diagrams.net 如何导出图片

1. 用浏览器打开 [https://app.diagrams.net](https://app.diagrams.net)，或安装 **Draw.io Desktop**。  
2. **文件 → 打开**，选择本目录下的 **`thesis-硕士论文图表-详细版.drawio`**（论文用）或 **`bank-observability.drawio`**（简版）。  
3. 底部切换 **页签**，按论文章节顺序导出各图。  
4. **文件 → 导出为 → PNG**（或 SVG/PDF），按需设置边框与缩放倍率；泳道内元素可在 draw.io 内微调对齐。

> 说明：**无法在未安装 draw.io 的环境下直接生成二进制图片**；仓库提供 `.drawio` XML，由你在本地一键导出。
