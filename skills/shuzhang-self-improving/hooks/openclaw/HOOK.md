---
name: shuzhang-self-improvement
description: "在 agent bootstrap 时注入数账自我进化提醒"
metadata: {"openclaw":{"emoji":"🛠️","events":["agent:bootstrap"]}}
---

# 数账自我进化 Hook

在 agent bootstrap 时注入提醒，让数账评估是否有可捕捉的学习。

## 功能

- 在 `agent:bootstrap` 事件触发（workspace 文件注入之前）
- 添加一个提醒块，检查 `.learnings/` 中的相关条目
- 提醒数账记录纠正、错误和发现
- 包含金融领域的特殊提醒（资金/资损/一致性/费率）

## 配置

无需额外配置。启用方式：

```bash
openclaw hooks enable shuzhang-self-improvement
```
