# 学习日志

在协作中捕捉的纠正、洞见和知识缺口。启动重要任务前回顾此文件。

**Categories**: correction | insight | knowledge_gap | best_practice
**Areas**: repayment | account | payment | customer | cross-system | tools | process
**Statuses**: pending | in_progress | resolved | wont_fix | promoted | promoted_to_skill

## 状态定义

| Status | 含义 |
|--------|------|
| `pending` | 待处理 |
| `in_progress` | 正在处理中 |
| `resolved` | 问题已修复或知识已更新 |
| `wont_fix` | 决定不处理（Resolution 中说明原因） |
| `promoted` | 已提升到 SOUL.md / USER_CONFIG.md / memory/* |
| `promoted_to_skill` | 已抽取为可复用技能 |

## 提升目标

本技能的学习提升到数账的记忆结构，而非通用的 CLAUDE.md：

| 学习类型 | 提升到 |
|---------|-------|
| 行为准则 | `SOUL.md` |
| 对人的认知 | `USER_CONFIG.md` 对应档案 |
| 系统调用关系 | `memory/systems/<服务>.md` |
| 业务规则 | `memory/decisions/` |
| 方法论 | `memory/lessons/` |
| 项目进展 | `memory/projects/` |

## 技能抽取字段

当学习被抽取为技能时，加这些字段：

```markdown
**Status**: promoted_to_skill
**Skill-Path**: skills/skill-name
```

---

## Wiki 发布（2026-06-12）

**Status**: resolved | **Category**: tools | **Area**: cross-system

**教训：** 发布 PRD 到 wiki.caijj.net 走错多个路径。

**正确流程：** 已安装 `skills/wiki-publisher/` 技能。
1. Token：`~/.claude/.confluence_token`（已有，不需要重取）
2. 父页面：URL 中提取 `pageId`
3. 查父页面：`curl -s -H "Authorization: Bearer $TOKEN" "https://wiki.caijj.net/rest/api/content/$PAGE_ID?expand=space"` → 拿 `space.key`
4. 转换 MD：`python3 scripts/md2confluence.py --input $FILE --output /tmp/out.html`
5. 创建页面：POST body `{"type":"page","title":"...","space":{"key":"..."},"ancestors":[{"id":$PARENT}],"body":{"storage":{"value":"...","representation":"storage"}}}`

**禁止重试的错误路径：** web_fetch（SSRF blocked） / 浏览器 SSO（需钉钉扫码） / npm install membrane（网络超时） / ClawHub 搜 wiki-publisher（本地已有）

---
