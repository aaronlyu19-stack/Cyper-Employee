---
name: sh_offline-repay-query_skill
description: 从订单号文件提取→Dataphin查还款→CSV→邮件。触发：线下还款、资方还款、订单号查询。
---

# 线下还款订单查询技能

## 概述

自动化「资方提供订单号 → 查询全量还款记录 → 导出 CSV → 邮件发送」全流程。

**触发方式：** 用户提供包含订单号的文件（xlsx/csv/txt），并表达要查询还款记录。自动识别后触发。

---

## ⚠️ 已知问题与陷阱（踩过坑的，务必遵守）

### 陷阱 1: `${bizdate}` 变量不会被 MCP 解析

Dataphin 调度变量 `${bizdate}` 在通过 `sh_dp_mcp` 的 `submit_dp_query` 提交时 **不会被自动替换**，原样传到 SQL 引擎，导致 `t2.ds = '${bizdate}'` 匹配不到任何分区，LEFT JOIN 全落空。

**修复：渲染 SQL 时必须将 `${bizdate}` 替换为 T-1 日期（yyyyMMdd 格式）。**

```python
from datetime import datetime, timedelta
bizdate = (datetime.now() - timedelta(days=1)).strftime('%Y%m%d')
sql = sql.replace("'${bizdate}'", f"'{bizdate}'")
```

### 陷阱 2: 工具名不对

实际 MCP 工具名为 `submit_dp_query` / `get_dp_query_status`，**不是** `submit_query` / `get_query_status`。

```bash
# ❌ 错误
mcporter call sh_dp_mcp.submit_query ...
mcporter call sh_dp_mcp.get_query_status ...

# ✅ 正确
mcporter call sh_dp_mcp.submit_dp_query ...
mcporter call sh_dp_mcp.get_dp_query_status ...
```

### 陷阱 3: get_dp_query_status 必须用 JSON 传参

`get_dp_query_status` 的 taskId 参数**必须用 `--args` JSON 格式**，不能用 `key=value` 格式（后者返回 CodeNotFound）。

```bash
# ❌ 错误（返回 CodeNotFound）
mcporter call sh_dp_mcp.get_dp_query_status taskId=7296390117817088

# ✅ 正确
mcporter call sh_dp_mcp.get_dp_query_status --args '{"taskId": "7296390117817088"}'
```

### 陷阱 4: .xls 老格式需要 xlrd

`.xls`（Office 97-2003 格式）不能用 `openpyxl` 读取，需要用 `xlrd`。

| 格式 | 库 |
|------|-----|
| `.xlsx` | `openpyxl` |
| `.xls` | `xlrd` |

### 陷阱 5: Dataphin 返回的 NULL 值是 \\N

解析 Dataphin JSON 返回的 `data.result` 时，NULL 值表示为 `\\N` 字符串，要替换为空字符串。

---

## ⚠️ 强制规则：先问收件人

**当用户提供文件时，在解析文件之前，必须先询问收件人邮箱/姓名。**

不允许先解析再问——收件人是流程的必要前置条件，没有收件人无法完成最终步骤。

## 核心流程（异步执行）

```
【同步阶段 — 当前会话】
用户上传文件（含订单号）
    ↓
⓪ 【强制】询问收件人邮箱/姓名
    ↓
① 文件解析 → 提取订单号（去重）
    ↓
② 确认参数（资方过滤）
    ↓
③ 展示汇总 + 生成任务号 → 告知用户任务已提交

【异步阶段 — 后台子代理】
④ 生成 SQL（⚠️ 必须替换 bizdate）→ 提交 Dataphin
    ↓
⑤ 轮询获取查询结果（最长 30 分钟）
    ↓
⑥ 导出为 CSV 文件
    ↓
⑦ 通过邮件发送 CSV 给收件人
    ↓
⑧ 通知主会话：任务完成（或失败）
```

### 子代理职责

确认完成后通过 `sessions_spawn(mode="run", taskName="offline-repay-YYYYMMDD-NNN")` 启动后台子代理。

子代理执行：渲染 SQL → 提交 Dataphin → 轮询结果 → 导出 CSV → 发邮件 → 通知主会话。

### 任务号格式

`REPAY-YYYYMMDD-NNN`，示例：`REPAY-20260701-001`

---

## 步骤 1：文件解析 → 提取订单号

### 1.1 检测文件格式

| 格式 | 读取方式 |
|------|----------|
| `.xlsx` | Python `openpyxl`，`data_only=True` |
| `.xls` | Python `xlrd` |
| `.csv` | Python `csv`，`utf-8-sig` 编码 |
| `.txt` | 按行读取，`utf-8` 编码 |

### 1.2 智能定位订单号列

订单号格式：`CH\d{14,}`

策略：采样前 20 行 → 逐列统计命中率 → ≥30% 的列判定为订单号列 → 从该列精确提取 → 回退全局正则。

```python
import re
import xlrd

ORDER_PATTERN = re.compile(r'CH\d{14,}')

def find_order_column_xls(filepath):
    wb = xlrd.open_workbook(filepath)
    ws = wb.sheet_by_index(0)
    sample = min(20, ws.nrows)
    
    best_col, best_ratio = None, 0.0
    for col_idx in range(ws.ncols):
        hits = total = 0
        for r in range(sample):
            val = str(ws.cell_value(r, col_idx)).strip()
            if val:
                total += 1
                if ORDER_PATTERN.fullmatch(val) or ORDER_PATTERN.search(val):
                    hits += 1
        if total > 0 and hits / total > best_ratio:
            best_ratio = hits / total
            best_col = col_idx
    
    if best_ratio >= 0.3:
        return best_col
    return None

def extract_orders_xls(filepath):
    wb = xlrd.open_workbook(filepath)
    ws = wb.sheet_by_index(0)
    
    col = find_order_column_xls(filepath)
    orders = set()
    if col is not None:
        for r in range(ws.nrows):
            val = str(ws.cell_value(r, col)).strip()
            orders.update(ORDER_PATTERN.findall(val))
    else:
        for r in range(ws.nrows):
            for c in range(ws.ncols):
                orders.update(ORDER_PATTERN.findall(str(ws.cell_value(r, c)).strip()))
    return sorted(orders)
```

### 1.3 确认并启动后台任务

展示汇总给用户确认（收件人、订单数、资方过滤），确认后：
1. 生成任务号
2. **⚠️ 替换 `${bizdate}` 为 T-1 日期**，渲染 SQL
3. `sessions_spawn` 启动后台子代理
4. 立即返回任务卡片

**任务卡片话术（简洁，一行）：**

```
🚀 REPAY-YYYYMMDD-NNN 已提交，40笔订单 → lvxudong@lattebank.com，结果邮件发送。
```

---

## 步骤 2：生成 SQL（后台子代理执行）

### 2.1 查询策略（固定）

- **全量：** 不限制时间范围、不区分线上线下
- **bizdate：** ~~`${bizdate}`~~ → **必须替换为 T-1 日期**，如 `'20260630'`
- **ds_start：** `'20210101'`
- **trade_code：** `'9010'`（入账流水）

### 2.2 SQL 模板

模板文件：`references/sql-template.sql`

渲染逻辑：

```python
from datetime import datetime, timedelta

def render_sql(orders, fund_code=None):
    order_list = ', '.join(f"'{o}'" for o in orders)
    fund_filter = f"AND t1.bank IN ('{fund_code}')" if fund_code else ''

    with open('references/sql-template.sql') as f:
        sql = f.read()
    
    sql = sql.replace('{order_list}', order_list)
    sql = sql.replace('{fund_filter}', fund_filter)
    
    # ⚠️ 必须替换 bizdate！
    bizdate = (datetime.now() - timedelta(days=1)).strftime('%Y%m%d')
    sql = sql.replace("'${bizdate}'", f"'{bizdate}'")
    
    return sql
```

### 2.3 分批策略

订单号 >200 个时，每批 200 个。

---

## 步骤 3：执行 Dataphin 查询（后台）

### 3.1 MCP 工具（注意真实名称）

| 操作 | 工具 |
|------|------|
| 提交查询 | `sh_dp_mcp.submit_dp_query` |
| 查询状态/结果 | `sh_dp_mcp.get_dp_query_status` |

### 3.2 调用方式

```bash
# 提交（SQL 较长时用 Python 传参避免 shell 转义）
python3 -c "
import subprocess, json
with open('rendered_sql.sql') as f:
    sql_text = f.read()
result = subprocess.run(['mcporter', 'call', 'sh_dp_mcp.submit_dp_query',
    '--args', json.dumps({'sql': sql_text})], capture_output=True, text=True)
print(result.stdout)
"

# 轮询（⚠️ 必须用 --args JSON 格式）
mcporter call sh_dp_mcp.get_dp_query_status --args '{"taskId": "7296390117817088"}'
```

### 3.3 等待策略

- 首次等待：20 秒
- 轮询间隔：15 秒/次
- 最大轮询：120 次（约 30 分钟）
- 每 5 次输出进度日志

### 3.4 结果解析

Dataphin 返回格式：`{"code": 0, "data": {"result": "...", "status": "SUCCESS"}}`

`data.result` 是 CSV 格式字符串，`\\r` 为行分隔符，`\\N` 为 NULL。

```python
import json, csv

def parse_dataphin_result(response_json):
    data = json.loads(response_json)
    result_str = data['data']['result']
    rows = result_str.strip().split('\\r')
    parsed = []
    for line in rows:
        if line.strip():
            row = next(csv.reader([line]))
            row = ['' if v == '\\N' else v for v in row]
            parsed.append(row)
    return parsed[0], parsed[1:]  # header, data
```

---

## 步骤 4：导出 CSV（后台）

- 编码：UTF-8 BOM（Excel 不乱码）
- 路径：`{workspace}/exports/线下还款查询结果_{YYYYMMDD_HHmmss}.csv`

## 步骤 5：邮件发送（后台）

使用 `sh_mail_skill/send_mail_with_attachment.mjs`：

```bash
node {skill_dir}/send_mail_with_attachment.mjs \
  --to "收件人邮箱" \
  --title "还款记录查询结果 - {YYYYMMDD} - {N}笔订单" \
  --content "<p>邮件正文HTML</p>" \
  --attachment "/path/to/file.csv"
```

## 步骤 6：通知主会话（后台）

完成后通过最终消息通知主会话结果。

**话术（简洁，一行）：**

```
✅ REPAY-YYYYMMDD-NNN 完成，500条记录 → lvxudong@lattebank.com 已发送。
```

失败时：

```
❌ REPAY-YYYYMMDD-NNN 失败：{原因}。
```

---

## 交互规范

- **话术从简：** 任务提交和完成通知都是一句话，不搞大表格
- **先问收件人，再解析文件**
- **确认环节快：** 收件人 + 订单汇总 + 是否过滤资方，一次确认完
- **异步不阻塞：** 确认后立即返回任务号，不等后台跑完
- **邮件不重复确认：** 同步阶段已确认收件人，后台直接发送

---

## 依赖

| 依赖 | 说明 |
|------|------|
| `sh_dp_mcp` MCP | Dataphin 查询（submit_dp_query / get_dp_query_status） |
| `sh_messagengine_email` MCP | 邮件发送 |
| `sh_mail_skill` | 邮件附件脚本 |
| Python 3 + openpyxl + xlrd | 文件读取 |

## 安全

- CSV 中仅 SHA256 加密银行卡号，不含明文
- 结果仅发指定收件人
- 订单号自动去重
