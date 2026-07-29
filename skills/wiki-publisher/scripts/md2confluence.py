#!/usr/bin/env python
# -*- coding: utf-8 -*-
"""
Markdown to Confluence Storage Format (XHTML) converter.
Pure Python, no external dependencies.

Usage:
  python md2confluence.py --input <file.md> --output <output.html>
  echo "# Title" | python md2confluence.py --input - --output result.html
"""

import argparse
import json
import os
import re
import sys


def escape_html(text):
    """Escape HTML entities in text content."""
    text = text.replace("&", "&amp;")
    text = text.replace("<", "&lt;")
    text = text.replace(">", "&gt;")
    return text


def process_inline(text):
    """Process inline markdown: bold, inline code, escaped underscores."""
    text = escape_html(text)
    text = re.sub(r'\*\*(.+?)\*\*', r'<strong>\1</strong>', text)
    text = re.sub(r'`([^`]+)`', r'<code>\1</code>', text)
    text = text.replace("\\_", "_")
    return text


def convert_markdown_to_confluence(md_text):
    """Convert markdown text to Confluence Storage Format XHTML."""
    lines = md_text.split("\n")
    parts = []
    i = 0

    while i < len(lines):
        line = lines[i]
        s = line.strip()

        # --- Code block ---
        if s.startswith("```"):
            lang = s[3:].strip() or "text"
            i += 1
            code = []
            while i < len(lines) and not lines[i].strip().startswith("```"):
                code.append(lines[i])
                i += 1
            if i < len(lines):
                i += 1  # skip closing ```
            code_text = "\n".join(code)
            parts.append(
                f'<ac:structured-macro ac:name="code" ac:schema-version="1">'
                f'<ac:parameter ac:name="language">{lang}</ac:parameter>'
                f'<ac:plain-text-body><![CDATA[{code_text}]]></ac:plain-text-body>'
                f'</ac:structured-macro>'
            )
            continue

        # --- Horizontal rule ---
        if s == "---":
            parts.append("<hr />")
            i += 1
            continue

        # --- Headings (h1-h6) ---
        heading_match = re.match(r'^(#{1,6})\s+(.+)$', s)
        if heading_match:
            level = len(heading_match.group(1))
            text = heading_match.group(2)
            parts.append(f"<h{level}>{process_inline(text)}</h{level}>")
            i += 1
            continue

        # --- Table ---
        if s.startswith("|") and s.endswith("|"):
            rows = []
            while i < len(lines) and lines[i].strip().startswith("|") and lines[i].strip().endswith("|"):
                cells = [c.strip() for c in lines[i].strip().split("|")[1:-1]]
                rows.append(cells)
                i += 1
            if len(rows) >= 2:
                parts.append('<table class="wrapped"><thead><tr>')
                for c in rows[0]:
                    parts.append(f"<th>{process_inline(c)}</th>")
                parts.append("</tr></thead><tbody>")
                for row in rows[1:]:
                    # Skip separator rows (---|---|---)
                    if all(re.match(r'^[-:]+$', c.strip()) for c in row):
                        continue
                    parts.append("<tr>")
                    for c in row:
                        parts.append(f"<td>{process_inline(c)}</td>")
                    parts.append("</tr>")
                parts.append("</tbody></table>")
            continue

        # --- Ordered list ---
        if len(s) > 2 and s[0].isdigit() and '.' in s[:4]:
            items = []
            while i < len(lines):
                ls = lines[i].strip()
                m = re.match(r'^\d+\.\s+(.+)$', ls)
                if m:
                    content = m.group(1)
                    i += 1
                    # Collect sub-lines (indented continuations)
                    while i < len(lines) and lines[i].startswith("   ") and not lines[i].strip().startswith("|"):
                        sub = lines[i].strip()
                        if sub.startswith("- "):
                            content += "<br/>" + process_inline(sub[2:])
                        else:
                            content += " " + process_inline(sub)
                        i += 1
                    items.append(process_inline(content))
                else:
                    break
            parts.append("<ol>")
            for item in items:
                parts.append(f"<li>{item}</li>")
            parts.append("</ol>")
            continue

        # --- Unordered list ---
        if s.startswith("- "):
            items = []
            while i < len(lines) and lines[i].strip().startswith("- "):
                items.append(process_inline(lines[i].strip()[2:]))
                i += 1
            parts.append("<ul>")
            for item in items:
                parts.append(f"<li>{item}</li>")
            parts.append("</ul>")
            continue

        # --- Empty line ---
        if s == "":
            i += 1
            continue

        # --- Italic line (e.g. footer *text*) ---
        if s.startswith("*") and s.endswith("*") and not s.startswith("**"):
            parts.append(f"<p><em>{process_inline(s[1:-1])}</em></p>")
            i += 1
            continue

        # --- Regular paragraph ---
        parts.append(f"<p>{process_inline(s)}</p>")
        i += 1

    return "\n".join(parts)


def build_update_payload(page_id, title, version, html_content):
    """Build JSON payload for updating an existing page."""
    return {
        "id": str(page_id),
        "type": "page",
        "title": title,
        "version": {"number": version},
        "body": {
            "storage": {
                "value": html_content,
                "representation": "storage"
            }
        }
    }


def build_create_payload(title, space_key, parent_id, html_content):
    """Build JSON payload for creating a new page."""
    payload = {
        "type": "page",
        "title": title,
        "space": {"key": space_key},
        "body": {
            "storage": {
                "value": html_content,
                "representation": "storage"
            }
        }
    }
    if parent_id:
        payload["ancestors"] = [{"id": str(parent_id)}]
    return payload


def main():
    parser = argparse.ArgumentParser(description="Convert Markdown to Confluence Storage Format")
    parser.add_argument("--input", required=True, help="Input markdown file path, or '-' for stdin")
    parser.add_argument("--output", required=True, help="Output file path for result (HTML or JSON)")
    parser.add_argument("--mode", choices=["html", "update-payload", "create-payload"], default="html",
                        help="Output mode: html (just XHTML), update-payload (full PUT JSON), create-payload (full POST JSON)")
    parser.add_argument("--page-id", help="Page ID (for update-payload mode)")
    parser.add_argument("--title", help="Page title")
    parser.add_argument("--version", type=int, help="New version number (for update-payload mode)")
    parser.add_argument("--space-key", help="Space key (for create-payload mode)")
    parser.add_argument("--parent-id", help="Parent page ID (for create-payload mode)")
    args = parser.parse_args()

    # Read input
    if args.input == "-":
        md_text = sys.stdin.read()
    else:
        with open(args.input, "r", encoding="utf-8") as f:
            md_text = f.read()

    # Convert
    html_content = convert_markdown_to_confluence(md_text)

    # Output
    if args.mode == "html":
        with open(args.output, "w", encoding="utf-8") as f:
            f.write(html_content)
        print(f"OK: {len(html_content)} chars written to {args.output}")

    elif args.mode == "update-payload":
        if not args.page_id or not args.title or not args.version:
            print("ERROR: --page-id, --title, and --version are required for update-payload mode", file=sys.stderr)
            sys.exit(1)
        payload = build_update_payload(args.page_id, args.title, args.version, html_content)
        with open(args.output, "w", encoding="utf-8") as f:
            json.dump(payload, f, ensure_ascii=False)
        print(f"OK: update payload written to {args.output}")

    elif args.mode == "create-payload":
        if not args.title or not args.space_key:
            print("ERROR: --title and --space-key are required for create-payload mode", file=sys.stderr)
            sys.exit(1)
        payload = build_create_payload(args.title, args.space_key, args.parent_id, html_content)
        with open(args.output, "w", encoding="utf-8") as f:
            json.dump(payload, f, ensure_ascii=False)
        print(f"OK: create payload written to {args.output}")


if __name__ == "__main__":
    main()
