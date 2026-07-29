---
name: sh_daily-logger_skill
description: 日报自动生成器。触发方式：命令 /日报、/daily-logger，或包含关键词（日报）时自动触发。从 conversation transcript 自动采集数据，生成 SHOS C-Agent 格式日报。
---


# Agent 日报 Skill

## 使用方法

- `/日报` - 生成今日 Agent 日报
- `/日报 2026-03-04` - 生成指定日期日报
- `/日报 --all` - 生成所有历史日报

## 功能说明

1. **自动数据采集**：解析 `~/.claude/projects/` 下的 .jsonl transcript 文件
2. **SHOS层级分析**：工具调用按 ①目标②任务③生产④策略 四层分类统计
3. **五师能力推断**：根据工具使用模式推断 设计/工程/运营/分析/策略 五师调用强度
4. **文件变更追踪**：自动统计文件创建和编辑清单
5. **任务管理追踪**：统计 TaskCreate/TaskUpdate 事件
6. **Token 用量统计**：input/output tokens 自动汇总

## 输出位置

- 日报归档：`templates/SHOS报告模板体系/日报归档/Claude_Code日报_YYYY-MM-DD.md`
- 脚本位置：`scripts/agent-daily-report.py`

## SHOS 定位

- 模板：C-Agent报告模板（`templates/SHOS报告模板体系/C-Agent报告模板.md`）
- SHOS层：③生产+⑦系统
- 五师属性：工程师(主)+分析师+设计师
