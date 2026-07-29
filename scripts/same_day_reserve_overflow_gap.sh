#!/bin/bash
# ============================================================
# 同天放款 + 预约还款溢缴款缺口日报
# Cron: 每日 17:30
# 依赖: mcporter CLI, jq
# ============================================================
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
SQL_FILE="$SCRIPT_DIR/same_day_reserve_overflow_gap.sql"

TODAY=$(date +%Y-%m-%d)

# 读取 SQL 文件
if [ ! -f "$SQL_FILE" ]; then
    echo "ERROR::SQL_FILE_NOT_FOUND::$SQL_FILE"
    exit 0
fi

SQL_CONTENT=$(cat "$SQL_FILE")

# 调用 Dataphin 查询
set +e
RESULT=$(mcporter call sh_database_search.exec_query \
    --args "$(jq -n --arg sql "$SQL_CONTENT" '{queryStatement: $sql, instanceName: "adbrealtimedw", schemaName: "ods_loan"}')" \
    2>&1)
EXIT_CODE=$?
set -e

if [ $EXIT_CODE -ne 0 ]; then
    echo "ERROR::QUERY_FAILED::exit_code=$EXIT_CODE"
    echo "$RESULT"
    exit 0
fi

# 检查查询状态
QUERY_STATUS=$(echo "$RESULT" | jq -r '.queryStatus // "UNKNOWN"')
if [ "$QUERY_STATUS" != "SUCCESS" ]; then
    echo "ERROR::QUERY_STATUS::$QUERY_STATUS"
    echo "$RESULT"
    exit 0
fi

# 提取数据
ROW_COUNT=$(echo "$RESULT" | jq -r '.result | length // 0')

# 空数据场景
if [ "$ROW_COUNT" = "0" ] || [ "$ROW_COUNT" = "null" ]; then
    echo "OK::EMPTY"
    echo "📭 今日无同天放款预约还款溢缴款缺口记录 ($TODAY)"
    exit 0
fi

# 有数据：格式化输出（钉钉兼容格式：不支持 Markdown 表格，使用列表+粗体）
echo "OK::DATA::$ROW_COUNT"
echo "**同天放款预约还款溢缴款缺口日报 — $TODAY**"
echo ""

echo "$RESULT" | jq -r '
    .result | to_entries | .[] |
    "**记录 #\(.key + 1)**\n" +
    "* 预约渠道：\(.value["预约渠道"] // "-") | 预约单号：\(.value["预约单号"] // "-")\n" +
    "* 入账人：\(.value["入账人姓名"] // "-")（\(.value["入账人UID"] // "-")）\n" +
    "* 预约时间：\(.value["预约时间"] // "-") | 状态：\(.value["预约状态"] // "-")\n" +
    "* 还款金额：\(.value["还款金额(元)"] | tostring) 元\n" +
    "* 预约订单号：\(.value["预约订单号"] // "-") | 订单号还款金额：\(.value["订单号还款金额"] | tostring) 元\n" +
    "* 放款日期：\(.value["放款日期"] // "-") | 放款本金：**\(.value["放款本金"] | tostring)** 元\n" +
    "* 溢缴款金额：**\(.value["溢缴款金额"] | tostring)** 元 | 转账金额：\(.value["转账金额"] | tostring) 元\n" +
    "* 转账流水号：\(.value["转账流水号"] // "-") | 转账日期：\(.value["转账日期"] // "-")\n" +
    "* 操作人：\(.value["操作人"] // "-") | 创建人ID：\(.value["创建人ID"] // "-")\n" +
    "* 部门：\(.value["创建人部门"] // "-")\n" +
    ""
'

echo ""
echo "数据来源: Dataphin (ods_loan)"
