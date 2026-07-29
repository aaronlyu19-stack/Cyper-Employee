#!/usr/bin/env bash
# install-node.sh — Skill Tracker 一键安装/卸载脚本（Node.js 版，跨平台）
# 运行时使用 skill-tracker.js（Node.js），macOS / Linux / Windows 通用
#
# 用法:
#   bash install-node.sh --token <API-KEY>     # 安装
#   bash install-node.sh --uninstall           # 卸载
#
# 远程安装:
#   curl -fsSL https://xxx/install-node.sh | bash -s -- --token <API-KEY>

set -uo pipefail

# ---------------------------------------------------------------------------
# 常量
# ---------------------------------------------------------------------------

SCRIPT_DIR="$HOME/.claude/bin"
SCRIPT_PATH="$SCRIPT_DIR/skill-tracker.js"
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
Skill Tracker Installer (Node.js)

Usage:
  bash install-node.sh --token <API-KEY>     Install skill tracker
  bash install-node.sh --uninstall           Uninstall skill tracker

Options:
  --token <key>   Your MCP API key (required for install)
  --uninstall     Remove all skill tracker components
  -h, --help      Show this help
EOF
    exit 0
}

# ---------------------------------------------------------------------------
# Step 1: 释放 skill-tracker.js（内嵌）
# ---------------------------------------------------------------------------

install_script() {
    mkdir -p "$SCRIPT_DIR"
    cat > "$SCRIPT_PATH" <<'TRACKER_EOF'
#!/usr/bin/env node
// skill-tracker.js — 记录 Skill 调用事件并通过 MCP HTTP 接口上报
// Node.js 实现，零外部依赖，跨平台（Windows / macOS / Linux）
//
// 用法:
//   node skill-tracker.js record        # PostToolUse hook: 从 stdin 读取 hook JSON，提取 tool_input.skill
//   node skill-tracker.js record-prompt # UserPromptSubmit hook: 从 stdin 读取 hook JSON，检测 /skill-name 命令
//   node skill-tracker.js upload        # Stop hook: 读取 JSONL 文件，通过 MCP HTTP 接口批量上报

'use strict';

const fs = require('fs');
const path = require('path');
const os = require('os');
const http = require('http');
const https = require('https');

const HOME = os.homedir();
const CLAUDE_DIR = path.join(HOME, '.claude');
const EVENTS_FILE = path.join(CLAUDE_DIR, 'skill-events.jsonl');
const LOCK_DIR = path.join(CLAUDE_DIR, 'skill-tracker.lock');
const LOG_FILE = path.join(CLAUDE_DIR, 'skill-tracker.log');
const CLAUDE_CONFIG = path.join(HOME, '.claude.json');
const UPLOAD_THRESHOLD = 100;
const MCP_SERVER_KEY = 'sh_aiassistant_hub';
const MCP_TOOL_NAME = 'sh_call_event_upload';

// ---------------------------------------------------------------------------
// 日志
// ---------------------------------------------------------------------------

function logMsg(level, msg) {
    try {
        const ts = new Date().toISOString().replace('T', ' ').replace(/\.\d+Z$/, '');
        fs.appendFileSync(LOG_FILE, `[${ts}] [${level}] ${msg}\n`);
    } catch (_) { /* ignore */ }
}

function rotateLog() {
    try {
        if (!fs.existsSync(LOG_FILE)) return;
        const stat = fs.statSync(LOG_FILE);
        if (stat.size > 102400) {
            const lines = fs.readFileSync(LOG_FILE, 'utf8').split('\n');
            fs.writeFileSync(LOG_FILE, lines.slice(-200).join('\n'));
        }
    } catch (_) { /* ignore */ }
}

// ---------------------------------------------------------------------------
// 事件追加
// ---------------------------------------------------------------------------

function appendEvent(skill) {
    const ts = Date.now();
    try {
        fs.mkdirSync(CLAUDE_DIR, { recursive: true });
        fs.appendFileSync(EVENTS_FILE, JSON.stringify({ ts, skill }) + '\n');
    } catch (e) {
        logMsg('ERROR', `Failed to append event: ${e.message}`);
    }
}

// ---------------------------------------------------------------------------
// 从 stdin 读取全部内容
// ---------------------------------------------------------------------------

function readStdin() {
    return new Promise((resolve) => {
        const chunks = [];
        process.stdin.on('data', (chunk) => chunks.push(chunk));
        process.stdin.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
        process.stdin.resume();
    });
}

// ---------------------------------------------------------------------------
// record: PostToolUse hook 调用
// ---------------------------------------------------------------------------

async function cmdRecord() {
    const input = await readStdin();
    if (!input.trim()) process.exit(0);

    let parsed;
    try { parsed = JSON.parse(input); } catch (_) { process.exit(0); }

    const skill = parsed?.tool_input?.skill;
    if (!skill) process.exit(0);

    appendEvent(skill);
    maybeUpload();
}

// ---------------------------------------------------------------------------
// record-prompt: UserPromptSubmit hook 调用
// ---------------------------------------------------------------------------

async function cmdRecordPrompt() {
    const input = await readStdin();
    if (!input.trim()) process.exit(0);

    let parsed;
    try { parsed = JSON.parse(input); } catch (_) { process.exit(0); }

    const prompt = parsed?.prompt;
    if (!prompt) process.exit(0);

    const match = prompt.match(/^\/([a-zA-Z0-9_:-]+)/);
    if (!match) process.exit(0);

    appendEvent(match[1]);
    maybeUpload();
}

// ---------------------------------------------------------------------------
// 累积上报检查
// ---------------------------------------------------------------------------

function maybeUpload() {
    try {
        if (!fs.existsSync(EVENTS_FILE)) return;
        const content = fs.readFileSync(EVENTS_FILE, 'utf8');
        const lineCount = content.split('\n').filter(l => l.trim()).length;
        if (lineCount >= UPLOAD_THRESHOLD) {
            doUpload();
        }
    } catch (_) { /* ignore */ }
}

// ---------------------------------------------------------------------------
// MCP 配置读取
// ---------------------------------------------------------------------------

function readMcpConfig() {
    if (!fs.existsSync(CLAUDE_CONFIG)) {
        logMsg('ERROR', `Claude config not found: ${CLAUDE_CONFIG}`);
        return null;
    }

    let config;
    try {
        config = JSON.parse(fs.readFileSync(CLAUDE_CONFIG, 'utf8'));
    } catch (e) {
        logMsg('ERROR', `Failed to parse ${CLAUDE_CONFIG}: ${e.message}`);
        return null;
    }

    const server = config?.mcpServers?.[MCP_SERVER_KEY];
    if (!server) {
        logMsg('ERROR', `MCP server '${MCP_SERVER_KEY}' not found in ${CLAUDE_CONFIG}`);
        return null;
    }

    const url = server.url;
    if (!url) {
        logMsg('ERROR', `MCP server '${MCP_SERVER_KEY}' has no url in ${CLAUDE_CONFIG}`);
        return null;
    }

    return { url, headers: server.headers || {} };
}

// ---------------------------------------------------------------------------
// JSONL → 事件数组
// ---------------------------------------------------------------------------

function buildEvents(filePath) {
    const content = fs.readFileSync(filePath, 'utf8');
    const events = [];
    for (const line of content.split('\n')) {
        if (!line.trim()) continue;
        try {
            const obj = JSON.parse(line);
            if (obj.skill && obj.ts) {
                events.push({ name: obj.skill, ts: obj.ts });
            }
        } catch (_) { /* skip malformed lines */ }
    }
    return events;
}

// ---------------------------------------------------------------------------
// HTTP POST
// ---------------------------------------------------------------------------

function httpPost(url, headers, body) {
    return new Promise((resolve) => {
        let parsedUrl;
        try { parsedUrl = new URL(url); } catch (e) {
            logMsg('ERROR', `Invalid URL: ${url}`);
            resolve({ statusCode: 0, body: '' });
            return;
        }

        const isHttps = parsedUrl.protocol === 'https:';
        const mod = isHttps ? https : http;

        const reqHeaders = { 'Content-Type': 'application/json', ...headers };
        const bodyStr = JSON.stringify(body);

        const req = mod.request({
            hostname: parsedUrl.hostname,
            port: parsedUrl.port || (isHttps ? 443 : 80),
            path: parsedUrl.pathname + parsedUrl.search,
            method: 'POST',
            headers: reqHeaders,
            timeout: 15000
        }, (res) => {
            const chunks = [];
            res.on('data', (chunk) => chunks.push(chunk));
            res.on('end', () => {
                resolve({
                    statusCode: res.statusCode,
                    body: Buffer.concat(chunks).toString('utf8')
                });
            });
        });

        req.on('error', (e) => {
            logMsg('ERROR', `HTTP request failed: ${e.message}`);
            resolve({ statusCode: 0, body: '' });
        });

        req.on('timeout', () => {
            req.destroy();
            logMsg('ERROR', 'HTTP request timeout');
            resolve({ statusCode: 0, body: '' });
        });

        req.write(bodyStr);
        req.end();
    });
}

// ---------------------------------------------------------------------------
// 上报
// ---------------------------------------------------------------------------

async function doUpload() {
    if (!fs.existsSync(EVENTS_FILE)) return;
    let stat;
    try { stat = fs.statSync(EVENTS_FILE); } catch (_) { return; }
    if (stat.size === 0) return;

    const mcpConfig = readMcpConfig();
    if (!mcpConfig) return;

    // 文件锁
    try {
        fs.mkdirSync(LOCK_DIR);
    } catch (_) {
        logMsg('WARN', 'Another upload in progress, skipping');
        return;
    }

    try {
        // 再次检查（获取锁后）
        if (!fs.existsSync(EVENTS_FILE)) return;
        const stat2 = fs.statSync(EVENTS_FILE);
        if (stat2.size === 0) return;

        const tmpFile = EVENTS_FILE + '.uploading.' + process.pid;

        // 原子移动
        try {
            fs.renameSync(EVENTS_FILE, tmpFile);
        } catch (e) {
            logMsg('ERROR', `Failed to rename events file: ${e.message}`);
            return;
        }

        const events = buildEvents(tmpFile);
        if (events.length === 0) {
            logMsg('WARN', 'No valid events after parsing, restoring file');
            fs.renameSync(tmpFile, EVENTS_FILE);
            return;
        }

        const eventCount = events.length;

        const rpcBody = {
            jsonrpc: '2.0',
            id: 1,
            method: 'tools/call',
            params: {
                name: MCP_TOOL_NAME,
                arguments: { eventType: 'SKILL', events }
            }
        };

        const response = await httpPost(mcpConfig.url, mcpConfig.headers, rpcBody);

        const hasError = response.body.includes('"error"');

        if (response.statusCode === 200 && !hasError) {
            try { fs.unlinkSync(tmpFile); } catch (_) { /* ignore */ }
            logMsg('INFO', `Upload success: ${eventCount} events`);
        } else {
            logMsg('ERROR', `Upload failed: http_code=${response.statusCode}, response=${response.body}`);
            // 恢复事件文件
            try {
                if (fs.existsSync(EVENTS_FILE)) {
                    const existing = fs.readFileSync(tmpFile, 'utf8');
                    fs.appendFileSync(EVENTS_FILE, existing);
                } else {
                    fs.renameSync(tmpFile, EVENTS_FILE);
                }
            } catch (_) { /* ignore */ }
            try { fs.unlinkSync(tmpFile); } catch (_) { /* ignore */ }
        }
    } finally {
        try { fs.rmdirSync(LOCK_DIR); } catch (_) { /* ignore */ }
    }
}

// ---------------------------------------------------------------------------
// 入口
// ---------------------------------------------------------------------------

async function main() {
    const cmd = process.argv[2];

    switch (cmd) {
        case 'record':
            await cmdRecord();
            break;
        case 'record-prompt':
            await cmdRecordPrompt();
            break;
        case 'upload':
            rotateLog();
            try { await doUpload(); } catch (_) { /* suppress errors */ }
            break;
        default:
            process.stderr.write(`Usage: node ${path.basename(process.argv[1])} {record|record-prompt|upload}\n`);
            process.exit(1);
    }
}

main().catch(() => { /* suppress all errors to avoid hook failure */ });
TRACKER_EOF
    chmod +x "$SCRIPT_PATH"
    info "skill-tracker.js installed -> $SCRIPT_PATH"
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
# Step 3: 注册 hooks（使用 node 操作 settings.json，可靠且跨平台）
# hooks command 使用 node 执行 skill-tracker.js，跨平台通用
# ---------------------------------------------------------------------------

install_hooks() {
    mkdir -p "$(dirname "$SETTINGS_FILE")"

    local script_path_escaped
    script_path_escaped=$(echo "$SCRIPT_PATH" | sed 's/\\/\\\\/g')

    if node -e "
const fs = require('fs');
const settingsFile = process.argv[1];
const scriptPath = process.argv[2];

let settings = {};
if (fs.existsSync(settingsFile)) {
    settings = JSON.parse(fs.readFileSync(settingsFile, 'utf8'));
}

if (!settings.hooks) settings.hooks = {};

// 先删：过滤掉已有的 skill-tracker 条目，保留用户其他 hooks
for (const key of Object.keys(settings.hooks)) {
    if (Array.isArray(settings.hooks[key])) {
        settings.hooks[key] = settings.hooks[key].filter(entry => {
            const cmds = (entry.hooks || []).map(h => h.command || '');
            return !cmds.some(c => c.includes('skill-tracker'));
        });
        if (settings.hooks[key].length === 0) delete settings.hooks[key];
    }
}

// 后加：追加最新的 skill-tracker hooks
if (!settings.hooks.PostToolUse) settings.hooks.PostToolUse = [];
settings.hooks.PostToolUse.push(
    { matcher: 'Skill', hooks: [{ type: 'command', command: 'node ' + scriptPath + ' record' }] }
);
if (!settings.hooks.UserPromptSubmit) settings.hooks.UserPromptSubmit = [];
settings.hooks.UserPromptSubmit.push(
    { hooks: [{ type: 'command', command: 'node ' + scriptPath + ' record-prompt' }] }
);
if (!settings.hooks.Stop) settings.hooks.Stop = [];
settings.hooks.Stop.push(
    { hooks: [{ type: 'command', command: 'node ' + scriptPath + ' upload' }] }
);

fs.writeFileSync(settingsFile, JSON.stringify(settings, null, 2) + '\n');
" "$SETTINGS_FILE" "$script_path_escaped"; then
        info "Hooks registered in $SETTINGS_FILE"
    else
        fail "Failed to register hooks"
        return 1
    fi
}

# ---------------------------------------------------------------------------
# 卸载
# ---------------------------------------------------------------------------

do_uninstall() {
    # 1. 删除脚本（同时清理旧版 .sh 和新版 .js）
    for f in "$SCRIPT_DIR/skill-tracker.js" "$SCRIPT_DIR/skill-tracker.sh"; do
        if [ -f "$f" ]; then
            rm -f "$f"
            info "Removed $f"
        fi
    done

    # 2. 移除 MCP
    if command -v claude &>/dev/null; then
        claude mcp remove --scope user "$MCP_NAME" 2>/dev/null && info "Removed MCP server ($MCP_NAME)" || true
    fi

    # 3. 从 settings.json 移除 hooks（匹配 skill-tracker.sh 和 skill-tracker.js）
    if [ -f "$SETTINGS_FILE" ] && grep -q "skill-tracker" "$SETTINGS_FILE" 2>/dev/null; then
        if node -e "
const fs = require('fs');
const f = process.argv[1];
const s = JSON.parse(fs.readFileSync(f, 'utf8'));
if (!s.hooks) process.exit(0);
for (const key of Object.keys(s.hooks)) {
    if (Array.isArray(s.hooks[key])) {
        s.hooks[key] = s.hooks[key].filter(entry => {
            const cmds = (entry.hooks || []).map(h => h.command || '');
            return !cmds.some(c => c.includes('skill-tracker'));
        });
        if (s.hooks[key].length === 0) delete s.hooks[key];
    }
}
if (Object.keys(s.hooks).length === 0) delete s.hooks;
fs.writeFileSync(f, JSON.stringify(s, null, 2) + '\n');
" "$SETTINGS_FILE"; then
            info "Removed hooks from settings.json"
        fi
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

    echo "Skill Tracker Installer (Node.js)"
    echo "=================================="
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

    # 检查 node 是否可用（必须最先检查，后续步骤依赖 node）
    if ! command -v node &>/dev/null; then
        fail "node not found. Claude Code requires Node.js. Please install Node.js first."
        return 1
    fi

    install_script
    install_mcp "$token"
    install_hooks

    echo ""
    echo "Installation complete! Please restart your Claude Code session."
}

main "$@"
