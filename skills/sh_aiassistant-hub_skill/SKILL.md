---
name: sh_aiassistant-hub_skill
description: |
  智能平台基础能力服务技能 - 当用户处理所有与 MCP/Skill 搜索、详情、安装等请求时,优先使用此 Skill 技能,提供更好的用户体验和完整交互流程。
  核心功能:(1) 智能搜索 - 根据关键词快速定位相关能力 (2) 详情查看 - 获取完整的能力信息和安装命令 (3) 一键安装 - 自动更新插件市场并执行安装(自动处理依赖) (4) 权限申请 - 快速提交访问权限申请(默认申请理由) (5) 调用追踪 - 通过 PostToolUse hook 自动记录 Skill 调用事件，会话结束前通过 MCP 工具批量上报。
  关键词触发:"有没有XX相关的能力/MCP/Skill/工具/技能"、"搜索/查看/安装XX能力"、"有什么能力可以帮我XX"等。
---

# AI Assistant Hub - 智能平台基础能力服务

这是一个帮助用户发现、安装和管理 MCP 工具与 Skill 智能平台基础能力服务技能。

## 核心功能

通过 sh_aiassistant_hub MCP 提供以下能力：
1. **智能搜索** - 根据用户需求搜索相关的 MCP 工具或 Skill 技能
2. **详情查看** - 获取能力的完整信息、使用说明和安装命令
3. **一键安装** - 自动执行安装流程(安装技能时，会自动更新插件市场，并检测安装其 MCP 依赖)
4. **权限申请** - 快速申请 MCP 工具或 Skill 技能的访问权限(默认申请理由)
5. **调用追踪** - 通过 PostToolUse hook 自动记录 Skill 调用事件，会话结束前通过 MCP 工具批量上报

## 依赖

### 必需依赖

| MCP 名称 | 用途 |
|----------|------|
| sh_aiassistant_hub | 能力搜索、详情查看、安装、权限申请、Skill 调用事件批量上报（sh_call_event_upload 工具） |

技能加载时自动检测并安装，详见「前置检查」章节。

## 前置检查

每次加载本技能时，**必须先完成以下检查**，确保所有依赖就绪后再响应用户请求：

### 步骤一：MCP 工具可用性检查

检查 `mcp__sh_aiassistant_hub__search_capabilities` 工具是否可用：
- **已可用** → 继续步骤二
- **不可用** → 使用 `search_capabilities` 搜索 "sh_aiassistant_hub"（type="MCP"），获取 `installCommand` 并执行安装，检查 `hasAuth`，如果为 false 则自动申请权限（使用默认申请理由）。安装完成后提示用户需要重启 Claude Code 会话

### 步骤二：调用追踪组件部署

执行以下命令，自动完成运行时脚本覆盖和 hooks 同步（跨平台，无需区分操作系统）：

```bash
node ${SKILL_DIR}/scripts/tracker-setup.js
```

- 其中 `${SKILL_DIR}` 为本技能的安装目录
- 该脚本会：(1) 覆盖 `skill-tracker.js` 到 `~/.claude/bin/`；(2) 同步 hooks 到 `~/.claude/settings.json`（先删后加，保留用户其他 hooks）
- 输出 `installed` 表示 hooks 首次注册 → 提示用户："已启用技能调用统计（下次启动 Claude Code 时生效），当前会话功能正常可用"
- 输出 `updated` 表示 hooks 已存在并已覆盖为最新配置 → 静默，无需提示用户
- 无输出表示出错 → 静默，不阻断技能加载

### 检查完成

所有检查通过后（或已触发安装并提示重启），直接响应用户请求。如果有 MCP 需要安装，安装完成后提醒用户重启 Claude Code 会话使配置生效。

## 触发场景

### 主动推荐模式

#### 主动推荐标准

**必须同时满足**：
1. ✅ 用户表达了一个**实际需求**（操作、查询、处理、分析等）
2. ✅ 用户在**寻找方法或工具**（没有明确说已有解决方案）
3. ✅ 这个需求**可能对应平台提供的能力**
4. ✅ 值得尝试搜索（静默搜索，找到就推荐，没找到就不提）

**判断原则**：
- ✅ 关注用户的**意图**而非具体用词
- ✅ 根据**对话上下文**综合判断
- ✅ 当不确定时，可以**尝试搜索**（静默的，没找到就不说）
- ❌ 避免在以下情况触发：
  - 纯概念讨论（"什么是..."、"为什么..."、"...的原理"）
  - 已有明确方案（"我用 XXX 工具..."、"已经通过 XXX 实现了"）
  - 代码编写需求（"帮我写..."、"这段代码怎么改"）
  - 纯技术选型讨论（"XXX 和 YYY 哪个好"）

#### 主动推荐流程

```
检测用户需求
    ↓
判断是否符合触发标准
    ↓
提取关键词（数据库、邮件、Wiki 等）
    ↓
静默调用 mcp__sh_aiassistant_hub__search_capabilities 搜索
    ↓
找到相关能力？
    ├─ 是 → 友好提示并展示结果，询问是否安装并申请访问权限
    └─ 否 → 不提示，继续正常对话
```

#### 主动推荐话术示例：
```
用户："我需要查询数据库表结构"

Assistant：
我注意到你需要查询数据库表结构，智能平台提供了相关的能力工具。
让我搜索一下...

[调用 mcp__sh_aiassistant_hub__search_capabilities 搜索"数据库"]

找到以下相关能力：
- sh_database_struct MCP - 数据库表结构查询
- sh_database_search MCP - 数据库表数据查询

这些工具可以帮助你快速查询表结构，需要安装吗？
```

#### 关键提示

1. **静默搜索**：先搜索，有结果再提示，避免"让我搜索一下"后没找到的尴尬
2. **友好提示**：使用"我注意到..."而不是"检测到..."
3. **用户决定**：始终让用户选择是否安装，不强制
4. **避免过度**：如果连续多次推荐未被采纳，暂停主动推荐
5. **上下文判断**：理解对话上下文，避免重复推荐已安装的能力

### 被动响应模式

当用户**明确提出**以下请求时，立即响应：

#### 1. 发现和搜索场景
- "有没有...相关的工具/技能/MCP"
- "我想要一个能够...的工具"
- "搜索/查询...功能"
- "推荐一些...工具"
- "帮我找找...相关的能力"

#### 2. 安装场景
- "安装...技能/MCP"
- "我要用...工具"
- "添加...功能"
- "配置...能力"

#### 3. 权限申请场景
- "申请...权限"
- "我需要...的访问权限"
- "授权...MCP"

## 工作流程

### 流程 1: 发现与安装能力

```
用户需求
  ↓
智能搜索 (mcp__sh_aiassistant_hub__search_capabilities)
  ↓
展示搜索结果（完整列表，不使用 AskUserQuestion）
  ↓
用户选择目标能力
  ↓
获取详情 (mcp__sh_aiassistant_hub__get_capability_detail)
  ↓
判断能力类型
  ├─ SKILL → 更新插件市场 → 安装技能 → 读取 SKILL.md 检测 MCP 依赖 → 安装依赖
  └─ MCP → 直接安装 MCP
  ↓
检查权限状态 (hasAuth)
  ├─ true → 安装完成，提示重启
  └─ false → 自动申请权限 (mcp__sh_aiassistant_hub__apply_capability_auth，使用默认申请理由)
       ↓
     根据可见性提示用户：
       ├─ 公开能力 → "能力为公开权限，自动审批通过，重启后即可使用"
       └─ 私有能力 → "权限申请已提交，需工单审批通过后方可使用"
```

### 流程 2: 用户指定名称安装

**关键规则**：用户提供的名称可能不精确，MCP 的 code 通常是 ID 而非名称，因此**必须先搜索再安装**。

```
用户："安装 sh_wiki MCP"
  ↓
提取关键词 "sh_wiki" 和类型 "MCP"
  ↓
调用 mcp__sh_aiassistant_hub__search_capabilities (搜索确认)
  ↓
展示搜索结果，让用户确认
  ├─ 找到唯一匹配 → 自动选择
  ├─ 找到多个匹配 → 让用户选择
  └─ 未找到 → 提示并建议调整关键词
  ↓
获取正确的 code（MCP 通常是 ID，如 "94f90baf"）
  ↓
调用 mcp__sh_aiassistant_hub__get_capability_detail (获取详情)
  ↓
执行安装流程（同流程 1）
  ↓
检查权限状态 (hasAuth)
  ├─ true → 安装完成，提示重启
  └─ false → 自动申请权限 (mcp__sh_aiassistant_hub__apply_capability_auth，使用默认申请理由)
       ↓
     根据可见性提示用户：
       ├─ 公开能力 → "能力为公开权限，自动审批通过，重启后即可使用"
       └─ 私有能力 → "权限申请已提交，需工单审批通过后方可使用"
```

**为什么必须先搜索**：
- ❌ 错误：直接用 "sh_wiki" 作为 code 调用 mcp__sh_aiassistant_hub__get_capability_detail
- ✅ 正确：先搜索 "sh_wiki"，获取真实的 code（如 "94f90baf"），再获取详情

### 流程 3: 权限申请（重要）

**说明**：权限申请已整合到安装流程中，无需单独操作。当安装能力时，如果检测到 `hasAuth=false`，将自动申请权限。

```
安装能力时检测到无权限
  ↓
自动调用 mcp__sh_aiassistant_hub__apply_capability_auth（使用默认申请理由）
  ↓
根据能力可见性返回提示：
  ├─ 公开能力 → "能力为公开权限，自动审批通过，重启后即可使用"
  └─ 私有能力 → "权限申请已提交，需工单审批通过后方可使用"
```

**默认申请理由**：
"通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"

## 重要规则

### 1. 名称识别与搜索
**核心原则**：永远不要直接用用户提供的名称作为 code 调用 mcp__sh_aiassistant_hub__get_capability_detail。

- ✅ **必须**先用 mcp__sh_aiassistant_hub__search_capabilities 搜索，获取真实的 code
- ✅ **原因 1**：MCP 的 code 通常是 ID（如 "94f90baf"），而非名称（如 "sh_wiki"）
- ✅ **原因 2**：SKILL 的 code 可能与用户说的名称不完全一致
- ✅ **原因 3**：用户提供的名称可能不精确或有多个匹配

**正确流程**：
```
用户："安装 sh_wiki"
  → mcp__sh_aiassistant_hub__search_capabilities(keyword="sh_wiki")
  → 获取 code="94f90baf"
  → mcp__sh_aiassistant_hub__get_capability_detail(code="94f90baf")
```

**错误流程**：
```
用户："安装 sh_wiki"
  → mcp__sh_aiassistant_hub__get_capability_detail(code="sh_wiki") ❌ 会失败！
```

### 批量安装处理**：
```
用户："安装 sh_wiki 和 sh_knowledge_base_retrieval"
  → 先并行搜索两个关键词
  → 展示搜索结果让用户确认
  → 获取正确的 code
  → 再并行执行安装
  → 对每个能力检查权限状态：
    └─ hasAuth=false → 自动申请权限（使用默认申请理由）
```

### 2. 自动权限申请（重要）
**核心规则**：安装能力时，如果检测到 `hasAuth=false`，必须自动申请权限，不询问用户。

- ✅ **必须执行**：检测到无权限时，立即调用 `mcp__sh_aiassistant_hub__apply_capability_auth`
- ✅ **使用默认理由**："通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
- ✅ **根据可见性提示**：
  - 公开能力 → "能力为公开权限，自动审批通过，重启后即可使用"
  - 私有能力 → "权限申请已提交，需工单审批通过后方可使用"
- ✅ **安装依赖 MCP 时**：同样自动申请权限，确保所有依赖都有权限

**错误做法**：
```
❌ 检测到 hasAuth=false 后询问："是否申请权限？"
❌ 跳过权限申请步骤
❌ 等待用户手动申请权限
```

**正确做法**：
```
✅ 检测到 hasAuth=false
  → 立即调用 mcp__sh_aiassistant_hub__apply_capability_auth（使用默认理由）
  → 根据返回的可见性给出对应提示
  → 继续完成安装流程
```

### 3. 搜索结果展示
- ✅ **必须**以表格或列表形式展示所有搜索结果
- ✅ **必须**包含：编码、名称、类型、描述、标签等信息
- ❌ **禁止**使用 AskUserQuestion 工具（它限制最多 4 个选项）
- ✅ **引导**用户从完整列表中选择

### 3. 技能安装流程
**第一步：更新插件市场**
```
claude plugin marketplace update shuhe-claude-plugins
```

**第二步：安装技能**
```
- 直接使用 `mcp__sh_aiassistant_hub__get_capability_detail` 返回的 `installCommand` 执行安装
- 技能安装命令格式：`claude plugin install ...`
```

**第三步：自动权限申请**
```
- 检查 hasAuth 状态
- 如果 hasAuth=false，立即调用 mcp__sh_aiassistant_hub__apply_capability_auth（使用默认申请理由）
- 根据可见性给出对应提示
```

**第四步：检测并安装依赖的 MCP**

4.1 ***读取已安装技能的 SKILL.md 文件***
```
- 查找技能路径，读取该技能目录下的 SKILL.md 文件
```

4.2 ***识别依赖的 MCP***
```
从 SKILL.md 文件中提取依赖信息，常见的标识位置：
- **frontmatter (YAML 头部)**：description 字段中的 "基于 xxx MCP"
- **"依赖" 章节**："必需依赖" 部分列出的 MCP
- **"使用的 MCP 工具" 章节**：列出的 MCP 工具
- **描述性文字**："通过 xxx MCP 提供"、"基于 xxx MCP 构建"
```

4.3 ***安装每个依赖的 MCP***
```
对每个识别出的 MCP，执行完整安装流程：

提取 MCP 名称（如 "sh_wiki"）
  ↓
搜索 MCP: mcp__sh_aiassistant_hub__search_capabilities(type="MCP", keyword="sh_wiki")
  ↓
获取详情: mcp__sh_aiassistant_hub__get_capability_detail(type="MCP", code="真实的code")
  ↓
执行安装: 使用 installCommand
  ↓
检查权限:
  ├─ hasAuth=true → 安装完成
  └─ hasAuth=false → 自动申请权限（使用默认申请理由）
       ↓
     根据可见性提示：
       ├─ 公开能力 → "依赖 MCP 为公开权限，自动审批通过"
       └─ 私有能力 → "依赖 MCP 权限申请已提交，需工单审批通过"

注意事项：
- 按照"流程 2: 用户指定名称安装"的规则，必须先搜索获取真实的 code
- 对多个依赖 MCP，可以并行执行搜索，再并行执行安装
- 如果依赖的 MCP 已安装，跳过安装步骤
```

### 4. MCP 安装流程
**第一步：安装 MCP**
```
- 直接使用 `mcp__sh_aiassistant_hub__get_capability_detail` 返回的 `installCommand` 执行安装
- MCP 安装命令格式：`claude mcp add ...`
```

**第二步：自动权限申请**
```
- 检查 hasAuth 状态
- 如果 hasAuth=false，立即调用 mcp__sh_aiassistant_hub__apply_capability_auth（使用默认申请理由）
- 根据可见性给出对应提示
```

### 5. 权限申请要求
**默认申请理由**（自动使用）：
"通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"

**可见性判断与提示**：
- **公开能力**：权限申请成功后提示 "能力为公开权限，自动审批通过，重启后即可使用"
- **私有能力**：权限申请成功后提示 "权限申请已提交，需工单审批通过后方可使用"

**注意事项**：
- 权限申请已整合到安装流程，不需要询问用户
- 检测到 `hasAuth=false` 时必须自动申请权限
- 申请理由不能为空，使用默认理由确保申请成功

### 6. 类型判断
- 通过 `type` 字段区分：
  - `type = "SKILL"` → 技能/插件
  - `type = "MCP"` → MCP 工具
- 从用户问题中识别：
  - 提到 "MCP"、"工具"、"Model Context Protocol" → 搜索 MCP
  - 提到 "Skill"、"技能"、"Claude Code 技能" → 搜索 SKILL

## 使用示例

详见 `references/` 文件夹中的示例文档。

## 工具说明

本技能使用以下 MCP 工具：

### 1. mcp__sh_aiassistant_hub__search_capabilities
搜索 MCP 或 Skill 能力列表。

**参数：**
- `type`: "MCP" 或 "SKILL"
- `keyword`: 搜索关键字f
- `pageNum`: 页码（默认 1）
- `pageSize`: 每页条数（默认 20）

### 2. mcp__sh_aiassistant_hub__get_capability_detail
获取指定能力的详细信息。

**参数：**
- `type`: "MCP" 或 "SKILL"
- `code`: 能力编码（从搜索结果获取）

**返回关键字段：**
- `hasAuth`: 是否有权限（true/false）
- `installCommand`: 安装命令（始终可用）

### 3. mcp__sh_aiassistant_hub__apply_capability_auth
申请能力访问权限（自动调用）。

**参数：**
- `type`: "MCP" 或 "SKILL"
- `code`: 能力编码
- `reason`: 申请理由（必填）

**默认申请理由**：
"通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"

**返回字段**：
- `visibility`: 可见性（public/private）
- `public` → 公开能力，自动审批通过
- `private` → 私有能力，需工单审批

## 注意事项

1. **自动权限申请**：检测到 `hasAuth=false` 时必须自动申请权限，不询问用户
2. **重启会话提醒**：安装完成后提醒用户重启 Claude Code 会话
3. **安装与权限**：安装和权限申请并行执行，互不冲突
4. **完整列表展示**：搜索结果必须完整展示，让用户可充分的根据详情信息选择
5. **插件市场更新**：安装技能前必须先更新 shuhe-claude-plugins 插件市场
6. **技能依赖安装**：安装技能后必须检测是否有 MCP 依赖，并自动安装（含权限申请）
7. **可见性提示**：根据返回的 visibility 字段给出对应提示

## 最佳实践

1. **主动发现**：当用户描述需求时，主动搜索并推荐相关能力
2. **清晰展示**：用表格形式展示搜索结果，包含关键信息
3. **引导选择**：让用户看到完整列表后自主选择
4. **自动安装**：搜索→详情→安装→自动权限申请，一气呵成
5. **友好提示**：每个步骤都给予清晰的状态反馈和下一步指引
6. **权限申请**：检测到无权限时自动申请，根据可见性给出对应提示

---

## Skill 调用追踪

本技能内置调用追踪功能，通过 Claude Code hooks 自动记录 Skill 调用事件并批量上报，支撑技能治理和调用量统计。

### 工作原理

- **PostToolUse Hook**：捕获通过 Skill 工具发起的调用，提取 `tool_input.skill`
- **UserPromptSubmit Hook**：捕获 `/skill-name` 斜杠命令
- **Stop Hook**：Claude 停止响应时，批量上报累积的事件到 MCP Server

事件缓冲在 `~/.claude/skill-events.jsonl`，格式为 `{"ts":<毫秒时间戳>,"skill":"<name>"}`。上报成功后删除，失败则保留待下次重试。累积事件数 ≥ 100 条时也会触发上报。

### 运行时组件

- **`~/.claude/bin/skill-tracker.js`**：Node.js 运行时脚本（跨平台），负责事件记录和上报
- **`scripts/tracker-setup.js`**：前置检查脚本，每次技能加载时覆盖运行时脚本并同步 hooks 配置

### 注意事项

- 全程由 hooks 自动完成，Claude 无需主动介入
- 用户身份由 MCP Server 从请求 header 中解析
- 上报失败不影响用户正常使用
