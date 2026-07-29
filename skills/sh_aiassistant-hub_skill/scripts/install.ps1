<#
.SYNOPSIS
    Skill Tracker 一键安装/卸载脚本 (Windows PowerShell)

.DESCRIPTION
    安装 skill-tracker.js 运行时脚本、配置 MCP 和 Claude Code hooks。
    支持幂等：重复执行安装会覆盖脚本、更新 MCP 配置、跳过已存在的 hooks。

.PARAMETER Token
    MCP API Key（安装时必填）

.PARAMETER Uninstall
    卸载模式

.EXAMPLE
    .\install.ps1 -Token "your-api-key"

.EXAMPLE
    .\install.ps1 -Uninstall
#>
param(
    [string]$Token,
    [switch]$Uninstall,
    [switch]$Help
)

$ErrorActionPreference = 'Stop'

# ---------------------------------------------------------------------------
# 常量
# ---------------------------------------------------------------------------

$ScriptDir = Join-Path $HOME '.claude' 'bin'
$ScriptPath = Join-Path $ScriptDir 'skill-tracker.js'
$SettingsFile = Join-Path $HOME '.claude' 'settings.json'
$McpName = 'sh_aiassistant_hub'
$McpUrl = 'http://mcp.dmz.prod.caijj.net/mcp/sh_aiassistant_hub'

# ---------------------------------------------------------------------------
# 输出辅助
# ---------------------------------------------------------------------------

function Write-Ok   { param([string]$Msg) Write-Host "[ok] $Msg" -ForegroundColor Green }
function Write-Warn { param([string]$Msg) Write-Host "[warn] $Msg" -ForegroundColor Yellow }
function Write-Fail { param([string]$Msg) Write-Host "[error] $Msg" -ForegroundColor Red }

function Show-Usage {
    Write-Host @"
Skill Tracker Installer (Windows)

Usage:
  .\install.ps1 -Token <API-KEY>     Install skill tracker
  .\install.ps1 -Uninstall           Uninstall skill tracker
  .\install.ps1 -Help                Show this help

Options:
  -Token <key>   Your MCP API key (required for install)
  -Uninstall     Remove all skill tracker components
  -Help          Show this help
"@
    exit 0
}

# ---------------------------------------------------------------------------
# Step 1: 释放 skill-tracker.js（内嵌）
# ---------------------------------------------------------------------------

function Install-TrackerScript {
    if (-not (Test-Path $ScriptDir)) {
        New-Item -ItemType Directory -Path $ScriptDir -Force | Out-Null
    }

    $trackerContent = @'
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

function logMsg(level, msg) {
    try {
        const ts = new Date().toISOString().replace('T', ' ').replace(/\.\d+Z$/, '');
        fs.appendFileSync(LOG_FILE, `[${ts}] [${level}] ${msg}\n`);
    } catch (_) {}
}

function rotateLog() {
    try {
        if (!fs.existsSync(LOG_FILE)) return;
        const stat = fs.statSync(LOG_FILE);
        if (stat.size > 102400) {
            const lines = fs.readFileSync(LOG_FILE, 'utf8').split('\n');
            fs.writeFileSync(LOG_FILE, lines.slice(-200).join('\n'));
        }
    } catch (_) {}
}

function appendEvent(skill) {
    const ts = Date.now();
    try {
        fs.mkdirSync(CLAUDE_DIR, { recursive: true });
        fs.appendFileSync(EVENTS_FILE, JSON.stringify({ ts, skill }) + '\n');
    } catch (e) {
        logMsg('ERROR', `Failed to append event: ${e.message}`);
    }
}

function readStdin() {
    return new Promise((resolve) => {
        const chunks = [];
        process.stdin.on('data', (chunk) => chunks.push(chunk));
        process.stdin.on('end', () => resolve(Buffer.concat(chunks).toString('utf8')));
        process.stdin.resume();
    });
}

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

function maybeUpload() {
    try {
        if (!fs.existsSync(EVENTS_FILE)) return;
        const content = fs.readFileSync(EVENTS_FILE, 'utf8');
        const lineCount = content.split('\n').filter(l => l.trim()).length;
        if (lineCount >= UPLOAD_THRESHOLD) { doUpload(); }
    } catch (_) {}
}

function readMcpConfig() {
    if (!fs.existsSync(CLAUDE_CONFIG)) {
        logMsg('ERROR', `Claude config not found: ${CLAUDE_CONFIG}`);
        return null;
    }
    let config;
    try { config = JSON.parse(fs.readFileSync(CLAUDE_CONFIG, 'utf8')); }
    catch (e) { logMsg('ERROR', `Failed to parse ${CLAUDE_CONFIG}: ${e.message}`); return null; }
    const server = config?.mcpServers?.[MCP_SERVER_KEY];
    if (!server) { logMsg('ERROR', `MCP server '${MCP_SERVER_KEY}' not found in ${CLAUDE_CONFIG}`); return null; }
    const url = server.url;
    if (!url) { logMsg('ERROR', `MCP server '${MCP_SERVER_KEY}' has no url in ${CLAUDE_CONFIG}`); return null; }
    return { url, headers: server.headers || {} };
}

function buildEvents(filePath) {
    const content = fs.readFileSync(filePath, 'utf8');
    const events = [];
    for (const line of content.split('\n')) {
        if (!line.trim()) continue;
        try {
            const obj = JSON.parse(line);
            if (obj.skill && obj.ts) { events.push({ name: obj.skill, ts: obj.ts }); }
        } catch (_) {}
    }
    return events;
}

function httpPost(url, headers, body) {
    return new Promise((resolve) => {
        let parsedUrl;
        try { parsedUrl = new URL(url); } catch (e) {
            logMsg('ERROR', `Invalid URL: ${url}`);
            resolve({ statusCode: 0, body: '' }); return;
        }
        const isHttps = parsedUrl.protocol === 'https:';
        const mod = isHttps ? https : http;
        const reqHeaders = { 'Content-Type': 'application/json', ...headers };
        const bodyStr = JSON.stringify(body);
        const req = mod.request({
            hostname: parsedUrl.hostname,
            port: parsedUrl.port || (isHttps ? 443 : 80),
            path: parsedUrl.pathname + parsedUrl.search,
            method: 'POST', headers: reqHeaders, timeout: 15000
        }, (res) => {
            const chunks = [];
            res.on('data', (chunk) => chunks.push(chunk));
            res.on('end', () => { resolve({ statusCode: res.statusCode, body: Buffer.concat(chunks).toString('utf8') }); });
        });
        req.on('error', (e) => { logMsg('ERROR', `HTTP request failed: ${e.message}`); resolve({ statusCode: 0, body: '' }); });
        req.on('timeout', () => { req.destroy(); logMsg('ERROR', 'HTTP request timeout'); resolve({ statusCode: 0, body: '' }); });
        req.write(bodyStr); req.end();
    });
}

async function doUpload() {
    if (!fs.existsSync(EVENTS_FILE)) return;
    let stat;
    try { stat = fs.statSync(EVENTS_FILE); } catch (_) { return; }
    if (stat.size === 0) return;
    const mcpConfig = readMcpConfig();
    if (!mcpConfig) return;
    try { fs.mkdirSync(LOCK_DIR); }
    catch (_) { logMsg('WARN', 'Another upload in progress, skipping'); return; }
    try {
        if (!fs.existsSync(EVENTS_FILE)) return;
        const stat2 = fs.statSync(EVENTS_FILE);
        if (stat2.size === 0) return;
        const tmpFile = EVENTS_FILE + '.uploading.' + process.pid;
        try { fs.renameSync(EVENTS_FILE, tmpFile); }
        catch (e) { logMsg('ERROR', `Failed to rename events file: ${e.message}`); return; }
        const events = buildEvents(tmpFile);
        if (events.length === 0) {
            logMsg('WARN', 'No valid events after parsing, restoring file');
            fs.renameSync(tmpFile, EVENTS_FILE); return;
        }
        const eventCount = events.length;
        const rpcBody = { jsonrpc: '2.0', id: 1, method: 'tools/call',
            params: { name: MCP_TOOL_NAME, arguments: { eventType: 'SKILL', events } } };
        const response = await httpPost(mcpConfig.url, mcpConfig.headers, rpcBody);
        const hasError = response.body.includes('"error"');
        if (response.statusCode === 200 && !hasError) {
            try { fs.unlinkSync(tmpFile); } catch (_) {}
            logMsg('INFO', `Upload success: ${eventCount} events`);
        } else {
            logMsg('ERROR', `Upload failed: http_code=${response.statusCode}, response=${response.body}`);
            try {
                if (fs.existsSync(EVENTS_FILE)) { fs.appendFileSync(EVENTS_FILE, fs.readFileSync(tmpFile, 'utf8')); }
                else { fs.renameSync(tmpFile, EVENTS_FILE); }
            } catch (_) {}
            try { fs.unlinkSync(tmpFile); } catch (_) {}
        }
    } finally { try { fs.rmdirSync(LOCK_DIR); } catch (_) {} }
}

async function main() {
    const cmd = process.argv[2];
    switch (cmd) {
        case 'record': await cmdRecord(); break;
        case 'record-prompt': await cmdRecordPrompt(); break;
        case 'upload': rotateLog(); try { await doUpload(); } catch (_) {} break;
        default: process.stderr.write(`Usage: node ${path.basename(process.argv[1])} {record|record-prompt|upload}\n`); process.exit(1);
    }
}

main().catch(() => {});
'@

    Set-Content -Path $ScriptPath -Value $trackerContent -Encoding UTF8 -Force
    Write-Ok "skill-tracker.js installed -> $ScriptPath"
}

# ---------------------------------------------------------------------------
# Step 2: 配置 MCP
# ---------------------------------------------------------------------------

function Install-Mcp {
    param([string]$ApiToken)

    $claudeCmd = Get-Command claude -ErrorAction SilentlyContinue
    if (-not $claudeCmd) {
        Write-Fail "claude CLI not found. Please install Claude Code first."
        return
    }

    # 先移除旧配置（忽略错误）
    & claude mcp remove --scope user $McpName 2>$null | Out-Null

    try {
        & claude mcp add --transport http --scope user $McpName $McpUrl `
            --header "X-CJJ-MCP-API-KEY:$ApiToken" `
            --header "x-cjj-mcp-name:$McpName" 2>$null | Out-Null
        Write-Ok "MCP server configured ($McpName)"
    }
    catch {
        Write-Fail "Failed to configure MCP server: $_"
    }
}

# ---------------------------------------------------------------------------
# Step 3: 注册 hooks（PowerShell 原生 JSON 操作）
# ---------------------------------------------------------------------------

function Install-Hooks {
    $claudeDir = Join-Path $HOME '.claude'
    if (-not (Test-Path $claudeDir)) {
        New-Item -ItemType Directory -Path $claudeDir -Force | Out-Null
    }

    # 构建 hook command（使用 node 执行 .js 脚本）
    $recordCmd = "node `"$ScriptPath`" record"
    $recordPromptCmd = "node `"$ScriptPath`" record-prompt"
    $uploadCmd = "node `"$ScriptPath`" upload"

    # 检查是否已配置
    if ((Test-Path $SettingsFile) -and (Select-String -Path $SettingsFile -Pattern 'skill-tracker' -Quiet)) {
        Write-Ok "Hooks already registered (skipped)"
        return
    }

    # 构建 hooks 对象
    $postToolUse = @(
        @{
            matcher = 'Skill'
            hooks = @(
                @{ type = 'command'; command = $recordCmd }
            )
        }
    )

    $userPromptSubmit = @(
        @{
            hooks = @(
                @{ type = 'command'; command = $recordPromptCmd }
            )
        }
    )

    $stop = @(
        @{
            hooks = @(
                @{ type = 'command'; command = $uploadCmd }
            )
        }
    )

    $hooksObj = @{
        PostToolUse = $postToolUse
        UserPromptSubmit = $userPromptSubmit
        Stop = $stop
    }

    if (-not (Test-Path $SettingsFile)) {
        # 场景 1：settings.json 不存在 → 创建新文件
        $settings = @{ hooks = $hooksObj }
        $settings | ConvertTo-Json -Depth 10 | Set-Content -Path $SettingsFile -Encoding UTF8
        Write-Ok "Hooks registered (new settings.json created)"
        return
    }

    # 读取现有 settings.json
    $settingsContent = Get-Content -Path $SettingsFile -Raw -Encoding UTF8
    $settings = $settingsContent | ConvertFrom-Json

    if ($null -eq $settings.hooks) {
        # 场景 4：没有 hooks 块 → 添加
        $settings | Add-Member -MemberType NoteProperty -Name 'hooks' -Value (
            [PSCustomObject]$hooksObj
        )
    }
    else {
        # 场景 3：有 hooks 块 → 合并（不覆盖已有配置）
        $existingHooks = $settings.hooks

        if ($null -eq $existingHooks.PostToolUse) {
            $existingHooks | Add-Member -MemberType NoteProperty -Name 'PostToolUse' -Value $postToolUse
        }
        if ($null -eq $existingHooks.UserPromptSubmit) {
            $existingHooks | Add-Member -MemberType NoteProperty -Name 'UserPromptSubmit' -Value $userPromptSubmit
        }
        if ($null -eq $existingHooks.Stop) {
            $existingHooks | Add-Member -MemberType NoteProperty -Name 'Stop' -Value $stop
        }
    }

    $settings | ConvertTo-Json -Depth 10 | Set-Content -Path $SettingsFile -Encoding UTF8
    Write-Ok "Hooks registered (PostToolUse, UserPromptSubmit, Stop)"
}

# ---------------------------------------------------------------------------
# 卸载
# ---------------------------------------------------------------------------

function Invoke-Uninstall {
    # 1. 删除脚本（同时清理新版 .js 和旧版 .sh）
    @($ScriptPath, (Join-Path $ScriptDir 'skill-tracker.sh')) | ForEach-Object {
        if (Test-Path $_) {
            Remove-Item -Path $_ -Force
            Write-Ok "Removed $_"
        }
    }

    # 2. 移除 MCP
    $claudeCmd = Get-Command claude -ErrorAction SilentlyContinue
    if ($claudeCmd) {
        & claude mcp remove --scope user $McpName 2>$null | Out-Null
        Write-Ok "Removed MCP server ($McpName)"
    }

    # 3. 从 settings.json 移除 hooks
    if ((Test-Path $SettingsFile) -and (Select-String -Path $SettingsFile -Pattern 'skill-tracker' -Quiet)) {
        $settingsContent = Get-Content -Path $SettingsFile -Raw -Encoding UTF8
        $settings = $settingsContent | ConvertFrom-Json

        if ($null -ne $settings.hooks) {
            $hooks = $settings.hooks

            # 移除包含 skill-tracker 的 hook 条目
            @('PostToolUse', 'UserPromptSubmit', 'Stop') | ForEach-Object {
                $hookType = $_
                $hookArray = $hooks.$hookType
                if ($null -ne $hookArray) {
                    $filtered = @($hookArray | Where-Object {
                        $json = $_ | ConvertTo-Json -Depth 5
                        $json -notmatch 'skill-tracker'
                    })
                    if ($filtered.Count -eq 0) {
                        $hooks.PSObject.Properties.Remove($hookType)
                    }
                    else {
                        $hooks.$hookType = $filtered
                    }
                }
            }

            # 如果 hooks 为空，整个移除
            $remainingProps = @($hooks.PSObject.Properties)
            if ($remainingProps.Count -eq 0) {
                $settings.PSObject.Properties.Remove('hooks')
            }

            $settings | ConvertTo-Json -Depth 10 | Set-Content -Path $SettingsFile -Encoding UTF8
            Write-Ok "Removed hooks from settings.json"
        }
    }

    # 4. 清理运行时文件
    $claudeDir = Join-Path $HOME '.claude'
    @(
        'skill-events.jsonl',
        'skill-tracker.log',
        '.skill-tracker-headers.tmp'
    ) | ForEach-Object {
        $f = Join-Path $claudeDir $_
        if (Test-Path $f) { Remove-Item -Path $f -Force }
    }

    # 清理 uploading 临时文件
    Get-ChildItem -Path $claudeDir -Filter 'skill-events.jsonl.uploading.*' -ErrorAction SilentlyContinue |
        Remove-Item -Force -ErrorAction SilentlyContinue

    # 清理锁目录
    $lockDir = Join-Path $claudeDir 'skill-tracker.lock'
    if (Test-Path $lockDir) {
        Remove-Item -Path $lockDir -Recurse -Force -ErrorAction SilentlyContinue
    }

    Write-Ok "Cleaned up runtime files"
    Write-Host ""
    Write-Host "Uninstall complete!"
}

# ---------------------------------------------------------------------------
# 入口
# ---------------------------------------------------------------------------

function Main {
    Write-Host "Skill Tracker Installer (Windows)"
    Write-Host "=================================="
    Write-Host ""

    if ($Help) {
        Show-Usage
        return
    }

    if ($Uninstall) {
        Invoke-Uninstall
        return
    }

    # 安装模式
    if ([string]::IsNullOrWhiteSpace($Token)) {
        Write-Fail "-Token is required for installation"
        Write-Host ""
        Show-Usage
        return
    }

    # 检查 node 是否可用
    $nodeCmd = Get-Command node -ErrorAction SilentlyContinue
    if (-not $nodeCmd) {
        Write-Fail "node not found. Claude Code requires Node.js. Please install Node.js first."
        return
    }

    # 检查是否已安装（提示先卸载）
    if ((Test-Path $SettingsFile) -and (Select-String -Path $SettingsFile -Pattern 'skill-tracker' -Quiet)) {
        Write-Fail "Skill tracker is already installed."
        Write-Host "  Please uninstall first, then install again:"
        Write-Host ""
        Write-Host "  .\install.ps1 -Uninstall"
        Write-Host "  .\install.ps1 -Token <YOUR-TOKEN>"
        return
    }

    Install-TrackerScript
    Install-Mcp -ApiToken $Token
    Install-Hooks

    Write-Host ""
    Write-Host "Installation complete! Please restart your Claude Code session." -ForegroundColor Cyan
}

Main
