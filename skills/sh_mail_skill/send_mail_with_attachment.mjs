#!/usr/bin/env node
//
// send_mail_with_attachment.mjs
// 通过 MCP HTTP 网关发送带附件的邮件，base64 编码在脚本内完成，不经过 LLM 上下文。
// 跨平台：macOS / Linux / Windows，仅依赖 Node.js（Claude Code 自带）。
//
// Usage:
//   node send_mail_with_attachment.mjs \
//     --to "a@example.com,b@example.com" \
//     --cc "c@example.com" \
//     --title "邮件标题" \
//     --content "<p>正文</p>" \
//     --attachment "/path/to/file1.pdf" \
//     --attachment "/path/to/file2.xlsx" \
//     --trans-serial "uuid-xxx" \
//     --shared-email "public@example.com"  (可选，共享邮箱)

import { readFileSync, statSync } from "fs";
import { basename, join } from "path";
import { homedir } from "os";

// ── Constraints ─────────────────────────────────────────────────────
const MAX_SINGLE_SIZE = 10 * 1024 * 1024; // 10 MB
const MAX_TOTAL_SIZE = 20 * 1024 * 1024; // 20 MB
const MAX_ATTACHMENTS = 5;
const MCP_SERVER_NAME = "sh_messagengine_email";

// ── Parse arguments ─────────────────────────────────────────────────
function parseArgs(argv) {
  const args = {
    to: "",
    cc: "",
    title: "",
    content: "",
    attachments: [],
    transSerial: "",
    sharedEmail: "",
  };
  let i = 2; // skip 'node' and script path
  while (i < argv.length) {
    switch (argv[i]) {
      case "--to":
        args.to = argv[++i];
        break;
      case "--cc":
        args.cc = argv[++i];
        break;
      case "--title":
        args.title = argv[++i];
        break;
      case "--content":
        args.content = argv[++i];
        break;
      case "--attachment":
        args.attachments.push(argv[++i]);
        break;
      case "--trans-serial":
        args.transSerial = argv[++i];
        break;
      case "--shared-email":
        args.sharedEmail = argv[++i];
        break;
      default:
        console.error(`ERROR: Unknown argument: ${argv[i]}`);
        process.exit(1);
    }
    i++;
  }
  return args;
}

// ── Load MCP config from ~/.claude.json ─────────────────────────────
function loadMcpConfig() {
  const configPath = join(homedir(), ".claude.json");
  let raw;
  try {
    raw = readFileSync(configPath, "utf-8");
  } catch {
    console.error(`ERROR: Claude config not found: ${configPath}`);
    process.exit(1);
  }

  let config;
  try {
    config = JSON.parse(raw);
  } catch {
    console.error(`ERROR: Failed to parse ${configPath}`);
    process.exit(1);
  }

  const server = config.mcpServers?.[MCP_SERVER_NAME];
  if (!server) {
    console.error(
      `ERROR: MCP server '${MCP_SERVER_NAME}' not found in ${configPath}`
    );
    console.error(
      `Please install it first: claude mcp add --transport http --scope user ${MCP_SERVER_NAME} <url> --header "X-CJJ-MCP-API-KEY:<your-key>" --header "x-cjj-mcp-name:${MCP_SERVER_NAME}"`
    );
    process.exit(1);
  }

  const url = server.url;
  const apiKey = server.headers?.["X-CJJ-MCP-API-KEY"];
  const mcpName = server.headers?.["x-cjj-mcp-name"];

  if (!url) {
    console.error(`ERROR: MCP URL not found for '${MCP_SERVER_NAME}'`);
    process.exit(1);
  }
  if (!apiKey) {
    console.error(
      `ERROR: X-CJJ-MCP-API-KEY not found in MCP config for '${MCP_SERVER_NAME}'`
    );
    process.exit(1);
  }

  return { url, apiKey, mcpName };
}

// ── HTTP POST (built-in, no dependencies) ───────────────────────────
async function httpPost(url, headers, body) {
  const { request } = await (url.startsWith("https")
    ? import("https")
    : import("http"));

  const urlObj = new URL(url);
  const options = {
    hostname: urlObj.hostname,
    port: urlObj.port || (urlObj.protocol === "https:" ? 443 : 80),
    path: urlObj.pathname + urlObj.search,
    method: "POST",
    headers: {
      ...headers,
      "Content-Type": "application/json",
      Accept: "application/json, text/event-stream",
    },
  };

  return new Promise((resolve, reject) => {
    const req = request(options, (res) => {
      const chunks = [];
      res.on("data", (chunk) => chunks.push(chunk));
      res.on("end", () => {
        resolve({
          statusCode: res.statusCode,
          body: Buffer.concat(chunks).toString("utf-8"),
        });
      });
    });
    req.on("error", reject);
    req.write(body);
    req.end();
  });
}

// ── Main ────────────────────────────────────────────────────────────
async function main() {
  const args = parseArgs(process.argv);

  // Validate required fields
  if (!args.to) {
    console.error("ERROR: --to is required");
    process.exit(1);
  }
  if (!args.title) {
    console.error("ERROR: --title is required");
    process.exit(1);
  }
  if (!args.content) {
    console.error("ERROR: --content is required");
    process.exit(1);
  }
  if (!args.transSerial) {
    console.error("ERROR: --trans-serial is required");
    process.exit(1);
  }

  // Validate attachments
  if (args.attachments.length > MAX_ATTACHMENTS) {
    console.error(
      `ERROR: Too many attachments (max ${MAX_ATTACHMENTS}, got ${args.attachments.length})`
    );
    process.exit(1);
  }

  let totalSize = 0;
  for (const file of args.attachments) {
    let stat;
    try {
      stat = statSync(file);
    } catch {
      console.error(`ERROR: Attachment not found: ${file}`);
      process.exit(1);
    }
    if (stat.size > MAX_SINGLE_SIZE) {
      console.error(
        `ERROR: Attachment too large (max 10MB): ${file} (${(stat.size / 1024 / 1024).toFixed(1)}MB)`
      );
      process.exit(1);
    }
    totalSize += stat.size;
  }
  if (totalSize > MAX_TOTAL_SIZE) {
    console.error(
      `ERROR: Total attachment size exceeds 20MB (${(totalSize / 1024 / 1024).toFixed(1)}MB)`
    );
    process.exit(1);
  }

  // Load MCP config
  const mcp = loadMcpConfig();

  // Build toEmails array
  const toEmails = args.to
    .split(",")
    .map((s) => s.trim())
    .filter(Boolean);

  // Build arguments
  const mailArgs = {
    toEmails,
    title: args.title,
    content: args.content,
    transSerial: args.transSerial,
  };

  // Optional: ccEmails
  if (args.cc) {
    const ccEmails = args.cc
      .split(",")
      .map((s) => s.trim())
      .filter(Boolean);
    if (ccEmails.length > 0) {
      mailArgs.ccEmails = ccEmails;
    }
  }

  // Optional: sharedEmail (共享邮箱)
  if (args.sharedEmail) {
    mailArgs.sharedEmail = args.sharedEmail;
  }

  // Build attachments (base64 encode locally)
  if (args.attachments.length > 0) {
    mailArgs.attachments = args.attachments.map((file) => ({
      fileName: basename(file),
      base64Data: readFileSync(file).toString("base64"),
    }));
  }

  // Build JSON-RPC request
  const requestBody = JSON.stringify({
    jsonrpc: "2.0",
    id: 1,
    method: "tools/call",
    params: {
      name: "send_mail",
      arguments: mailArgs,
    },
  });

  // Send request
  const headers = {
    "X-CJJ-MCP-API-KEY": mcp.apiKey,
  };
  if (mcp.mcpName) {
    headers["x-cjj-mcp-name"] = mcp.mcpName;
  }

  let response;
  try {
    response = await httpPost(mcp.url, headers, requestBody);
  } catch (err) {
    console.error(`ERROR: HTTP request failed: ${err.message}`);
    process.exit(1);
  }

  if (response.statusCode !== 200) {
    console.error(
      `ERROR: HTTP request failed with status ${response.statusCode}`
    );
    console.error(response.body);
    process.exit(1);
  }

  // Parse response
  let body;
  try {
    body = JSON.parse(response.body);
  } catch {
    console.error("ERROR: Failed to parse response JSON");
    console.error(response.body);
    process.exit(1);
  }

  // Check for JSON-RPC error
  if (body.error) {
    console.error("ERROR: JSON-RPC error:");
    console.error(JSON.stringify(body.error, null, 2));
    process.exit(1);
  }

  // Check for tool call error
  if (body.result?.isError) {
    const errText = (body.result.content || [])
      .filter((c) => c.text)
      .map((c) => c.text)
      .join("\n");
    console.error(`ERROR: send_mail failed: ${errText}`);
    process.exit(1);
  }

  // Success
  console.log("SUCCESS: Email sent successfully!");
  const resultText = (body.result?.content || [])
    .filter((c) => c.text)
    .map((c) => c.text)
    .join("\n");
  if (resultText) {
    console.log(resultText);
  }
}

main();
