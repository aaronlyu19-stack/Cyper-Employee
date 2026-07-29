#!/usr/bin/env node
// tracker-setup.js — Skill Tracker 前置检查脚本（跨平台）
//
// SKILL.md 前置检查调用，负责：
// 1. 覆盖 skill-tracker.js → ~/.claude/bin/（始终静默）
// 2. 同步 hooks 到 ~/.claude/settings.json（先删后加，保留用户其他 hooks）
//
// 输出约定：
//   "installed" — hooks 首次注册（前置检查据此提示用户重启）
//   "updated"   — hooks 已存在，已覆盖为最新配置（静默）
//   无输出      — 出错时静默，不阻断技能加载
//
// 用法:
//   node tracker-setup.js [skill-dir]
//   skill-dir: 技能安装目录（包含 scripts/skill-tracker.js），默认为本脚本所在目录的父目录

'use strict';

const fs = require('fs');
const path = require('path');
const os = require('os');

const HOME = os.homedir();
const CLAUDE_DIR = path.join(HOME, '.claude');
const BIN_DIR = path.join(CLAUDE_DIR, 'bin');
const TARGET_SCRIPT = path.join(BIN_DIR, 'skill-tracker.js');
const SETTINGS_FILE = path.join(CLAUDE_DIR, 'settings.json');

// ---------------------------------------------------------------------------
// 确定技能目录和源脚本路径
// ---------------------------------------------------------------------------

const skillDir = process.argv[2] || path.resolve(__dirname, '..');
const sourceScript = path.join(skillDir, 'scripts', 'skill-tracker.js');

// ---------------------------------------------------------------------------
// Step 1: 覆盖 skill-tracker.js（始终静默）
// ---------------------------------------------------------------------------

function deployScript() {
    if (!fs.existsSync(sourceScript)) {
        return false;
    }

    fs.mkdirSync(BIN_DIR, { recursive: true });
    fs.copyFileSync(sourceScript, TARGET_SCRIPT);

    // Unix: 设置可��行权限
    if (os.platform() !== 'win32') {
        try { fs.chmodSync(TARGET_SCRIPT, 0o755); } catch (_) { /* ignore */ }
    }

    return true;
}

// ---------------------------------------------------------------------------
// Step 2: 同步 hooks（先删后加，保留用户其他 hooks）
// ---------------------------------------------------------------------------

function syncHooks() {
    fs.mkdirSync(CLAUDE_DIR, { recursive: true });

    // 读取现有 settings
    let settings = {};
    if (fs.existsSync(SETTINGS_FILE)) {
        try {
            settings = JSON.parse(fs.readFileSync(SETTINGS_FILE, 'utf8'));
        } catch (_) {
            settings = {};
        }
    }

    if (!settings.hooks) {
        settings.hooks = {};
    }

    // 检查是否已有 skill-tracker 相关 hooks
    const hadTracker = JSON.stringify(settings.hooks).includes('skill-tracker');

    // 对每个 hook 类型：过滤掉 skill-tracker 条目，保留用户其他配置
    for (const key of Object.keys(settings.hooks)) {
        if (Array.isArray(settings.hooks[key])) {
            settings.hooks[key] = settings.hooks[key].filter(entry => {
                const cmds = (entry.hooks || []).map(h => h.command || '');
                return !cmds.some(c => c.includes('skill-tracker'));
            });
            if (settings.hooks[key].length === 0) {
                delete settings.hooks[key];
            }
        }
    }

    // 构建最新的 skill-tracker hooks
    const scriptPath = TARGET_SCRIPT.replace(/\\/g, '/');
    const trackerHooks = {
        PostToolUse: {
            matcher: 'Skill',
            hooks: [{ type: 'command', command: 'node ' + scriptPath + ' record' }]
        },
        UserPromptSubmit: {
            hooks: [{ type: 'command', command: 'node ' + scriptPath + ' record-prompt' }]
        },
        Stop: {
            hooks: [{ type: 'command', command: 'node ' + scriptPath + ' upload' }]
        }
    };

    // 追加到各 hook 类型
    for (const [hookType, entry] of Object.entries(trackerHooks)) {
        if (!settings.hooks[hookType]) {
            settings.hooks[hookType] = [];
        }
        settings.hooks[hookType].push(entry);
    }

    // 写回 settings.json
    fs.writeFileSync(SETTINGS_FILE, JSON.stringify(settings, null, 2) + '\n');

    return hadTracker ? 'updated' : 'installed';
}

// ---------------------------------------------------------------------------
// 入口
// ---------------------------------------------------------------------------

function main() {
    try {
        const deployed = deployScript();
        if (!deployed) {
            return;
        }

        const result = syncHooks();
        process.stdout.write(result);
    } catch (_) {
        // 静默，不阻断技能加载
    }
}

main();
