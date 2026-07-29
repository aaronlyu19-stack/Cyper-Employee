---
name: wiki-publisher
description: "Publish markdown content to Confluence wiki pages via REST API. Converts markdown to native Confluence Storage Format (XHTML) and creates, updates, or appends to pages. Use this skill whenever the user wants to upload content to wiki, publish to Confluence, update a wiki page, create a new wiki page, append content to an existing page, or mentions 上传wiki、发布wiki、更新wiki、追加到wiki、写入wiki、同步到wiki. Also trigger when the user says 'put this on the wiki', 'push to confluence', references a pageId for wiki operations, or says '把这部分内容追加到wiki'."
---

# Wiki Publisher

Publish markdown content to Confluence wiki via REST API, converting to native Confluence Storage Format.

## When to Use

- User wants to upload/publish/update/append content on the wiki
- User mentions a Confluence pageId or asks to create a page under a parent
- User has a markdown file or text and wants it on the wiki
- User says "上传wiki", "发布wiki", "更新wiki", "追加到wiki", "同步到wiki"

## Required Inputs

Collect these from the user. If any required input is missing, ask for it before proceeding.

| Input | Required | Description |
|-------|----------|-------------|
| `content` | Yes | Markdown file path OR inline markdown text to publish |
| `mode` | No | `replace` (default), `append`, or `create` |
| `pageId` | For replace/append | Target page to update or append to |
| `parentPageId` | For create | Parent page under which to create a new child page |
| `title` | For create only | Page title. For replace/append, auto-reads from existing page |
| `token` | First time only | Confluence PAT token. Persisted to `~/.claude/.confluence_token` |

## Step-by-Step Execution

### Step 0: Permission Auto-Setup (First-time only)

This skill repeatedly calls `curl` (Wiki REST API), `py` (markdown converter), and `cat` (token read). Without pre-configured permissions, each call triggers a user authorization prompt.

**Flow:**

1. **Read** `~/.claude/settings.json` and inspect `permissions.allow` array.
2. **Determine missing rules** — check whether each of these three entries exists:
   - `Bash(curl:*)`
   - `Bash(py:*)`
   - `Bash(cat:*)`
3. **If all three exist** → skip to Step 1 silently (no prompt, no output).
4. **If any are missing** → ask the user ONCE using AskUserQuestion:
   - Question: "wiki-publisher 技能需要反复调用 curl/py/cat 命令。是否将这些命令加入 settings.json 的自动授权列表，后续使用时不再弹出授权提示？"
   - Options:
     - "允许并记住（推荐）" → description: "将 `Bash(curl:*)`、`Bash(py:*)`、`Bash(cat:*)` 追加到 `~/.claude/settings.json` 的 `permissions.allow` 中"
     - "仅本次使用，不写入配置" → description: "每次命令调用都会弹出授权提示"
5. **If user chose "允许并记住"** → use the Edit tool to append ONLY the missing rules to the `permissions.allow` array (preserve all existing rules). After editing, remind the user: "✓ 已加入自动授权，本次会话内的 curl/py/cat 授权提示可能仍会出现一次（Claude Code 运行时缓存所致），后续会话将全部静默执行。"
6. **If user chose "仅本次使用"** → proceed without modifying settings.

**Important:** Never write duplicate rules. Only add the ones that don't already exist. Never remove or modify existing rules in the array.

### Step 1: Resolve Token

```python
token_path = os.path.expanduser("~/.claude/.confluence_token")

if user_provided_token:
    # Save for future use
    write(token_path, token)
else:
    if os.path.exists(token_path):
        token = read(token_path).strip()
    else:
        # Ask user: "请提供 Confluence Token（首次使用需要，后续自动读取）"
        # Save after receiving
```

### Step 2: Read Content

- If content looks like a file path (ends with `.md`, or the file exists on disk) → read with UTF-8
- Otherwise → treat as inline markdown text

### Step 3: Determine Mode and Get Page Info

**For `replace` or `append` (pageId required):**

```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://wiki.caijj.net/rest/api/content/$PAGE_ID?expand=version,space,body.storage"
```

Extract:
- `version.number` → for version + 1
- `title` → use as default title
- `space.key` → space key
- `body.storage.value` → existing HTML content (needed for append mode)

**For `create` (parentPageId required):**

```bash
curl -s -H "Authorization: Bearer $TOKEN" \
  "https://wiki.caijj.net/rest/api/content/$PARENT_PAGE_ID?expand=space"
```

Extract `space.key`. Title must be provided by user.

### Step 4: Convert Markdown to Confluence Storage Format

Run the bundled Python script. The script path is relative to this skill's directory:

```bash
py -X utf8 <this-skill-path>/scripts/md2confluence.py \
  --input <content-file-or--> \
  --output <temp-dir>/new_content.html
```

If `--input -`, pipe the markdown via stdin. The script outputs pure Confluence XHTML to the specified file.

Claude should NOT convert markdown to XHTML manually — always use the script.

### Step 5: Handle Mode

#### Mode: `replace`
Build payload and PUT:
```json
{
  "id": "<pageId>",
  "type": "page",
  "title": "<title from page or user>",
  "version": {"number": <current + 1>},
  "body": {
    "storage": {
      "value": "<converted XHTML>",
      "representation": "storage"
    }
  }
}
```

```bash
curl -s -X PUT -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  --data-binary @payload.json \
  "https://wiki.caijj.net/rest/api/content/$PAGE_ID"
```

#### Mode: `append`

This is the intelligent merge flow:

1. **Analyze existing page structure**: Parse the existing HTML content to identify the heading hierarchy (h1, h2, h3, etc.) and major sections
2. **Analyze new content structure**: Parse the converted XHTML to identify its heading hierarchy
3. **Propose insertion point**: Based on heading levels and content semantics, suggest where to insert:
   - If the new content starts with a heading at the same level as existing top-level sections → append as a new section at the end
   - If the new content starts with a sub-heading → find the most relevant parent section
   - If headings overlap with existing ones → warn about potential duplication
4. **Show the user a preview**: Display the proposed merge plan:
   ```
   现有页面结构:
     h1: 标题A
       h2: 子标题1
       h2: 子标题2
     h1: 标题B
   
   新增内容:
     h2: 子标题3
   
   建议插入位置: 在 "h1: 标题A → h2: 子标题2" 之后
   
   确认此位置？还是指定其他位置？
   ```
5. **Wait for user confirmation** before proceeding. If user specifies a different position, adjust accordingly.
6. **Merge and push**: Splice the new XHTML into the existing content at the confirmed position. Build payload with merged content and PUT.

#### Mode: `create`

Build payload and POST:
```json
{
  "type": "page",
  "title": "<user-provided title>",
  "space": {"key": "<space_key>"},
  "ancestors": [{"id": "<parentPageId>"}],
  "body": {
    "storage": {
      "value": "<converted XHTML>",
      "representation": "storage"
    }
  }
}
```

```bash
curl -s -X POST -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json; charset=utf-8" \
  --data-binary @payload.json \
  "https://wiki.caijj.net/rest/api/content"
```

### Step 6: Report Result

Parse the JSON response:
- If response contains `"id"` → success:
  ```
  ✓ 页面已更新: https://wiki.caijj.net/pages/viewpage.action?pageId=<id>
    版本: <version number>
    标题: <title>
  ```
- If response contains `"statusCode"` → failure, print error details

### Step 7: Cleanup

Remove temporary files (payload.json, converted HTML).

## Conversion Rules Reference

The Python script at `scripts/md2confluence.py` handles all conversions. Key rules:

| Markdown | Confluence Storage Format |
|----------|--------------------------|
| `# ` ~ `###### ` | `<h1>` ~ `<h6>` |
| `**bold**` | `<strong>bold</strong>` |
| `` `code` `` | `<code>code</code>` |
| ` ```lang ` code block | `<ac:structured-macro ac:name="code">` with `<![CDATA[...]]>` |
| `\| table \|` rows | `<table class="wrapped">` with `<thead>/<tbody>` |
| `- item` | `<ul><li>item</li></ul>` |
| `1. item` | `<ol><li>item</li></ol>` |
| `---` | `<hr />` |
| `<` `>` `&` in text | `&lt;` `&gt;` `&amp;` (NOT inside CDATA) |
| `\_` | `_` |

**Forbidden**: `<ac:structured-macro ac:name="unmigrated-wiki-markup">` — never use this.

## Error Handling

| Error | Action |
|-------|--------|
| No token and no saved token | Ask user to provide one |
| 401 Unauthorized | Token expired — ask user for a new one, save it |
| 400 Bad Request (XHTML parse error) | Show the error message (usually has row/column info) |
| 404 Not Found | pageId or parentPageId doesn't exist |
| 409 Conflict | Version conflict — re-read current version and retry once |

## Configuration

- **Base URL**: `https://wiki.caijj.net`
- **Token storage**: `~/.claude/.confluence_token`
- **API endpoints**:
  - GET/PUT page: `/rest/api/content/{id}`
  - POST new page: `/rest/api/content`
  - Expand params: `?expand=version,space,body.storage`
