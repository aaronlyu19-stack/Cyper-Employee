#!/bin/bash
# ============================================================
# 每日代码库更新检测 (OSS 优化版)
# 职责：git ls-remote 快速检测哪些仓库有更新
# 不执行 pull（pull 由 cron agent 按需执行）
# ============================================================
set -uo pipefail

REPOS_DIR="/digital-employee/openclaw/bot00178/workspace/repos"
TODAY=$(date +%Y-%m-%d)

REPOS=(
    "repayengine yanfayibu/server-trade"
    "repayfront yanfayibu/server-trade"
    "customercenter yanfayibu/server-trade"
    "paymentengine yanfayibu/server-trade"
    "hbloandeal huanbei-loan"
    "businessweb yanfaerbu/qianduan"
)

RESULTS=()
NEEDS_PULL=0
ERROR_COUNT=0

for repo_info in "${REPOS[@]}"; do
    read -r repo group <<< "$repo_info"
    REPO_PATH="$REPOS_DIR/$repo"

    if [ ! -d "$REPO_PATH/.git" ]; then
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"MISSING\"}")
        ((ERROR_COUNT++))
        continue
    fi

    LOCAL_HEAD=$(cd "$REPO_PATH" && git rev-parse HEAD 2>/dev/null) || {
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"GIT_ERROR\"}")
        ((ERROR_COUNT++))
        continue
    }

    REMOTE_HEAD=$(cd "$REPO_PATH" && timeout 15 git ls-remote origin refs/heads/master 2>/dev/null | awk '{print $1}') || {
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"REMOTE_ERROR\"}")
        ((ERROR_COUNT++))
        continue
    }

    if [ -z "$REMOTE_HEAD" ]; then
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"NO_REMOTE\",\"head\":\"${LOCAL_HEAD:0:8}\"}")
        ((ERROR_COUNT++))
        continue
    fi

    if [ "$LOCAL_HEAD" = "$REMOTE_HEAD" ]; then
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"UP_TO_DATE\",\"head\":\"${LOCAL_HEAD:0:8}\"}")
    else
        RESULTS+=("{\"repo\":\"$repo\",\"group\":\"$group\",\"status\":\"OUTDATED\",\"oldHead\":\"${LOCAL_HEAD:0:8}\",\"newHead\":\"${REMOTE_HEAD:0:8}\"}")
        ((NEEDS_PULL++))
    fi
done

ITEMS=$(IFS=,; echo "[${RESULTS[*]}]")
echo "OK"
jq -n \
    --arg date "$TODAY" \
    --argjson items "$ITEMS" \
    --argjson needsPull "$NEEDS_PULL" \
    --argjson errors "$ERROR_COUNT" \
    '{date: $date, needsPull: $needsPull, errors: $errors, repos: $items}'
