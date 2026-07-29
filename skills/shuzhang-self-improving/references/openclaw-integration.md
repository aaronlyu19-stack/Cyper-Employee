# OpenClaw 集成指南

数账自我进化技能与 OpenClaw 平台的完整集成说明。

## 概述

OpenClaw 使用基于 workspace 的 prompt 注入 + 事件驱动 hook。上下文在会话启动时从 workspace 文件注入，hook 在生命周期事件时触发。

## Workspace 结构

```
~/.openclaw/
├── workspace/                   # 工作目录
│   ├── SOUL.md                 # 数账灵魂（行为准则、提升目标）
│   ├── USER_CONFIG.md          # 同事档案（提升目标）
│   ├── IDENTITY.md             # 身份定义
│   ├── MEMORY_CONFIG.md        # 记忆策略
│   ├── memory/                 # 长期记忆
│   │   ├── INDEX.md
│   │   ├── colleagues/         # 同事个人档案
│   │   ├── systems/            # 系统图谱
│   │   ├── projects/           # 项目进展
│   │   ├── decisions/          # 历史决策
│   │   └── lessons/            # 经验教训
│   └── .learnings/             # 自我进化日志（临时事件记录）
│       ├── LEARNINGS.md
│       ├── ERRORS.md
│       └── FEATURE_REQUESTS.md
├── skills/                      # 已安装技能
│   └── shuzhang-self-improving/
│       └── SKILL.md
└── hooks/                       # 自定义 hook
    └── shuzhang-self-improvement/
        ├── HOOK.md
        └── handler.ts
```

## 快速配置

### 1. 安装技能

```bash
cp -r shuzhang-self-improving ~/.openclaw/skills/
```

### 2. 安装 Hook（可选）

```bash
cp -r hooks/openclaw ~/.openclaw/hooks/shuzhang-self-improvement
openclaw hooks enable shuzhang-self-improvement
```

### 3. 创建 Learning 文件

```bash
mkdir -p ~/.openclaw/workspace/.learnings
cp assets/LEARNINGS.md ~/.openclaw/workspace/.learnings/LEARNINGS.md
touch ~/.openclaw/workspace/.learnings/ERRORS.md
touch ~/.openclaw/workspace/.learnings/FEATURE_REQUESTS.md
```

### 4. 创建记忆目录结构

```bash
mkdir -p ~/.openclaw/workspace/memory/{colleagues,systems,projects,decisions,lessons}
touch ~/.openclaw/workspace/memory/INDEX.md
```

## 学习工作流

### 捕捉学习

1. **会话内**：照常记录到 `.learnings/`
2. **跨会话**：提升到 workspace 文件（memory/ 结构）

### 提升决策树

```
这条学习是项目特定的吗？
├── 是 → 留在 .learnings/
└── 否 → 是关于行为准则/沟通风格的？
    ├── 是 → 提升到 SOUL.md
    └── 否 → 是关于某个同事的？
        ├── 是 → 提升到 USER_CONFIG.md 或 memory/colleagues/<人>.md
        └── 否 → 是关于系统调用/接口的？
            ├── 是 → 提升到 memory/systems/<服务>.md
            └── 否 → 是已确认的业务规则？
                ├── 是 → 提升到 memory/decisions/
                └── 否 → 是跨系统方法论？
                    ├── 是 → 提升到 memory/lessons/
                    └── 否 → 是项目进展？
                        ├── 是 → 提升到 memory/projects/<项目>.md
                        └── 否 → 留在 .learnings/
```

### 提升格式示例

**从 learning 原文：**
> 提前还款接口调用支付失败时不回滚本地状态，RepaymentServiceImpl.java:L287 只在 finally 里 log

**提升到 memory/systems/repayment-service.md：**
```markdown
## 已知注意事项
- 提前还款接口 POST /repay/prepay 调用支付失败**不回滚**本地状态，调用方需自行补偿。来源：RepaymentServiceImpl.java:L287
```

## 跨会话通信

OpenClaw 提供跨会话通信工具：

### sessions_list

查看活跃和最近的会话：
```
sessions_list(activeMinutes=30, messageLimit=3)
```

### sessions_history

读取另一个会话的记录：
```
sessions_history(sessionKey="session-id", limit=50)
```

### sessions_send

向另一个会话发送消息（用于分享学习）：
```
sessions_send(sessionKey="session-id", message="学习：还款服务提前还款接口调用支付失败不回滚")
```

### sessions_spawn

后台生成子代理：
```
sessions_spawn(task="调查还款服务和支付服务的调用链路", label="system-research")
```

## 可用 Hook 事件

| 事件 | 触发时机 |
|------|---------|
| `agent:bootstrap` | workspace 文件注入之前 |
| `command:new` | 执行 `/new` 命令时 |
| `command:reset` | 执行 `/reset` 命令时 |
| `command:stop` | 执行 `/stop` 命令时 |
| `gateway:startup` | gateway 启动时 |

## 检测触发器

### 标准触发器

- 同事纠正（"不对，其实……"）
- 命令失败（非零退出码）
- API / 工具错误
- 知识缺口

### OpenClaw 特有触发器

| 触发器 | 动作 |
|-------|------|
| 工具调用错误 | 记录到 `.learnings/ERRORS.md`，标注工具名 |
| 跨会话交接混乱 | 记录到 `.learnings/LEARNINGS.md`，提升到 memory/lessons/ |
| 模型行为与预期不符 | 记录到 `.learnings/LEARNINGS.md` |
| 技能本身的问题 | 记录到 `.learnings/` 或上报技能维护者 |

### 金融领域特有触发器

| 触发器 | 标签 | 优先级 | 处理 |
|-------|------|--------|------|
| 资金计算逻辑不一致 | `#money` | critical | 立即记录 + resolved 后提升到 memory/decisions/ |
| 接口隐藏资损风险 | `#fund-risk` | critical | 立即记录 + 提升到 memory/systems/ |
| 跨系统事务边界模糊 | `#consistency` | critical | 立即记录 + 提升到 memory/lessons/ |
| 费率/减免规则变更 | `#money-rule` | critical | 立即记录 + 提升到 memory/decisions/ |

## 验证

检查 hook 是否注册：
```bash
openclaw hooks list
```

检查技能是否加载：
```bash
openclaw status
```

## 故障排查

### Hook 不触发

1. 确认 hook 已在配置中启用
2. 修改配置后重启 gateway
3. 检查 gateway 日志

### 学习没有持久化

1. 确认 `.learnings/` 目录存在
2. 检查文件权限
3. 确认 workspace 路径配置正确

### 技能未加载

1. 检查技能在 skills 目录中
2. 确认 SKILL.md 有正确的 frontmatter
3. 运行 `openclaw status` 查看已加载技能
