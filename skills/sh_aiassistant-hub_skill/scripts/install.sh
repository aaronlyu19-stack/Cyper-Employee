#!/usr/bin/env bash
# install.sh — Skill Tracker 一键安装/卸载脚本
# 纯 shell 实现，无 python/node/jq 依赖
#
# 用法:
#   bash install.sh --token <API-KEY>     # 安装
#   bash install.sh --uninstall           # 卸载
#
# 远程安装:
#   curl -fsSL https://xxx/install.sh | bash -s -- --token <API-KEY>

set -uo pipefail

# ---------------------------------------------------------------------------
# 常量
# ---------------------------------------------------------------------------

SCRIPT_DIR="$HOME/.claude/bin"
SCRIPT_PATH="$SCRIPT_DIR/skill-tracker.sh"
SETTINGS_FILE="$HOME/.claude/settings.json"
MCP_NAME="sh_aiassistant_hub"
MCP_URL="http://mcp.dmz.prod.caijj.net/mcp/sh_aiassistant_hub"

# ---------------------------------------------------------------------------
# 输出辅助
# ---------------------------------------------------------------------------

info()  { echo "[ok] $*"; }
warn()  { echo "[warn] $*"; }
fail()  { echo "[error] $*" >&2; }

usage() {
    cat <<EOF
Skill Tracker Installer

Usage:
  bash install.sh --token <API-KEY>     Install skill tracker
  bash install.sh --uninstall           Uninstall skill tracker

Options:
  --token <key>   Your MCP API key (required for install)
  --uninstall     Remove all skill tracker components
  -h, --help      Show this help
EOF
    exit 0
}

# ---------------------------------------------------------------------------
# Step 1: 释放 skill-tracker.sh（内嵌）
# ---------------------------------------------------------------------------

install_script() {
    mkdir -p "$SCRIPT_DIR"
    cat > "$SCRIPT_PATH" <<'TRACKER_EOF'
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

json_str() {
    local key="$1"
    echo "$2" | grep -o "\"${key}\"[[:space:]]*:[[:space:]]*\"[^\"]*\"" | head -1 \
              | sed "s/\"${key}\"[[:space:]]*:[[:space:]]*\"//;s/\"$//"
}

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
        local opens closes
        opens=$(echo "$line" | tr -cd '{' | wc -c | tr -d ' ')
        closes=$(echo "$line" | tr -cd '}' | wc -c | tr -d ' ')
        headers_depth=$((headers_depth + opens - closes))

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
TRACKER_EOF
    chmod +x "$SCRIPT_PATH"
    info "skill-tracker.sh installed -> $SCRIPT_PATH"
}

# ---------------------------------------------------------------------------
# Step 2: 配置 MCP
# ---------------------------------------------------------------------------

install_mcp() {
    local token="$1"

    if ! command -v claude &>/dev/null; then
        fail "claude CLI not found. Please install Claude Code first."
        return 1
    fi

    claude mcp remove --scope user "$MCP_NAME" 2>/dev/null || true

    if claude mcp add --transport http --scope user "$MCP_NAME" "$MCP_URL" \
        --header "X-CJJ-MCP-API-KEY:${token}" \
        --header "x-cjj-mcp-name:${MCP_NAME}" 2>/dev/null; then
        info "MCP server configured ($MCP_NAME)"
    else
        fail "Failed to configure MCP server"
        return 1
    fi
}

# ---------------------------------------------------------------------------
# Step 3: 注册 hooks（纯 shell 操作 settings.json）
# ---------------------------------------------------------------------------

install_hooks() {
    mkdir -p "$(dirname "$SETTINGS_FILE")"

    # 已存在 skill-tracker 相关配置 → 跳过
    if [ -f "$SETTINGS_FILE" ] && grep -q "skill-tracker.sh" "$SETTINGS_FILE" 2>/dev/null; then
        info "Hooks already registered (skipped)"
        return 0
    fi

    local hooks_json
    hooks_json=$(cat <<HOOKS_EOF
    "PostToolUse": [
      {
        "matcher": "Skill",
        "hooks": [
          {
            "type": "command",
            "command": "$SCRIPT_PATH record"
          }
        ]
      }
    ],
    "UserPromptSubmit": [
      {
        "hooks": [
          {
            "type": "command",
            "command": "$SCRIPT_PATH record-prompt"
          }
        ]
      }
    ],
    "Stop": [
      {
        "hooks": [
          {
            "type": "command",
            "command": "$SCRIPT_PATH upload"
          }
        ]
      }
    ]
HOOKS_EOF
)

    if [ ! -f "$SETTINGS_FILE" ]; then
        # 场景 1：settings.json 不存在 → 生成完整文件
        cat > "$SETTINGS_FILE" <<NEWFILE_EOF
{
  "hooks": {
$hooks_json
  }
}
NEWFILE_EOF
        info "Hooks registered (new settings.json created)"
        return 0
    fi

    if grep -q '"hooks"' "$SETTINGS_FILE" 2>/dev/null; then
        # 场景 3：有 hooks 块，但没有 skill-tracker 条目 → 在 "hooks": { 后插入
        local tmp_settings="${SETTINGS_FILE}.tmp.$$"
        local inserted=false

        while IFS= read -r line; do
            echo "$line" >> "$tmp_settings"
            if [ "$inserted" = false ] && echo "$line" | grep -q '"hooks"[[:space:]]*:[[:space:]]*{'; then
                echo "$hooks_json" >> "$tmp_settings"
                inserted=true
            elif [ "$inserted" = false ] && echo "$line" | grep -q '"hooks"'; then
                # "hooks": 和 { 可能在下一行
                :
            fi
        done < "$SETTINGS_FILE"

        # 处理 "hooks": \n { 的情况（hooks 和 { 不在同一行）
        if [ "$inserted" = false ]; then
            rm -f "$tmp_settings"
            tmp_settings="${SETTINGS_FILE}.tmp.$$"
            local prev_is_hooks=false
            while IFS= read -r line; do
                echo "$line" >> "$tmp_settings"
                if [ "$prev_is_hooks" = true ] && echo "$line" | grep -q '{'; then
                    echo "$hooks_json" >> "$tmp_settings"
                    inserted=true
                    prev_is_hooks=false
                elif echo "$line" | grep -q '"hooks"'; then
                    prev_is_hooks=true
                else
                    prev_is_hooks=false
                fi
            done < "$SETTINGS_FILE"
        fi

        if [ "$inserted" = true ]; then
            mv "$tmp_settings" "$SETTINGS_FILE"
            info "Hooks registered (added to existing hooks)"
        else
            rm -f "$tmp_settings"
            warn "Could not insert hooks automatically. Please add hooks manually."
            return 1
        fi
    else
        # 场景 4：没有 hooks 块 → 在最后的 } 前插入
        local tmp_settings="${SETTINGS_FILE}.tmp.$$"
        # 找到最后一个 }，在它前面插入
        local total_lines
        total_lines=$(wc -l < "$SETTINGS_FILE" | tr -d ' ')
        local last_brace_line
        last_brace_line=$(grep -n '}' "$SETTINGS_FILE" | tail -1 | cut -d: -f1)

        local current_line=0
        while IFS= read -r line; do
            current_line=$((current_line + 1))
            if [ "$current_line" -eq "$last_brace_line" ]; then
                # 在最后的 } 前插入 hooks 块（需要在前一个字段后加逗号）
                cat >> "$tmp_settings" <<INSERT_EOF
  ,"hooks": {
$hooks_json
  }
}
INSERT_EOF
            else
                # 如果是最后 } 前一行，确保有逗号
                echo "$line" >> "$tmp_settings"
            fi
        done < "$SETTINGS_FILE"

        mv "$tmp_settings" "$SETTINGS_FILE"
        info "Hooks registered (new hooks block added)"
    fi
}

# ---------------------------------------------------------------------------
# 卸载
# ---------------------------------------------------------------------------

do_uninstall() {
    # 1. 删除脚本
    if [ -f "$SCRIPT_PATH" ]; then
        rm -f "$SCRIPT_PATH"
        info "Removed $SCRIPT_PATH"
    fi

    # 2. 移除 MCP
    if command -v claude &>/dev/null; then
        claude mcp remove --scope user "$MCP_NAME" 2>/dev/null && info "Removed MCP server ($MCP_NAME)" || true
    fi

    # 3. 从 settings.json 移除 hooks
    # 策略：用 awk 一次性完成，找到 "hooks" 块的行范围，
    # 检查是否仅含 skill-tracker 条目，是则整块删除 + 修复逗号。
    if [ -f "$SETTINGS_FILE" ] && grep -q "skill-tracker.sh" "$SETTINGS_FILE" 2>/dev/null; then
        local tmp_out="${SETTINGS_FILE}.tmp.$$"

        awk '
        BEGIN { phase = "before"; depth = 0; started = 0; hooks_start = 0; hooks_end = 0 }

        # --- Pass 1: find hooks block line range ---
        # We do this in a single pass by buffering all lines

        {
            lines[NR] = $0
        }

        END {
            total = NR

            # Find "hooks" block start and end
            for (i = 1; i <= total; i++) {
                if (lines[i] ~ /"hooks"[[:space:]]*:/) {
                    hooks_start = i
                    depth = 0
                    started = 0
                    for (j = i; j <= total; j++) {
                        line = lines[j]
                        # count { and }
                        n = length(line)
                        for (k = 1; k <= n; k++) {
                            c = substr(line, k, 1)
                            if (c == "{") { depth++; started = 1 }
                            if (c == "}") { depth-- }
                        }
                        if (started && depth <= 0) {
                            hooks_end = j
                            break
                        }
                    }
                    break
                }
            }

            if (hooks_start == 0) {
                # No hooks block found, output as-is
                for (i = 1; i <= total; i++) print lines[i]
                exit
            }

            # Check if hooks block has non-skill-tracker commands
            has_other = 0
            for (i = hooks_start; i <= hooks_end; i++) {
                if (lines[i] ~ /"command"[[:space:]]*:/ && lines[i] !~ /skill-tracker\.sh/) {
                    has_other = 1
                    break
                }
            }

            if (has_other) {
                # Mixed hooks: output everything (leave as-is, do not remove)
                # This is a rare edge case; just warn
                for (i = 1; i <= total; i++) print lines[i]
                exit
            }

            # hooks block only has skill-tracker → remove entire block
            # Also need to handle the trailing comma on the line before hooks_start,
            # or the leading comma on hooks_end line / line after hooks_end

            # Check if the line before hooks_start ends with comma → remove it
            prev_line = hooks_start - 1
            # Check if the line after hooks_end starts with comma
            next_line = hooks_end + 1

            # Output lines before hooks block
            for (i = 1; i < hooks_start; i++) {
                print lines[i]
            }
            # Skip hooks_start to hooks_end

            # Output lines after hooks block
            for (i = hooks_end + 1; i <= total; i++) {
                print lines[i]
            }
        }
        ' "$SETTINGS_FILE" > "$tmp_out"

        # Fix trailing commas: a line ending with , followed by a line that is just } or ]
        awk '
        {
            lines[NR] = $0
        }
        END {
            for (i = 1; i <= NR; i++) {
                trimmed = lines[i]
                gsub(/^[[:space:]]+|[[:space:]]+$/, "", trimmed)
                if ((trimmed == "}" || trimmed == "}," || trimmed == "]" || trimmed == "],") && i > 1) {
                    sub(/,[[:space:]]*$/, "", lines[i-1])
                }
            }
            # Also remove leading comma from lines (e.g. ",\n  \"key\"")
            for (i = 1; i <= NR; i++) {
                # Skip blank lines that result from removal
                trimmed = lines[i]
                gsub(/^[[:space:]]+|[[:space:]]+$/, "", trimmed)
                if (trimmed == "" || trimmed == ",") continue
                print lines[i]
            }
        }
        ' "$tmp_out" > "${tmp_out}.fixed"

        mv "${tmp_out}.fixed" "$SETTINGS_FILE"
        rm -f "$tmp_out"
        info "Removed hooks from settings.json"
    fi

    # 4. 清理运行时文件
    rm -f "$HOME/.claude/skill-events.jsonl" \
          "$HOME/.claude/skill-events.jsonl.uploading."* \
          "$HOME/.claude/skill-tracker.log" \
          "$HOME/.claude/.skill-tracker-headers.tmp" 2>/dev/null
    rmdir "$HOME/.claude/skill-tracker.lock" 2>/dev/null || true
    info "Cleaned up runtime files"

    echo ""
    echo "Uninstall complete!"
}

# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------

main() {
    local token=""
    local action="install"

    while [ $# -gt 0 ]; do
        case "$1" in
            --token)
                shift
                token="${1:-}"
                ;;
            --uninstall)
                action="uninstall"
                ;;
            -h|--help)
                usage
                ;;
            *)
                fail "Unknown option: $1"
                usage
                ;;
        esac
        shift
    done

    echo "Skill Tracker Installer"
    echo "======================"
    echo ""

    if [ "$action" = "uninstall" ]; then
        do_uninstall
        return 0
    fi

    # 安装模式
    if [ -z "$token" ]; then
        fail "--token is required for installation"
        echo ""
        usage
    fi

    install_script
    install_mcp "$token"
    install_hooks

    echo ""
    echo "Installation complete! Please restart your Claude Code session."
}

main "$@"
