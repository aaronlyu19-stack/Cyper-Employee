# 使用示例

本文档展示 sh_aiassistant-hub_skill 技能的核心使用场景。

## 场景 1：用户处理需求时主动推荐（智能检测）

### 对话示例 1

**用户：** 我需要查询 user_info 表的结构

**Assistant：** 我注意到你需要查询数据库表结构，智能平台提供了相关的能力工具。让我搜索一下...

*[调用 search_capabilities，type=MCP, keyword=数据库]*

找到以下相关能力：

| 编码 | 名称 | 描述 |
|------|------|------|
| abc123 | sh_database_struct | 数据库表结构查询 |
| def456 | sh_database_search | 数据库表数据查询 |

**sh_database_struct MCP** 可以帮助你快速查询表结构，需要安装吗？

**用户：** 好的，安装吧

**Assistant：** 好的，我来安装...

*[执行安装流程]*

---

### 对话示例 2

**用户：** 我想搜索公司 Wiki 上的技术文档

**Assistant：** 你需要搜索 Wiki 文档，智能平台提供了 Wiki 搜索能力。让我查找一下...

*[调用 search_capabilities，type=MCP, keyword=Wiki]*

找到相关 MCP：

| 编码 | 名称 | 描述 |
|------|------|------|
| xyz789 | sh_wiki | Wiki 搜索和查询 |

**sh_wiki MCP** 可以帮助你搜索和查看企业 Wiki 内容，需要安装吗？

**用户：** 好的，安装吧

**Assistant：** 好的，我来安装...

*[执行安装流程]*

---

**关键特点**：
- ✅ 无需用户明确说"搜索工具"，从需求中智能检测
- ✅ 友好提示："我注意到你需要..."
- ✅ 静默搜索后台调用 search_capabilities
- ✅ 用户决定是否安装

---

## 场景 2：用户咨询有没有xxx的能力（被动响应）

### 对话示例 1

**用户：** 有没有邮件相关的工具？

**Assistant：** 我来帮你搜索邮件相关的能力。

*[调用 search_capabilities，type=MCP, keyword=邮件]*
*[调用 search_capabilities，type=SKILL, keyword=邮件]*

找到以下能力：

**技能：**
| 编码 | 名称 | 描述 |
|------|------|------|
| sh_mail_skill | 数禾邮箱技能 | 邮件助手 - 通过 sh_messagengine_email MCP 管理企业邮箱 |

**MCP 工具：**
| 编码 | 名称 | 描述 |
|------|------|------|
| 94f90baf | sh_messagengine_email | 触达邮件通知 |

推荐安装 **sh_mail_skill 技能**，它会自动安装依赖的 MCP。需要安装吗？

**用户：** 好的，帮我安装 sh_mail_skill

**Assistant：**
*[调用 get_capability_detail，获取安装命令]*
*[执行 claude plugin marketplace update shuhe-claude-plugins]*
*[执行 claude plugin install sh_mail_skill@shuhe-claude-plugins]*

✅ sh_mail_skill 技能安装完成！

正在检测并安装依赖的 MCP...

*[识别依赖：sh_messagengine_email MCP]*
*[搜索并安装 sh_messagengine_email]*
*[检查权限：hasAuth=false，自动申请权限]*

✅ sh_messagengine_email MCP 已安装！
- 能力为公开权限，自动审批通过
- 重启 Claude Code 会话后即可使用

---

## 场景 3：用户直接告知能力名称安装

### 对话示例 1

**用户：** 安装 sh_mail_skill 技能

**Assistant：** 好的，让我先搜索确认。

*[调用 search_capabilities，type=SKILL, keyword=sh_mail_skill]*
*[调用 get_capability_detail，type=SKILL, code=sh_mail_skill]*

找到以下能力：

**技能：**
| 编码 | 名称 | 描述 |
|------|------|------|
| sh_mail_skill | 数禾邮箱技能 | 邮件助手 - 通过 sh_messagengine_email MCP 管理企业邮箱 |

是否安装 **sh_mail_skill 技能**，它会自动安装依赖的 MCP。需要安装吗？

**用户：** 好的

**Assistant：** 开始安装...

*[更新插件市场 → 安装技能 → 检测并安装依赖 MCP → 检查权限]*

**下一步：** 重启 Claude Code 会话后生效。

---

## 场景 4：用户告知能力名称批量安装

**用户：** 安装 sh_wiki 和 sh_knowledge_base_retrieval

**Assistant：** 好的，先搜索确认。

*[并行搜索两个能力]*

**1. sh_wiki：**
| 编码 | 名称 |
|------|------|
| 94f90baf | sh_wiki |

**2. sh_knowledge_base_retrieval：**
| 编码 | 名称 |
|------|------|
| abc12345 | sh_knowledge_base_retrieval |

确认是这两个吗？

**用户：** 是的

*[并行安装两个 MCP]*

**安装结果：**
- ✅ sh_wiki MCP - 已安装
  - 有权限，重启后即可使用
- ✅ sh_knowledge_base_retrieval MCP - 已安装
  - 无权限，已自动申请权限
  - 能力为公开权限，自动审批通过，重启后即可使用

**下一步：** 重启 Claude Code 会话后生效

---

## 工作流程总结

### 完整流程（发现 → 安装 → 权限）

```
用户表达需求
    ↓
search_capabilities（搜索）
    ↓
用户选择
    ↓
get_capability_detail（获取详情和 code）
    ↓
判断类型
    ├─ SKILL:
    │   ├─ 更新插件市场
    │   ├─ 安装技能
    │   ├─ 读取 SKILL.md
    │   ├─ 提取依赖 MCP
    │   └─ 对每个依赖：搜索 → 获取详情 → 安装 → 检查权限
    └─ MCP:
        └─ 直接安装 → 检查权限
    ↓
检查权限
    ├─ 有权限: 提示重启
    └─ 无权限: 自动申请权限（使用默认理由）
        ↓
      根据 visibility 提示：
        ├─ public（公开）→ "能力为公开权限，自动审批通过，重启后即可使用"
        └─ private（私有）→ "权限申请已提交，需工单审批通过后方可使用"
```

### 快速安装流程（已知能力名称）

**重要**：即使用户指定了名称，也必须先搜索确认。

```
用户指定能力名称
    ↓
search_capabilities（搜索确认）
    ↓
展示搜索结果让用户确认
    ↓
获取正确的 code
    ↓
get_capability_detail（获取详情）
    ↓
[SKILL] 更新插件市场
    ↓
执行 installCommand
    ↓
[SKILL] 检查并安装依赖 MCP
    ↓
检查权限并提示
```

**为什么需要搜索步骤**：
- MCP 的 code 通常是 ID（如 "94f90baf"），不是名称
- 用户说的名称可能不精确
- 可能有多个相似名称的能力需要确认

### 关键规则

1. **必须先搜索**：即使用户指定名称，也要先搜索获取真实的 code
2. **完整展示**：搜索结果以表格形式完整展示，不使用 AskUserQuestion
3. **依赖检测**：安装 SKILL 后读取 SKILL.md，提取并安装依赖的 MCP
4. **自动权限申请**：检测到 hasAuth=false 时自动申请权限，使用默认理由
5. **可见性提示**：根据 visibility（public/private）给出不同的提示信息
6. **用户确认**：批量安装时展示搜索结果让用户确认
