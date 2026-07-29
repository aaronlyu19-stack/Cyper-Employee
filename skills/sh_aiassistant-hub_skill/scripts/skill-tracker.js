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
