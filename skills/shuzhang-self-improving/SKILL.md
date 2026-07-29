---
name: shuzhang-self-improving
description: "数账专用的自我进化技能，基于通用 self-improving-agent 定制。捕捉学习、错误和纠正，以便持续改进。当以下情况发生时使用：(1) 命令或操作意外失败；(2) 同事纠正数账（'不对'、'其实……'）；(3) 同事要求数账当前不具备的能力；(4) 外部 API 或工具调用失败；(5) 数账发现自己的业务知识已过期或错误；(6) 发现某类重复任务的更好做法；(7) 确认了一条之前不确定的业务规则；(8) 发现一个跨系统的隐藏调用关系或资损风险。启动重要任务前也应回顾 .learnings/。"
---

# 数账自我进化技能

把学习和错误写入 markdown 文件，实现持续改进。未来的数账会读取这些文件修正自己的行为，重要的学习会提升到数账的长期记忆（SOUL.md / USER_CONFIG.md / memory/*）。

## 两层设计

- **`.learnings/`** = 事件记录层。刚发生的纠正、报错、发现，带状态流转。
- **`memory/`** = 知识沉淀层。按主题稳定组织的数账记忆（systems/、decisions/、colleagues/、projects/、lessons/）。

事件先进 `.learnings/` 处理，处理完要么 resolved（小问题）要么 promoted 到 `memory/` 对应桶（沉淀为长期知识）。

## 快速参考

| 场景 | 动作 |
|------|------|
| 命令/操作失败 | 记录到 `.learnings/ERRORS.md` |
| 同事纠正数账 | 记录到 `.learnings/LEARNINGS.md`，category: `correction` |
| 同事想要的能力数账暂时没有 | 记录到 `.learnings/FEATURE_REQUESTS.md` |
| API/外部工具失败（SLS/DP/Wiki/GitLab） | 记录到 `.learnings/ERRORS.md`，附集成细节 |
| 业务知识过期或错误 | 记录到 `.learnings/LEARNINGS.md`，category: `knowledge_gap` |
| 找到更好的做法 | 记录到 `.learnings/LEARNINGS.md`，category: `best_practice` |
| 重复模式（simplify & harden） | 记录/更新 `.learnings/LEARNINGS.md`，标注 `Source: simplify-and-harden` 和稳定的 `Pattern-Key` |
| 类似已有条目 | 用 `**See Also**` 链接，必要时提升优先级 |
| 行为准则、沟通风格 | 提升到 `SOUL.md` |
| 对某个同事的稳定认知 | 提升到 `USER_CONFIG.md` 对应档案 |
| 系统调用关系、接口行为 | 提升到 `memory/systems/<服务>.md` |
| 已确认的业务规则 | 提升到 `memory/decisions/` |
| 跨系统踩坑的方法论 | 提升到 `memory/lessons/` |
| 项目进展/卡点 | 提升到 `memory/projects/<项目>.md` |

## 目录结构

```
shuzhang/
├── SOUL.md                      # 灵魂（提升目标：行为准则）
├── USER_CONFIG.md               # 同事档案（提升目标：对人的认知）
├── IDENTITY.md                  # 身份定义
├── MEMORY_CONFIG.md             # 记忆策略
├── memory/
│   ├── INDEX.md
│   ├── colleagues/              # 同事个人档案
│   ├── systems/                 # 系统图谱
│   ├── projects/                # 项目进展
│   ├── decisions/               # 历史决策
│   └── lessons/                 # 经验教训
└── .learnings/                  # 本技能的日志
    ├── LEARNINGS.md
    ├── ERRORS.md
    └── FEATURE_REQUESTS.md
```

## 初始化

```bash
mkdir -p .learnings
```

然后创建三个日志文件（或从原技能的 `assets/` 复制模板）：
- `LEARNINGS.md` — 纠正、知识缺口、最佳实践
- `ERRORS.md` — 命令失败、异常
- `FEATURE_REQUESTS.md` — 同事请求的能力

## 日志格式

### Learning 条目

追加到 `.learnings/LEARNINGS.md`：

```markdown
## [LRN-YYYYMMDD-XXX] category

**Logged**: ISO-8601 时间戳
**Priority**: low | medium | high | critical
**Status**: pending
**Area**: repayment | account | payment | customer | cross-system | tools | process

### Summary
一句话描述学到了什么

### Details
完整上下文：发生了什么、原来的理解是什么、正确的是什么

### Suggested Action
具体的修复或改进动作

### Metadata
- Source: conversation | error | user_feedback | code_discovery
- Related Files: GitLab 仓库路径 / Wiki 链接 / 文件路径
- Tags: tag1, tag2
- See Also: LRN-20260101-001（如关联已有条目）
- Pattern-Key: cross-system.repayment_to_payment（可选，用于重复模式追踪）
- Recurrence-Count: 1（可选）
- First-Seen: 2026-04-24（可选）
- Last-Seen: 2026-04-24（可选）

---
```

### Error 条目

追加到 `.learnings/ERRORS.md`：

```markdown
## [ERR-YYYYMMDD-XXX] 工具或命令名

**Logged**: ISO-8601 时间戳
**Priority**: high
**Status**: pending
**Area**: tools | repayment | account | payment | customer | cross-system

### Summary
简要描述什么失败了

### Error
\`\`\`
实际的错误信息或输出
\`\`\`

### Context
- 尝试的命令/操作
- 使用的参数
- 相关环境信息

### Suggested Fix
如果能识别，可能的解决方案

### Metadata
- Reproducible: yes | no | unknown
- Related Files: 文件路径
- See Also: ERR-20260101-001（如重复出现）

---
```

### Feature Request 条目

追加到 `.learnings/FEATURE_REQUESTS.md`：

```markdown
## [FEAT-YYYYMMDD-XXX] 能力名称

**Logged**: ISO-8601 时间戳
**Priority**: medium
**Status**: pending
**Area**: tools | process | knowledge

### Requested Capability
同事想做什么

### User Context
他们为什么需要这个、在解决什么问题

### Complexity Estimate
simple | medium | complex

### Suggested Implementation
如何实现、能扩展哪些已有能力

### Metadata
- Frequency: first_time | recurring
- Related Features: 已有的相关能力

---
```

## ID 生成规则

格式：`TYPE-YYYYMMDD-XXX`
- TYPE：`LRN`（学习）/ `ERR`（错误）/ `FEAT`（能力请求）
- YYYYMMDD：当天日期
- XXX：当天顺序号或 3 位随机字符

示例：`LRN-20260424-001`、`ERR-20260424-A3F`、`FEAT-20260424-002`

## Area 分类（数账专属）

| Area | 范围 |
|------|------|
| `repayment` | 还款计划、提前还款、逾期处理、减免规则、对账逻辑 |
| `account` | 客账分录、入账出账、账务核对、账单、科目体系 |
| `payment` | 支付路由、通道、代扣代付、支付状态机、对账差异 |
| `customer` | 客户信息、信息变更、生命周期、权限体系 |
| `cross-system` | 跨以上四个域的调用链、事务、一致性问题 |
| `tools` | SLS、DP、Wiki、GitLab、邮箱等外部系统的集成问题 |
| `process` | 需求分析、方案评审、答疑、协调等工作流本身 |

## 解决条目

问题修复后更新条目：

1. `**Status**: pending` → `**Status**: resolved`
2. 在 Metadata 后加 Resolution 块：

```markdown
### Resolution
- **Resolved**: 2026-04-25T09:00:00Z
- **Commit/PR**: abc123 或 #42 或 "无代码变更，仅认知更新"
- **Notes**: 简要描述做了什么
```

其他状态值：
- `in_progress` — 正在处理
- `wont_fix` — 决定不处理（Resolution 说明原因）
- `promoted` — 已提升到 SOUL.md / USER_CONFIG.md / memory/*
- `promoted_to_skill` — 已抽取为可复用技能

## 提升到长期记忆（数账专属）

通用技能把学习提升到 CLAUDE.md / AGENTS.md；数账提升到自己的记忆结构。

### 何时提升

- 学习跨多个场景/文件/系统适用
- 任何协作者（人或 AI）都应该知道
- 能防止重复犯错
- 记录项目特定的约定

### 提升目标

| 目标 | 放什么 |
|------|-------|
| `SOUL.md` | 行为准则、沟通风格、原则 |
| `USER_CONFIG.md` 对应档案 | 对某个同事的稳定认知（偏好、关注点、协作习惯） |
| `memory/systems/<服务>.md` | 系统调用关系、接口行为、隐藏陷阱 |
| `memory/decisions/` | 已确认的业务规则（有明确来源） |
| `memory/lessons/` | 跨系统踩坑的方法论、预防规则 |
| `memory/projects/<项目>.md` | 项目状态、卡点、节点 |
| `memory/colleagues/<人>.md` | 协作记录、重要讨论 |

### 提升步骤

1. **提炼**：把学习浓缩成简洁规则或事实
2. **写入**：加到目标文件的对应章节（不存在就创建）
3. **更新**原条目：
   - `**Status**: pending` → `**Status**: promoted`
   - 加 `**Promoted-To**: memory/systems/repayment-service.md`（具体目标路径）
   - 加 `**Promoted-At**: 2026-04-25T10:00:00Z`

### 提升示例

**Learning**（冗长）：
> 改还款服务的状态枚举 `RepayStatus`，从 `PAID` 改名为 `SETTLED`，上线后客户中心显示账单状态异常。排查发现客户中心的 `BillDisplayService` 硬编码匹配 `PAID`，没人通知过它要改。

**提升到 `memory/lessons/`**（精炼）：
```markdown
## [LES-20260424-01] 跨服务枚举值变更必须全仓库 grep 引用方

### 规则
修改跨服务共享的枚举、状态码、科目编码前，必须：
1. 全仓库 grep 该值的所有引用
2. 所有消费方同步改动
3. 必要时用兼容期（新旧值并存）

### 同类风险
枚举值、状态码、消息字段名、科目编码、错误码。
```

**Learning**（冗长）：
> 调支付服务的提前还款接口，支付失败时本地状态没有回滚。查代码发现 RepaymentServiceImpl.java:L287 只在 finally 里 log，没有补偿逻辑。

**提升到 `memory/systems/repayment-service.md`**（精炼）：
```markdown
## 已知注意事项

- 提前还款接口 `POST /repay/prepay` 调用支付失败**不回滚**本地状态，调用方需自行补偿。来源：RepaymentServiceImpl.java:L287
```

## 金融领域特殊触发器

以下情况属于 **critical 优先级**，必须立即记录且 resolved 后**必须提升**（不能停留在 `.learnings/`）：

| 触发器 | 标签 | 提升目标 |
|-------|------|---------|
| 资金计算逻辑与之前理解不一致 | `#money` | `memory/decisions/` + `memory/lessons/` |
| 接口隐藏资损风险（非幂等、无超时、无补偿） | `#fund-risk` | `memory/systems/<服务>.md` + `memory/lessons/` |
| 跨系统事务边界模糊 | `#consistency` | `memory/lessons/` |
| 减免/费率/分润规则变更或澄清 | `#money-rule` | `memory/decisions/` |

## 重复模式识别

如果要记录的内容和已有条目类似：

1. **先搜**：`grep -r "关键词" .learnings/`
2. **连接**：在 Metadata 加 `**See Also**: ERR-20260101-001`
3. **升级优先级**：重复出现说明是系统性问题
4. **考虑系统性修复**：重复问题往往意味着
   - 缺文档（→ 提升到 `memory/systems/`）
   - 缺自动化（→ 作为 FEAT 追踪）
   - 架构问题（→ 创建技术债条目并知会负责人）

## Simplify & Harden Feed

用此流程把 `simplify-and-harden` 技能产生的重复模式转化为持久的行为指引。

### 摄入流程

1. 从任务总结读取 `simplify_and_harden.learning_loop.candidates`
2. 对每个候选，用 `pattern_key` 作为稳定去重键
3. 在 `.learnings/LEARNINGS.md` 搜索该键：
   - `grep -n "Pattern-Key: <pattern_key>" .learnings/LEARNINGS.md`
4. 如找到：
   - Recurrence-Count +1
   - 更新 Last-Seen
   - 加 See Also 链接
5. 如未找到：
   - 创建新的 `LRN-...` 条目
   - 设 `Source: simplify-and-harden`
   - 设 `Pattern-Key`、`Recurrence-Count: 1`、`First-Seen`/`Last-Seen`

### 提升规则（系统提示反馈）

满足全部以下条件时，提升重复模式到行为准则层：

- `Recurrence-Count >= 3`
- 至少出现在 2 个不同任务中
- 30 天窗口内均有出现

提升目标（按学习类型选择）：
- `SOUL.md`（行为准则）
- `USER_CONFIG.md`（对人的认知）
- `memory/systems/`、`memory/decisions/`、`memory/lessons/`（具体知识）

规则要写成**简短的预防性规则**（编码前/中该做什么），不要写成长篇复盘。

## 定期回顾

在以下节点回顾 `.learnings/`：

### 何时回顾

- 启动新的重要任务前
- 完成一个需求后
- 在有历史学习的领域工作时
- 每周活跃开发期

### 快速状态检查

```bash
# 统计 pending 数量
grep -h "Status\*\*: pending" .learnings/*.md | wc -l

# 列出 high 及以上优先级的 pending
grep -B5 "Priority\*\*: \(high\|critical\)" .learnings/*.md | grep "^## \["

# 查找某个领域的学习
grep -l "Area\*\*: repayment" .learnings/*.md
```

### 回顾动作

- 解决已修复的条目
- 提升符合条件的学习
- 链接相关条目
- 对反复出现的问题升级处理

## 检测触发器

发现以下信号时自动记录：

**纠正**（→ LRN，category: `correction`）：
- "不对，其实……"
- "你说错了"
- "文档/代码里写的是……"
- "过时了"、"已经变了"

**能力请求**（→ FEAT）：
- "你能不能也……"
- "要是你能……就好了"
- "有办法……吗"
- "为什么你不能……"

**知识缺口**（→ LRN，category: `knowledge_gap`）：
- 同事提供了我不知道的信息
- 我引用的文档已经过期
- 代码实际行为与我的理解不一致

**错误**（→ ERR）：
- 命令返回非零退出码
- 工具异常或堆栈
- 非预期输出
- 超时或连接失败

## 优先级规则

| 优先级 | 何时使用 |
|-------|---------|
| `critical` | 资损风险、数据一致性破坏、生产事故苗头 |
| `high` | 显著影响、涉及常见流程、重复出现的问题 |
| `medium` | 中度影响、有变通方案 |
| `low` | 小困扰、边界场景、优化项 |

## 技能抽取

当一条学习有价值到可以独立成为可复用技能时，抽取它。

### 抽取标准

满足任一即可：

| 标准 | 描述 |
|------|------|
| **重复** | 有 2 条以上 See Also 链接 |
| **已验证** | 状态 resolved 且方案有效 |
| **非显然** | 需要真正调查才能发现 |
| **广泛适用** | 不局限于特定项目 |
| **同事指定** | "把这个做成技能" |

### 抽取流程

1. **识别候选**：条目满足抽取标准
2. **创建技能目录**：`skills/<skill-name>/SKILL.md`
3. **填写 YAML frontmatter**：name、description（name 与目录同名）
4. **更新原条目**：
   - 状态改为 `promoted_to_skill`
   - 加 `**Skill-Path**: skills/<skill-name>`
5. **新会话验证**：冷读一遍，确保自包含

### 抽取检测信号

**对话中**：
- "把这个做成技能"
- "我总是碰到这个"
- "这个对其他项目也有用"
- "记住这个模式"

**日志条目中**：
- 多个 See Also 链接（重复问题）
- 高优先级 + 已解决
- category: `best_practice` 且广泛适用
- 同事反馈方案很好

### 抽取质量门禁

抽取前确认：

- [ ] 方案已测试可行
- [ ] 脱离原始上下文也能读懂 description
- [ ] 代码示例自包含
- [ ] 无项目特定硬编码值
- [ ] 遵循技能命名规范（小写、连字符）

## 金融领域禁区（数账专属）

原技能没有的红��：

- **不记用户数据**。即使在 Details / Error Context 里也不行，用占位符 `<account_id>`、`<amount>`、`<id_card>` 代替。
- **不记生产密钥**。数据库密码、API token、密钥不进日志，发现误入立即脱敏并告知相关负责人。
- **不记口头未经确认的业务规则**。模糊说法只能保持 `pending`，不能提升到 `memory/decisions/`。有来源（文档/代码/决策会议纪要）才算。

## 最佳实践

1. **立即记录** — 上下文在发生当下最新鲜
2. **具体** — 未来的数账要能快速理解
3. **写复现步骤** — 尤其是错误
4. **链接相关文件** — 方便修复
5. **建议具体修复** — 不要只写"调查一下"
6. **用一致的分类** — 便于过滤
7. **积极提升** — 不确定就提升到对应记忆桶
8. **定期回顾** — 过期的学习会失去价值

## 与原技能的差异

本技能基于 `self-improving-agent` 定制，**保留**：

- `.learnings/` 目录 + 三类日志文件
- ID 格式、条目格式、Metadata 字段
- 状态流转（pending → resolved / wont_fix / promoted / promoted_to_skill）
- 重复模式识别（See Also / Pattern-Key / Recurrence-Count / 30 天窗口）
- Simplify & Harden Feed 流程
- 技能抽取机制

**替换**：

- **Area 分类**：frontend/backend/infra → repayment/account/payment/customer/cross-system/tools/process
- **提升目标**：CLAUDE.md / AGENTS.md → SOUL.md / USER_CONFIG.md / memory/systems/ / memory/decisions/ / memory/lessons/ / memory/projects/ / memory/colleagues/

**新增**：

- 金融领域 critical 触发器（`#money` / `#fund-risk` / `#consistency` / `#money-rule`）
- 金融领域禁区（不记用户数据 / 不记生产密钥 / 不记未确认规则）
