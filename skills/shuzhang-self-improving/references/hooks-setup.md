# Hook 配置指南

为数账配置自动化的自我进化触发器。

## 概述

Hook 通过在关键时刻注入提醒来实现主动学习捕捉：
- **UserPromptSubmit**：每次提示后提醒评估学习
- **PostToolUse (Bash)**：命令失败时触发错误检测

## Claude Code 配置

### 项目级配置

在项目根目录创建 `.claude/settings.json`：

```json
{
  "hooks": {
    "UserPromptSubmit": [
      {
        "matcher": "",
        "hooks": [
          {
            "type": "command",
            "command": "./skills/shuzhang-self-improving/scripts/activator.sh"
          }
        ]
      }
    ],
    "PostToolUse": [
      {
        "matcher": "Bash",
        "hooks": [
          {
            "type": "command",
            "command": "./skills/shuzhang-self-improving/scripts/error-detector.sh"
          }
        ]
      }
    ]
  }
}
```

### 用户级配置

加到 `~/.claude/settings.json` 全局激活：

```json
{
  "hooks": {
    "UserPromptSubmit": [
      {
        "matcher": "",
        "hooks": [
          {
            "type": "command",
            "command": "~/.claude/skills/shuzhang-self-improving/scripts/activator.sh"
          }
        ]
      }
    ]
  }
}
```

### 最小化配置（只用激活器）

如果觉得错误检测太频繁，可以只开 UserPromptSubmit：

```json
{
  "hooks": {
    "UserPromptSubmit": [
      {
        "matcher": "",
        "hooks": [
          {
            "type": "command",
            "command": "./skills/shuzhang-self-improving/scripts/activator.sh"
          }
        ]
      }
    ]
  }
}
```

## 验证

### 测试激活器

1. 启用 Hook 配置
2. 启动新的 Claude Code 会话
3. 发送任意提示
4. 确认能看到 `<self-improvement-reminder>` 提醒

### 测试错误检测器

1. 启用 PostToolUse Hook
2. 运行一个会失败的命令：`ls /nonexistent/path`
3. 确认能看到 `<error-detected>` 提醒

### 测试技能抽取脚本

```bash
./skills/shuzhang-self-improving/scripts/extract-skill.sh test-skill --dry-run
```

## 故障排查

### Hook 不触发

1. **检查脚本权限**：`chmod +x scripts/*.sh`
2. **检查路径**：用绝对路径或项目根目录的相对路径
3. **检查配置位置**：项目级 vs 用户级
4. **重启会话**：Hook 在会话启动时加载

### 权限被拒

```bash
chmod +x ./skills/shuzhang-self-improving/scripts/activator.sh
chmod +x ./skills/shuzhang-self-improving/scripts/error-detector.sh
chmod +x ./skills/shuzhang-self-improving/scripts/extract-skill.sh
```

### 开销太大

如果激活器感觉太频繁：

1. **用最小化配置**：只开 UserPromptSubmit，关掉 PostToolUse
2. **加匹配器过滤**：只在特定关键词时触发：

```json
{
  "matcher": "fix|debug|error|issue|review|评审|排查|对账",
  "hooks": [...]
}
```

## Hook 输出预算

激活器设计为轻量级：
- **目标**：每次 ~80-120 tokens
- **内容**：结构化提醒，不是详细指令
- **格式**：XML 标签便于解析
