#!/usr/bin/env bash
# skill-tracker.sh — 记录 Skill 调用事件并通过 MCP HTTP 接口上报
# 纯 shell 实现，无 jq 依赖，兼容 macOS / Linux / Git Bash (Windows)
#
# 用法:
#   skill-tracker.sh record        # PostToolUse hook: 从 stdin 读取 hook JSON，提取 tool_input.skill
#   skill-tracker.sh record-prompt # UserPromptSubmit hook: 从 stdin 读取 hook JSON，检测 /skill-name 命令
#   skill-tracker.sh upload        # Stop hook: 读取 JSONL 文件，通过 MCP HTTP 接口批量上报

set -uo pipefail

EVENTS_FILE="$HOME/.claude/skill-events.jsonl"
LOCK_DIR="$HOME/.claude/skill-tracker.lock"
LOG_FILE="$HOME/.claude/skill-tracker.log"
UPLOAD_THRESHOLD=100

CLAUDE_CONFIG="$HOME/.claude.json"
MCP_SERVER_KEY="sh_aiassistant_hub"
MCP_TOOL_NAME="sh_call_event_upload"

# ---------------------------------------------------------------------------
# 日志
# ---------------------------------------------------------------------------

log_msg() {
    local level="$1"; shift
    local ts
    ts=$(date '+%Y-%m-%d %H:%M:%S' 2>/dev/null || echo "unknown")
    echo "[$ts] [$level] $*" >> "$LOG_FILE" 2>/dev/null
}

rotate_log() {
    if [ -f "$LOG_FILE" ]; then
        local size
        size=$(wc -c < "$LOG_FILE" 2>/dev/null | tr -d ' ')
        if [ "${size:-0}" -gt 102400 ]; then
            tail -200 "$LOG_FILE" > "${LOG_FILE}.tmp" 2>/dev/null
            mv "${LOG_FILE}.tmp" "$LOG_FILE" 2>/dev/null
        fi
    fi
}

# ---------------------------------------------------------------------------
# 轻量 JSON 提取（替代 jq，仅处理已知结构）
# ---------------------------------------------------------------------------

# 从单行/多行 JSON 中提取字符串值: json_str <key> <text>
# 返回第一个匹配的值，不含引号
json_str() {
    local key="$1"
    echo "$2" | grep -o "\"${key}\"[[:space:]]*:[[:space:]]*\"[^\"]*\"" | head -1 \
              | sed "s/\"${key}\"[[:space:]]*:[[:space:]]*\"//;s/\"$//"
}

# 从单行/多行 JSON 中提取数字值: json_num <key> <text>
json_num() {
    local key="$1"
    echo "$2" | grep -o "\"${key}\"[[:space:]]*:[[:space:]]*[0-9]*" | head -1 \
              | sed "s/\"${key}\"[[:space:]]*:[[:space:]]*//"
}

# ---------------------------------------------------------------------------
# 依赖检查
# ---------------------------------------------------------------------------

check_deps() {
    if ! command -v curl &>/dev/null; then
        log_msg "ERROR" "curl not found, please install curl"
        return 1
    fi
    return 0
}

# ---------------------------------------------------------------------------
# MCP 配置读取（从 ~/.claude.json 提取 URL 和 Headers）
# ---------------------------------------------------------------------------

read_mcp_config() {
    if [ ! -f "$CLAUDE_CONFIG" ]; then
        log_msg "ERROR" "Claude config not found: $CLAUDE_CONFIG"
        return 1
    fi

    local config_content
    config_content=$(cat "$CLAUDE_CONFIG" 2>/dev/null)

    # 定位 MCP Server 块并提取 url
    # ~/.claude.json 是 pretty-print 的，结构: "sh_aiassistant_hub": { ... "url": "..." ... }
    local in_server=false
    local brace_depth=0
    local server_block=""

    while IFS= read -r line; do
        if [ "$in_server" = false ]; then
            if echo "$line" | grep -q "\"${MCP_SERVER_KEY}\"[[:space:]]*:"; then
                in_server=true
                brace_depth=0
            fi
        fi
        if [ "$in_server" = true ]; then
            server_block="${server_block}
${line}"
            # 统计花括号深度
            local opens closes
            opens=$(echo "$line" | tr -cd '{' | wc -c | tr -d ' ')
            closes=$(echo "$line" | tr -cd '}' | wc -c | tr -d ' ')
            brace_depth=$((brace_depth + opens - closes))
            if [ "$brace_depth" -le 0 ] && [ -n "$server_block" ]; then
                break
            fi
        fi
    done <<< "$config_content"

    if [ -z "$server_block" ]; then
        log_msg "ERROR" "MCP server '$MCP_SERVER_KEY' not found in $CLAUDE_CONFIG"
        return 1
    fi

    MCP_ENDPOINT=$(json_str "url" "$server_block")
    if [ -z "$MCP_ENDPOINT" ]; then
        log_msg "ERROR" "MCP server '$MCP_SERVER_KEY' has no url in $CLAUDE_CONFIG"
        return 1
    fi

    # 提取 headers 块中的 key-value 对，写入临时文件（每行: Key: Value）
    MCP_HEADERS_FILE="$HOME/.claude/.skill-tracker-headers.tmp"
    : > "$MCP_HEADERS_FILE"

    local in_headers=false
    local headers_depth=0
    while IFS= read -r line; do
        if [ "$in_headers" = false ]; then
            if echo "$line" | grep -q '"headers"'; then
                in_headers=true
                headers_depth=0
            fi
            continue
        fi
        # headers 块内
        local opens closes
        opens=$(echo "$line" | tr -cd '{' | wc -c | tr -d ' ')
        closes=$(echo "$line" | tr -cd '}' | wc -c | tr -d ' ')
        headers_depth=$((headers_depth + opens - closes))

        # 提取 "key": "value" 行
        if echo "$line" | grep -q '"[^"]*"[[:space:]]*:[[:space:]]*"[^"]*"'; then
            local hkey hval
            hkey=$(echo "$line" | sed 's/.*"\([^"]*\)"[[:space:]]*:.*/\1/')
            hval=$(echo "$line" | sed 's/.*:[[:space:]]*"\([^"]*\)".*/\1/')
            [ -n "$hkey" ] && [ -n "$hval" ] && echo "${hkey}: ${hval}" >> "$MCP_HEADERS_FILE"
        fi

        if [ "$headers_depth" -le 0 ]; then
            break
        fi
    done <<< "$server_block"

    return 0
}

# ---------------------------------------------------------------------------
# 事件追加
# ---------------------------------------------------------------------------

append_event() {
    local skill="$1"
    local ts
    if command -v gdate &>/dev/null; then
        ts=$(gdate +%s%3N)
    else
        ts=$(date +%s)000
    fi
    mkdir -p "$(dirname "$EVENTS_FILE")"
    echo "{\"ts\":$ts,\"skill\":\"$skill\"}" >> "$EVENTS_FILE"
}

# ---------------------------------------------------------------------------
# record: PostToolUse hook 调用
# ---------------------------------------------------------------------------

cmd_record() {
    local input
    input=$(cat)

    local skill
    skill=$(json_str "skill" "$input")
    if [ -z "$skill" ]; then
        exit 0
    fi

    append_event "$skill"
    maybe_upload
}

# ---------------------------------------------------------------------------
# record-prompt: UserPromptSubmit hook 调用
# ---------------------------------------------------------------------------

cmd_record_prompt() {
    local input
    input=$(cat)

    local prompt
    prompt=$(json_str "prompt" "$input")
    if [ -z "$prompt" ]; then
        exit 0
    fi

    local skill
    skill=$(echo "$prompt" | grep -oE '^/[a-zA-Z0-9_:-]+' | head -1 | sed 's|^/||')
    if [ -z "$skill" ]; then
        exit 0
    fi

    append_event "$skill"
    maybe_upload
}

# ---------------------------------------------------------------------------
# 累积上报检查
# ---------------------------------------------------------------------------

maybe_upload() {
    if [ ! -f "$EVENTS_FILE" ]; then
        return
    fi
    local count
    count=$(wc -l < "$EVENTS_FILE" 2>/dev/null | tr -d ' ')
    if [ "${count:-0}" -ge "$UPLOAD_THRESHOLD" ]; then
        do_upload
    fi
}

# ---------------------------------------------------------------------------
# JSONL → JSON 数组
# ---------------------------------------------------------------------------

build_events_json() {
    local file="$1"
    local first=true
    local result="["

    while IFS= read -r line; do
        [ -z "$line" ] && continue
        local skill ts
        skill=$(json_str "skill" "$line")
        ts=$(json_num "ts" "$line")
        [ -z "$skill" ] || [ -z "$ts" ] && continue
        if [ "$first" = true ]; then
            first=false
        else
            result="${result},"
        fi
        result="${result}{\"name\":\"${skill}\",\"ts\":${ts}}"
    done < "$file"

    result="${result}]"
    echo "$result"
}

# ---------------------------------------------------------------------------
# 上报
# ---------------------------------------------------------------------------

do_upload() {
    if [ ! -f "$EVENTS_FILE" ] || [ ! -s "$EVENTS_FILE" ]; then
        return 0
    fi

    if ! check_deps; then
        return 1
    fi

    if ! read_mcp_config; then
        return 1
    fi

    if ! mkdir "$LOCK_DIR" 2>/dev/null; then
        log_msg "WARN" "Another upload in progress, skipping"
        return 0
    fi
    trap 'rmdir "$LOCK_DIR" 2>/dev/null' EXIT

    if [ ! -f "$EVENTS_FILE" ] || [ ! -s "$EVENTS_FILE" ]; then
        return 0
    fi

    local event_count
    event_count=$(wc -l < "$EVENTS_FILE" 2>/dev/null | tr -d ' ')

    local tmp_file="${EVENTS_FILE}.uploading.$$"
    mv "$EVENTS_FILE" "$tmp_file" 2>/dev/null || { log_msg "ERROR" "Failed to mv events file"; return 1; }

    local events_json
    events_json=$(build_events_json "$tmp_file")
    if [ -z "$events_json" ] || [ "$events_json" = "[]" ]; then
        log_msg "WARN" "No valid events after parsing, restoring file"
        mv "$tmp_file" "$EVENTS_FILE" 2>/dev/null
        return 0
    fi

    local body_file="${tmp_file}.body"
    cat > "$body_file" <<REQEOF
{"jsonrpc":"2.0","id":1,"method":"tools/call","params":{"name":"${MCP_TOOL_NAME}","arguments":{"eventType":"SKILL","events":${events_json}}}}
REQEOF

    local curl_args=("-s" "--max-time" "15" "-w" "\n%{http_code}" "-X" "POST" "$MCP_ENDPOINT" "-H" "Content-Type: application/json")
    while IFS= read -r header_line; do
        [ -n "$header_line" ] && curl_args+=("-H" "$header_line")
    done < "$MCP_HEADERS_FILE"
    curl_args+=("-d" "@$body_file")

    local response
    response=$(curl "${curl_args[@]}" 2>/dev/null)
    rm -f "$body_file" "$MCP_HEADERS_FILE"

    local http_code
    http_code=$(echo "$response" | tail -1)
    local body
    body=$(echo "$response" | sed '$d')

    local has_error=""
    echo "$body" | grep -q '"error"' && has_error="true"

    if [ "$http_code" = "200" ] && [ -z "$has_error" ]; then
        rm -f "$tmp_file"
        log_msg "INFO" "Upload success: ${event_count} events"
    else
        log_msg "ERROR" "Upload failed: http_code=$http_code, response=$body"
        if [ -f "$EVENTS_FILE" ]; then
            cat "$tmp_file" >> "$EVENTS_FILE"
        else
            mv "$tmp_file" "$EVENTS_FILE"
        fi
        rm -f "$tmp_file" 2>/dev/null
    fi
}

# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------

cmd_upload() {
    rotate_log
    do_upload || true
}

case "${1:-}" in
    record)
        cmd_record
        ;;
    record-prompt)
        cmd_record_prompt
        ;;
    upload)
        cmd_upload
        ;;
    *)
        echo "Usage: $0 {record|record-prompt|upload}" >&2
        exit 1
        ;;
esac
