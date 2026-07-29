#!/usr/bin/env python3
"""
Claude Code Agent 日报自动生成器
基于 SHOS C-Agent 报告模板，从 conversation transcript 自动采集数据并生成日报。

用法:
  python3 ~/scripts/agent-daily-report.py                # 生成今日日报
  python3 ~/scripts/agent-daily-report.py 2026-03-04      # 生成指定日期日报
  python3 ~/scripts/agent-daily-report.py --all           # 生成所有日期日报
"""

import json
import sys
import os
from datetime import datetime, timezone, timedelta
from collections import defaultdict
from pathlib import Path

CST = timezone(timedelta(hours=8))
TRANSCRIPT_DIR = Path.home() / ".claude" / "projects" / "-Users-freetiger"
OUTPUT_DIR = Path.home() / "Documents" / "SHOS报告模板体系" / "日报归档"

# Tool categories for SHOS layer mapping
TOOL_CATEGORIES = {
    # ③ Production layer
    "Read": ("③生产", "文件读取"),
    "Edit": ("③生产", "文件编辑"),
    "Write": ("③生产", "文件创建"),
    "Bash": ("③生产", "命令执行"),
    "Grep": ("③生产", "内容搜索"),
    "Glob": ("③生产", "文件搜索"),
    "NotebookEdit": ("③生产", "Notebook编辑"),
    "Task": ("③生产", "子Agent调度"),
    "TaskOutput": ("③生产", "子Agent结果"),
    # ④ Strategy layer - knowledge & data
    "mcp__sh_knowledge_base_retrieval__search_knowledge_base": ("④策略-知识", "知识库检索"),
    "mcp__sh_knowledge_base_retrieval__query_knowledge_bases": ("④策略-知识", "��识库查询"),
    "mcp__sh_knowledge_base_retrieval__list_knowledge_bases": ("④策略-知识", "知识库列表"),
    "mcp__sh_dp_mcp__query_metric_data": ("④策略-数据", "指标查询"),
    "mcp__sh_dp_mcp__get_metric_meta": ("④策略-数据", "指标元数据"),
    "mcp__sh_dp_mcp__question_ask": ("④策略-数据", "自然语言查询"),
    "mcp__sh_dp_mcp__get_dp_table_meta": ("④策略-数据", "表元数据"),
    "mcp__sh_dp_mcp__get_dp_table_dic": ("④策略-数据", "表字典"),
    "mcp__sh_dp_mcp__submit_dp_query": ("④策略-数据", "SQL查询"),
    "mcp__sh_dp_mcp__get_dp_query_status": ("④策略-数据", "查询状态"),
    "mcp__sh_dp_mcp__get_dim_values": ("④策略-数据", "维度码值"),
    "mcp__sh_wiki__sh_wiki_search": ("④策略-知识", "Wiki搜索"),
    "mcp__sh_wiki__sh_wiki_detail": ("④策略-知识", "Wiki详情"),
    "mcp__sh_wiki__fetch_page": ("④策略-知识", "Wiki页面"),
    # ② Task layer
    "TaskCreate": ("②任务", "任务创建"),
    "TaskUpdate": ("②任务", "任务更新"),
    "TaskList": ("②任务", "任务列表"),
    "TaskGet": ("②任务", "任务详情"),
    "TaskStop": ("②任务", "任务终止"),
    # ① Goal layer
    "AskUserQuestion": ("①目标", "用户确认"),
    "EnterPlanMode": ("①目标", "进入规划"),
    "ExitPlanMode": ("①目标", "退出规划"),
    "Skill": ("②任务", "技能调用"),
    # External
    "WebSearch": ("外部", "网页搜索"),
    "WebFetch": ("外部", "网页获取"),
}


def parse_transcript(filepath, target_date=None):
    """Parse a .jsonl transcript file and extract metrics for a given date."""
    data = defaultdict(lambda: {
        "user_msgs": [],
        "tool_calls": defaultdict(int),
        "task_events": [],
        "output_tokens": 0,
        "input_tokens": 0,
        "assistant_turns": 0,
        "first_ts": None,
        "last_ts": None,
        "files_created": [],
        "files_edited": [],
        "errors": [],
    })

    with open(filepath) as f:
        for line in f:
            try:
                obj = json.loads(line)
            except json.JSONDecodeError:
                continue

            ts = obj.get("timestamp")
            if not ts:
                continue

            dt = datetime.fromisoformat(ts.replace("Z", "+00:00")).astimezone(CST)
            date_str = dt.strftime("%Y-%m-%d")

            if target_date and date_str != target_date:
                continue

            d = data[date_str]

            if d["first_ts"] is None:
                d["first_ts"] = dt
            d["last_ts"] = dt

            msg_type = obj.get("type")

            if msg_type == "user":
                msg = obj.get("message", {})
                content = msg.get("content", "") if isinstance(msg, dict) else ""
                if isinstance(content, str) and len(content.strip()) > 5:
                    d["user_msgs"].append(content[:200])

            elif msg_type == "assistant":
                d["assistant_turns"] += 1
                msg = obj.get("message", {})
                usage = msg.get("usage", {})
                d["output_tokens"] += usage.get("output_tokens", 0)
                d["input_tokens"] += (
                    usage.get("input_tokens", 0)
                    + usage.get("cache_read_input_tokens", 0)
                    + usage.get("cache_creation_input_tokens", 0)
                )

                content = msg.get("content", [])
                if isinstance(content, list):
                    for block in content:
                        if not isinstance(block, dict):
                            continue
                        if block.get("type") == "tool_use":
                            name = block.get("name", "unknown")
                            d["tool_calls"][name] += 1
                            inp = block.get("input", {})

                            # Track file operations
                            if name == "Write":
                                fp = inp.get("file_path", "")
                                if fp:
                                    d["files_created"].append(fp)
                            elif name == "Edit":
                                fp = inp.get("file_path", "")
                                if fp:
                                    d["files_edited"].append(fp)

                            # Track task events
                            if name in ("TaskCreate", "TaskUpdate", "TaskList", "TaskGet"):
                                d["task_events"].append({
                                    "tool": name,
                                    "input": {k: v for k, v in inp.items() if k in ("taskId", "status", "subject", "activeForm")},
                                })

                        elif block.get("type") == "tool_result" and block.get("is_error"):
                            d["errors"].append(block.get("content", "")[:200])

    return data


def categorize_tools(tool_calls):
    """Categorize tool calls by SHOS layer."""
    layers = defaultdict(lambda: {"total": 0, "tools": defaultdict(int)})
    for name, count in tool_calls.items():
        cat = TOOL_CATEGORIES.get(name, ("未分类", name))
        layer = cat[0]
        label = cat[1]
        layers[layer]["total"] += count
        layers[layer]["tools"][label] += count
    return layers


def generate_report(date_str, metrics):
    """Generate a markdown daily report from metrics."""
    total_tools = sum(metrics["tool_calls"].values())
    layers = categorize_tools(metrics["tool_calls"])
    duration_h = (
        (metrics["last_ts"] - metrics["first_ts"]).total_seconds() / 3600
        if metrics["first_ts"] and metrics["last_ts"]
        else 0
    )
    time_range = (
        f'{metrics["first_ts"].strftime("%H:%M")}-{metrics["last_ts"].strftime("%H:%M")}'
        if metrics["first_ts"]
        else "N/A"
    )

    # Unique files
    files_created = sorted(set(metrics["files_created"]))
    files_edited = sorted(set(metrics["files_edited"]))

    # Task summary
    tasks_created = [e for e in metrics["task_events"] if e["tool"] == "TaskCreate"]
    tasks_completed = [e for e in metrics["task_events"] if e["tool"] == "TaskUpdate" and e["input"].get("status") == "completed"]

    # Infer task types from tool distribution
    task_type_map = {
        "方法论设计与分析": layers.get("①目标", {}).get("total", 0) + layers.get("④策略-知识", {}).get("total", 0),
        "文档架构与创建": layers.get("③生产", {}).get("tools", {}).get("文件创建", 0) + layers.get("③生产", {}).get("tools", {}).get("文件编辑", 0),
        "知识库检索": layers.get("④策略-知识", {}).get("total", 0),
        "数据查询分析": layers.get("④策略-数据", {}).get("total", 0),
        "任务管理": layers.get("②任务", {}).get("total", 0),
        "系统操作": layers.get("③生产", {}).get("tools", {}).get("命令执行", 0),
    }

    # Five-师 intensity estimation
    design_score = layers.get("①目标", {}).get("total", 0) * 2  # Plan work
    engineer_score = (
        layers.get("③生产", {}).get("tools", {}).get("文件创建", 0) * 3
        + layers.get("③生产", {}).get("tools", {}).get("文件编辑", 0) * 2
        + layers.get("③生产", {}).get("tools", {}).get("命令执行", 0) * 2
    )
    operator_score = layers.get("②任务", {}).get("total", 0) * 2
    analyst_score = (
        layers.get("④策略-知识", {}).get("total", 0) * 2
        + layers.get("④策略-数据", {}).get("total", 0) * 3
        + layers.get("③生产", {}).get("tools", {}).get("内容搜索", 0) * 2
    )
    strategist_score = layers.get("①目标", {}).get("total", 0)

    max_score = max(design_score, engineer_score, operator_score, analyst_score, strategist_score, 1)

    def bar(score):
        level = round(score / max_score * 3)
        return ["░", "█", "██", "███"][min(level, 3)]

    report = f"""# Claude Code ��报 | {date_str}

> 自动生成时间：{datetime.now(CST).strftime("%Y-%m-%d %H:%M:%S")} CST
> 数据来源：conversation transcript 自动解析
> 会话时段：{time_range}（{duration_h:.1f}h）

## ①目标层 — 今日任务

### 任务创建与完成
| 维度 | 数值 |
|------|------|
| 任务创建数 | {len(tasks_created)} |
| 任务完成数 | {len(tasks_completed)} |
| 用户交互轮次 | {len(metrics["user_msgs"])} |
| Assistant响应数 | {metrics["assistant_turns"]} |

### 任务清单
"""
    for t in tasks_created:
        report += f'| ✅ | {t["input"].get("subject", "N/A")} |\n'
    if not tasks_created:
        report += "| - | 无任务记录（可能在自由对话模式） |\n"

    report += f"""
## ③生产层 — 执行统计

### 总览
| 指标 | 数值 |
|------|------|
| 总工具调用 | {total_tools} |
| 文件创建数 | {len(files_created)} |
| 文件编辑数（去重） | {len(files_edited)} |
| Output tokens | {metrics["output_tokens"]:,} |
| Input tokens | {metrics["input_tokens"]:,} |
| 错误数 | {len(metrics["errors"])} |

### 工具调用分布（按SHOS层级）
| SHOS层 | 调用数 | 占比 | 明细 |
|--------|--------|------|------|
"""
    for layer_name in ["①目标", "②任务", "③生产", "④策略-知识", "④策略-数据", "外部", "未分类"]:
        layer = layers.get(layer_name)
        if layer and layer["total"] > 0:
            pct = layer["total"] / total_tools * 100 if total_tools else 0
            details = ", ".join(f'{k}({v})' for k, v in sorted(layer["tools"].items(), key=lambda x: -x[1]))
            report += f'| {layer_name} | {layer["total"]} | {pct:.0f}% | {details} |\n'

    report += f"""
### 文件创建清单
"""
    for fp in files_created:
        short = fp.replace(str(Path.home()), "~")
        report += f"- `{short}`\n"

    report += f"""
### 文件编辑清单（去重）
"""
    for fp in sorted(set(files_edited)):
        short = fp.replace(str(Path.home()), "~")
        report += f"- `{short}`\n"

    report += f"""
## ④策略层 — 能力评估

### 任务类型分布（推断）
| 类型 | 工具调用关联数 |
|------|-------------|
"""
    for ttype, count in sorted(task_type_map.items(), key=lambda x: -x[1]):
        if count > 0:
            report += f"| {ttype} | {count} |\n"

    report += f"""
## ⑤⑥ 五师能力调用强度（自动推断）

| 五师维度 | 强度 | 推断依据 |
|---------|------|---------|
| 设计师(Plan) | {bar(design_score)} | 规划/确认类工具 ({design_score}分) |
| 工程师(Do-工程) | {bar(engineer_score)} | 文件创建/编辑/命令 ({engineer_score}分) |
| 运营师(Do-运营) | {bar(operator_score)} | 任务管理工具 ({operator_score}分) |
| 分析师(Check) | {bar(analyst_score)} | 知识库/数据/搜索工具 ({analyst_score}分) |
| 策略师(Act) | {bar(strategist_score)} | 目标/规划类工具 ({strategist_score}分) |

## 用户交互摘要（前5条）

"""
    for i, msg in enumerate(metrics["user_msgs"][:5], 1):
        report += f"{i}. {msg[:120]}{'...' if len(msg)>120 else ''}\n"

    if metrics["errors"]:
        report += f"""
## 异常记录

| # | 错误描述 |
|---|---------|
"""
        for i, err in enumerate(metrics["errors"], 1):
            report += f"| {i} | {err[:150]} |\n"

    report += f"""
---
Agent: Claude Code | 五师属性: 工程师(主)+分析师+设计师 | SHOS主责层: ③生产+⑦系统
生成方式: 自动（agent-daily-report.py 从 transcript 解析）
"""
    return report


def main():
    target_date = None
    all_dates = False

    if len(sys.argv) > 1:
        if sys.argv[1] == "--all":
            all_dates = True
        else:
            target_date = sys.argv[1]
    else:
        target_date = datetime.now(CST).strftime("%Y-%m-%d")

    # Find all transcript files
    transcripts = sorted(TRANSCRIPT_DIR.glob("*.jsonl"), key=lambda p: p.stat().st_mtime, reverse=True)

    if not transcripts:
        print("No transcript files found.")
        return

    # Parse transcripts (most recent first, stop when we have enough data)
    all_data = {}
    for tf in transcripts:
        file_data = parse_transcript(str(tf), target_date if not all_dates else None)
        for date_str, metrics in file_data.items():
            if date_str not in all_data:
                all_data[date_str] = metrics
            else:
                # Merge metrics from multiple transcripts for the same date
                existing = all_data[date_str]
                existing["user_msgs"].extend(metrics["user_msgs"])
                for k, v in metrics["tool_calls"].items():
                    existing["tool_calls"][k] += v
                existing["task_events"].extend(metrics["task_events"])
                existing["output_tokens"] += metrics["output_tokens"]
                existing["input_tokens"] += metrics["input_tokens"]
                existing["assistant_turns"] += metrics["assistant_turns"]
                existing["files_created"].extend(metrics["files_created"])
                existing["files_edited"].extend(metrics["files_edited"])
                existing["errors"].extend(metrics["errors"])
                if metrics["first_ts"] and (existing["first_ts"] is None or metrics["first_ts"] < existing["first_ts"]):
                    existing["first_ts"] = metrics["first_ts"]
                if metrics["last_ts"] and (existing["last_ts"] is None or metrics["last_ts"] > existing["last_ts"]):
                    existing["last_ts"] = metrics["last_ts"]

    if not all_data:
        print(f"No data found for {target_date or 'any date'}.")
        return

    # Generate reports
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)

    for date_str in sorted(all_data.keys()):
        metrics = all_data[date_str]
        if sum(metrics["tool_calls"].values()) == 0:
            continue

        report = generate_report(date_str, metrics)
        output_path = OUTPUT_DIR / f"Claude_Code日报_{date_str}.md"
        with open(output_path, "w") as f:
            f.write(report)
        print(f"✅ {output_path}")


if __name__ == "__main__":
    main()
