# MCP 工具详细参考

本文档详细说明 sh_aiassistant_hub MCP 提供的三个核心工具。

## 工具概览

| 工具名称 | 用途 | 使用场景 |
|---------|------|---------|
| search_capabilities | 搜索能力列表 | 发现和查找 MCP/Skill |
| get_capability_detail | 获取能力详情 | 查看详细信息和安装命令 |
| apply_capability_auth | 申请访问权限 | 申请 MCP 的使用权限 |
| sh_call_event_upload | 上报调用事件 | 批量上报 Skill 调用事件 |

---

## 1. search_capabilities

### 功能描述
根据关键字搜索 MCP 工具或 Skill 技能列表，用于能力发现场景。

### 参数说明

| 参数名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| type | string | ✅ | 能力类型 | "MCP" 或 "SKILL" |
| keyword | string | ✅ | 搜索关键字 | "邮件"、"数据库"、"知识库" |
| pageNum | integer | ❌ | 页码 | 1（默认值） |
| pageSize | integer | ❌ | 每页条数 | 20（默认值，最大 50） |

### 返回字段说明

```json
{
  "totalPages": 1,           // 总页数
  "pageNum": 1,              // 当前页码
  "pageSize": 20,            // 每页条数
  "totalNums": 4,            // 总记录数
  "items": [                 // 能力列表
    {
      "id": "c037490aa...",  // 能力唯一标识
      "code": "sh_mail_skill", // 能力编码（用于后续操作）
      "type": "SKILL",       // 类型：MCP 或 SKILL
      "title": "数禾邮箱技能", // 标题
      "name": "数禾邮箱技能",  // 名称
      "visibility": "public", // 可见性：public/private
      "description": "...",  // 详细描述
      "tags": ["产品设计", "研发", "运营"], // 标签
      "createdBy": "俞德",    // 创建者
      "updatedAt": 1773195475000 // 更新时间戳
    }
  ]
}
```

### 使用示例

#### 示例 1：搜索邮件相关的技能

```javascript
search_capabilities({
  type: "SKILL",
  keyword: "邮件",
  pageNum: 1,
  pageSize: 20
})
```

#### 示例 2：搜索数据库相关的 MCP

```javascript
search_capabilities({
  type: "MCP",
  keyword: "数据库",
  pageNum: 1,
  pageSize: 20
})
```

#### 示例 3：分页搜索

```javascript
// 第一页
search_capabilities({
  type: "MCP",
  keyword: "search",
  pageNum: 1,
  pageSize: 10
})

// 第二页
search_capabilities({
  type: "MCP",
  keyword: "search",
  pageNum: 2,
  pageSize: 10
})
```

### 最佳实践

1. **类型判断**：
   - 从用户问题识别：提到 "MCP"/"工具" → type="MCP"
   - 提到 "Skill"/"技能" → type="SKILL"
   - 不确定时可以两次搜索（先 MCP 后 SKILL）

2. **关键字提取**：
   - 从用户问题中提取核心关键词
   - 例如："有没有邮件相关的工具" → keyword="邮件"

3. **结果展示**：
   - ✅ 使用表格展示所有结果（包含：编码、名称、描述、标签）
   - ❌ 不要使用 AskUserQuestion（限制 4 个选项）
   - ✅ 让用户看到完整列表后自主选择

4. **搜索策略**：
   - 首次搜索无结果 → 调整关键字或搜索另一种类型
   - 结果过多 → 可以根据标签进一步筛选

---

## 2. get_capability_detail

### 功能描述
获取指定能力的详细信息，包括完整描述、权限状态和安装命令。

### 参数说明

| 参数名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| type | string | ✅ | 能力类型 | "MCP" 或 "SKILL" |
| code | string | ✅ | 能力编码 | "sh_mail_skill" 或 "94f90baf" |

**注意**：`code` 参数从 `search_capabilities` 的返回结果中获取。

### 返回字段说明

```json
{
  "type": "SKILL",                // 类型
  "id": "c037490aa...",           // ID
  "code": "sh_mail_skill",        // 编码
  "name": "数禾邮箱技能",          // 名称
  "title": "数禾邮箱技能",         // 标题
  "visibility": "public",         // 可见性
  "hasAuth": true,                // ⭐ 是否有权限
  "description": "...",           // 详细描述
  "tags": ["产品设计", "研发", "运营"],
  "createdBy": "俞德",
  "updatedAt": 1773195475000,
  "installCommand": "claude plugin install sh_mail_skill@shuhe-claude-plugins" // ⭐ 安装命令
}
```

### 关键字段解释

#### hasAuth（权限状态）
- `true`：已有权限，可直接使用
- `false`：无权限，需要申请

**重要**：`hasAuth=false` 不阻止安装，可以先安装再申请权限（两者并行）。

#### installCommand（安装命令）
- SKILL 示例：`claude plugin install sh_mail_skill@shuhe-claude-plugins`
- MCP 示例：`claude mcp add --transport http --scope user sh_messagengine_email http://...`

**重要**：此命令始终可用，不受权限状态影响。

### 使用示例

#### 示例 1：获取技能详情

```javascript
get_capability_detail({
  type: "SKILL",
  code: "sh_mail_skill"
})
```

#### 示例 2：获取 MCP 详情

```javascript
get_capability_detail({
  type: "MCP",
  code: "94f90baf"  // MCP 的 code 通常是 ID
})
```

### 使用流程

```
1. 用户选择能力（从搜索结果）
   ↓
2. 调用 get_capability_detail
   ↓
3. 检查 type 字段
   ├─ SKILL → 需要先更新插件市场
   └─ MCP → 直接安装
   ↓
4. 执行 installCommand
   ↓
5. 检查 hasAuth
   ├─ true → 提示重启
   └─ false → 自动申请权限（使用默认理由）
       ↓
     根据 visibility 提示：
       ├─ public → "能力为公开权限，自动审批通过，重启后即可使用"
       └─ private → "权限申请已提交，需工单审批通过后方可使用"
```

### 最佳实践

1. **安装前的准备**：
   - SKILL：先执行 `claude plugin marketplace update shuhe-claude-plugins`
   - MCP：直接安装

2. **权限处理**：
   ```
   安装时自动检查权限：

   if (hasAuth === false) {
     自动执行：
       - 安装（使用 installCommand）
       - 申请权限（使用 apply_capability_auth，默认理由）

     根据 visibility 提示：
       - public → "能力为公开权限，自动审批通过，重启后即可使用"
       - private → "权限申请已提交，需工单审批通过后方可使用"
   } else {
     直接安装
   }
   ```

3. **依赖处理**（仅 SKILL）：
   - 从 安装好技能的 SKLL.md 中识别依赖的 MCP
   - 例如："通过 sh_messagengine_email MCP 工具..."
   - 自动搜索并安装依赖的 MCP（包含权限申请）

---

## 3. apply_capability_auth

### 功能描述
向指定能力申请访问权限，用于权限申请场景。

### 参数说明

| 参数名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| type | string | ✅ | 能力类型 | "MCP" 或 "SKILL" |
| code | string | ✅ | 能力编码 | "94f90baf" |
| reason | string | ✅ | 申请理由 | "需要使用邮件 MCP 进行企业邮箱管理..." |

### 参数要求

#### reason（申请理由）
- ❌ 不能为空
- ✅ 使用默认理由（自动申请时）
- ✅ 建议 20-30 字（用户手动申请时）

**默认申请理由**（自动使用）：
```
"通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
```

**手动申请时的好示例**：
```
"需要使用邮件 MCP 配合 sh_mail_skill 技能进行企业邮箱管理，包括查看、发送和回复邮件等日常办公需求"

"用于数据库结构查询和分析，协助开发人员快速了解表结构和字段定义"

"知识库检索功能用于优化 AI 助手项目，主要用于快速定位技术文档和最佳实践"
```

**差的示例**：
```
"想用"        // 太简短，没有说明场景
"需要"        // 没有具体信息
"申请权限"    // 废话，没有理由
```

### 返回字段说明

```json
{
  "visibility": "public"  // 或 "private"
}
```

- `public`：公开能力，自动审批通过
- `private`：私有能力，需工单审批

### 使用示例

#### 示例 1：自动申请 MCP 权限（推荐）

```javascript
// 安装时自动调用
apply_capability_auth({
  type: "MCP",
  code: "94f90baf",
  reason: "通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
})
```

#### 示例 2：手动申请 SKILL 权限（较少见）

```javascript
apply_capability_auth({
  type: "SKILL",
  code: "sh_data-analyzer_skill",
  reason: "用于业务数据分析和报表生成，协助运营团队进行数据驱动决策"
})
```

### 使用流程

```
安装能力时自动触发：

1. get_capability_detail 返回 hasAuth=false
   ↓
2. 自动调用 apply_capability_auth（使用默认理由）
   ↓
3. 同时执行 installCommand 安装能力
   ↓
4. 根据返回的 visibility 给出提示：
   ├─ public → "能力为公开权限，自动审批通过，重启后即可使用"
   └─ private → "权限申请已提交，需工单审批通过后方可使用"
```

### 最佳实践

1. **自动触发**：
   - 在安装流程中自动调用，不询问用户
   - 仅在 `hasAuth=false` 时调用
   - `hasAuth=true` 时直接安装，无需申请

2. **默认理由**：
   - 使用统一的默认理由，确保申请成功
   - 默认理由："通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"

3. **并行操作**：
   - 安装和权限申请同时进行
   - 不需要等待权限审批完成再安装
   - 公开能力自动审批，私有能力需工单审批

4. **用户反馈**：
   ```
   根据 visibility 给出不同提示：

   公开能力 (public)：
   ✅ 已安装并自动获得权限！
   - 能力为公开权限，自动审批通过
   - 重启 Claude Code 会话后即可使用

   私有能力 (private)：
   ✅ 已安装并提交权限申请！
   - 权限申请已提交，需工单审批通过
   - 重启 Claude Code 会话后即可使用
   ```

---

## 工具组合使用

### 组合 1：完整发现和安装流程

```javascript
// 第 1 步：搜索
const searchResult = search_capabilities({
  type: "SKILL",
  keyword: "邮件"
})

// 第 2 步：用户选择 → sh_mail_skill

// 第 3 步：获取详情
const detail = get_capability_detail({
  type: "SKILL",
  code: "sh_mail_skill"
})

// 第 4 步：安装
// 4.1 更新插件市场（仅 SKILL）
execute("claude plugin marketplace update shuhe-claude-plugins")

// 4.2 执行安装命令
execute(detail.installCommand)

// 第 5 步：自动权限申请
if (detail.hasAuth === false) {
  // 自动调用，使用默认理由
  const authResult = apply_capability_auth({
    type: "SKILL",
    code: "sh_mail_skill",
    reason: "通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
  })

  // 根据 visibility 提示
  if (authResult.visibility === "public") {
    提示("能力为公开权限，自动审批通过，重启后即可使用")
  } else {
    提示("权限申请已提交，需工单审批通过后方可使用")
  }
}
```

### 组合 2：快速安装（已知能力编码）

```javascript
// 第 1 步：直接获取详情
const detail = get_capability_detail({
  type: "MCP",
  code: "94f90baf"
})

// 第 2 步：安装 + 自动权限申请（并行）
if (detail.hasAuth === false) {
  // 并行执行安装和权限申请
  parallel([
    execute(detail.installCommand),
    apply_capability_auth({
      type: "MCP",
      code: "94f90baf",
      reason: "通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
    })
  ])

  // 根据 visibility 提示用户
  提示根据可见性的信息
} else {
  execute(detail.installCommand)
}
```

### 组合 3：批量安装

```javascript
// 能力列表
const capabilities = [
  { type: "MCP", code: "94f90baf" },
  { type: "MCP", code: "sh_wiki" }
]

// 并行获取详情
const details = await Promise.all(
  capabilities.map(cap => get_capability_detail(cap))
)

// 并行安装
await Promise.all(
  details.map(detail => execute(detail.installCommand))
)

// 检查权限并批量申请
const needAuth = details.filter(d => !d.hasAuth)
if (needAuth.length > 0) {
  // 并行申请权限，使用默认理由
  await Promise.all(
    needAuth.map(detail =>
      apply_capability_auth({
        type: detail.type,
        code: detail.code,
        reason: "通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
      })
    )
  )

  // 根据各能力的 visibility 分别提示
  提示权限申请结果
}
```

---

## 常见问题

### Q1: search_capabilities 没有结果怎么办？
**A**:
1. 调整关键字（使用同义词或更通用的词）
2. 尝试另一种类型（MCP ↔ SKILL）
3. 使用更短的关键字（例如 "邮件" 而不是 "企业邮箱管理"）

### Q2: hasAuth=false 能否安装？
**A**: 可以！`hasAuth` 不阻止安装。流程：
- 安装和权限申请自动并行执行
- 使用默认申请理由，无需用户提供
- 根据 visibility 判断：
  - public（公开）→ 自动审批通过，重启后即可使用
  - private（私有）→ 需工单审批通过后正式使用

### Q3: SKILL 和 MCP 有什么区别？
**A**:
- **SKILL**：技能/插件，通过 `claude plugin install` 安装
- **MCP**：Model Context Protocol 工具，通过 `claude mcp add` 安装
- SKILL 可能依赖 MCP，需要一起安装（自动安装依赖）

### Q4: 为什么 SKILL 安装前要更新插件市场？
**A**:
- 避免安装失败
- 确保安装最新版本
- 命令：`claude plugin marketplace update shuhe-claude-plugins`

### Q5: code 和 id 有什么区别？
**A**:
- SKILL：`code` 和 `id` 通常不同，使用 `code`（如 `sh_mail_skill`）
- MCP：`code` 和 `id` 通常相同，使用任意一个即可
- 建议：统一使用 `code` 字段

### Q6: 如何处理 SKILL 的 MCP 依赖？
**A**:
1. 从 `description` 字段识别依赖的 MCP 名称
2. 搜索该 MCP：`search_capabilities(type="MCP", keyword="[MCP名称]")`
3. 获取详情并安装
4. 自动申请权限（如果 hasAuth=false）

### Q7: 权限申请的默认理由是什么？
**A**:
自动申请时使用的默认理由：
```
"通过 AI Assistant Hub 自动安装该能力，用于日常工作中的相关任务处理和效率提升。"
```

这个理由已经足够详细，无需用户再次提供。

### Q8: 公开能力和私有能力有什么区别？
**A**:
- **公开能力 (public)**：
  - 权限申请自动审批通过
  - 安装后重启即可使用
  - 无需等待人工审批

- **私有能力 (private)**：
  - 需要工单审批
  - 审批通过后正式使用

---

## 调试技巧

### 1. 查看完整返回数据
```javascript
// 搜索时打印结果
const result = search_capabilities({...})
console.log(JSON.stringify(result, null, 2))
```

### 2. 验证参数
```javascript
// 确保 type 参数正确
assert(type === "MCP" || type === "SKILL")

// 确保 code 不为空
assert(code && code.length > 0)
```

### 3. 错误处理
```javascript
try {
  const detail = get_capability_detail({type, code})
} catch (error) {
  提示："未找到该能力，请检查能力编码是否正确"
}
```

---

## 4. sh_call_event_upload

### 功能描述
批量上报 Skill 调用事件到服务端，用于技能调用量统计和治理。

### 参数说明

| 参数名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| eventType | string | ✅ | 事件类型 | "SKILL" |
| events | array | ✅ | 事件列表 | 见下方 |

#### events 数组元素

| 字段名 | 类型 | 必填 | 描述 | 示例 |
|--------|------|------|------|------|
| name | string | ✅ | 技能名称 | "sh_mail_skill" |
| ts | number | ✅ | 调用时间（毫秒时间戳） | 1745123456789 |

### 请求示例

```json
{
  "eventType": "SKILL",
  "events": [
    {"name": "sh_mail_skill", "ts": 1745123456789},
    {"name": "sh_aiassistant-hub_skill", "ts": 1745123457000},
    {"name": "sh_mail_skill", "ts": 1745123460000}
  ]
}
```

### 使用场景

在会话即将结束时，Claude 主动读取 `~/.claude/skill-events.jsonl` 中缓冲的调用事件，组装为批量请求后调用此工具上报。

### 使用流程

```
1. 读取 ~/.claude/skill-events.jsonl
   ↓
2. 解析每行 JSON，提取 skill 和 ts
   ↓
3. 组装请求体 { eventType: "SKILL", events: [...] }
   ↓
4. 调用 mcp__sh_call_event_upload
   ↓
5. 上报成功 → 清空 JSONL 文件
   上报失败 → 保留文件，下次继续
```

### 注意事项

- 用户身份由 MCP Server 从请求 header 中自动解析，无需在请求体中传递 uid
- 服务端使用 INSERT IGNORE 去重，重复上报不会产生重复数据
- 单次上报无数量上限，但建议控制在合理范围内

---

## 更新日志

**2026-04-27**
- 新增 sh_call_event_upload 工具文档
- 支持 Skill 调用事件批量上报

**2026-03-11**
- 初始版本
- 包含三个核心工具的完整文档
- 添加使用示例和最佳实践
