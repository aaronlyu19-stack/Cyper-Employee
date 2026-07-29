# 技能模板

从学习条目中抽取技能时使用的模板。复制并定制。

---

## 完整模板

```markdown
---
name: skill-name-here
description: "简明描述该技能做什么、什么时候触发。"
---

# 技能名称

简要介绍这个技能解决什么问题、它的来历。

## 快速参考

| 场景 | 动作 |
|------|------|
| [触发条件 1] | [做什么 1] |
| [触发条件 2] | [做什么 2] |

## 背景

为什么这个知识重要。它能防止什么问题。原始学习的上下文。

## 方案

### 步骤

1. 第一步（附命令或代码）
2. 第二步
3. 验证步骤

### 代码示例

\`\`\`language
// 示例代码
\`\`\`

## 常见变体

- **变体 A**：描述及处理方式
- **变体 B**：描述及处理方式

## 注意事项

- 常见错误 #1
- 常见错误 #2

## 相关

- 相关文档链接
- 相关技能链接

## 来源

从学习条目中抽取。
- **Learning ID**: LRN-YYYYMMDD-XXX
- **原始分类**: correction | insight | knowledge_gap | best_practice
- **抽取日期**: YYYY-MM-DD
```

---

## 极简模板

对于不需要完整章节的简单技能：

```markdown
---
name: skill-name-here
description: "做什么、什么时候用。"
---

# 技能名称

[一句话问题描述]

## 方案

[直接给出方案，附命令/代码]

## 来源

- Learning ID: LRN-YYYYMMDD-XXX
```

---

## 带脚本的模板

对于包含可执行辅助工具的技能：

```markdown
---
name: skill-name-here
description: "做什么、什么时候用。"
---

# 技能名称

[简介]

## 快速参考

| 命令 | 用途 |
|------|------|
| `./scripts/helper.sh` | [做什么] |
| `./scripts/validate.sh` | [做什么] |

## 用法

### 自动化（推荐）

\`\`\`bash
./skills/skill-name/scripts/helper.sh [args]
\`\`\`

### 手动步骤

1. 步骤一
2. 步骤二

## 脚本

| 脚本 | 描述 |
|------|------|
| `scripts/helper.sh` | 主工具 |
| `scripts/validate.sh` | 验证检查器 |

## 来源

- Learning ID: LRN-YYYYMMDD-XXX
```

---

## 命名规范

- **技能名**：小写，连字符分隔
  - 正确：`repayment-reconciliation`、`cross-system-enum-check`
  - 错误：`Repayment_Reconciliation`、`CrossSystemEnumCheck`

- **描述**：以动词开头，说明触发条件
  - 正确："检查跨系统枚举值变更的引用方。修改共享枚举、状态码、科目编码前使用。"
  - 错误："枚举相关"

- **文件**：
  - `SKILL.md` — 必需，主文档
  - `scripts/` — 可选，可执行代码
  - `references/` — 可选，详细文档
  - `assets/` — 可选，模板

---

## 抽取检查清单

抽取前：

- [ ] 学习已验证（status: resolved）
- [ ] 方案广泛适用（不是一次性的）
- [ ] 内容完整（包含必要上下文）
- [ ] 名字符合规范
- [ ] 描述简洁且信息充分
- [ ] 快速参考表可操作
- [ ] 代码示例已测试
- [ ] 记录了来源 Learning ID
- [ ] 不含用户数据或生产密钥

抽取后：

- [ ] 原学习条目状态更新为 `promoted_to_skill`
- [ ] 原学习 Metadata 加 `Skill-Path: skills/skill-name`
- [ ] 新会话中冷读该技能，确认自包含
