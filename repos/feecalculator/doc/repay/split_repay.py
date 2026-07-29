#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
Split repay trial calculation sparkling rule config into smaller files,
following the lend split pattern.
Uses full JSON parsing for robustness and speed.
"""

import os
import json
import re

INPUT_FILE = 'C:/code/feecalculator/doc/repay/PF-20210527112529633-13.9.txt'
OUTPUT_DIR = 'C:/code/feecalculator/doc/repay/PF-13.9-split'

def safe_filename(name):
    """Make a safe filename from a node name."""
    if not name:
        return "unknown"
    name = str(name)
    name = name.replace(' ', '_').replace('/', '_').replace('\\', '_')
    name = name.replace(':', '_').replace('?', '').replace('*', '')
    name = name.replace('<', '').replace('>', '').replace('|', '')
    name = name.replace('"', '').replace("'", '')
    return name

def generate_node_md(node):
    """Generate markdown documentation for a single non-SUB_FLOW node."""
    lines = []
    name = node.get('nodeName', 'unknown')
    ntype = node.get('nodeType', '?')
    mode = node.get('executionMode', '?')

    lines.append(f"# {name}\n")
    lines.append(f"- 类型: `{ntype}`，执行模式: `{mode}`\n")

    rulesets = node.get('rulesetList', [])

    if not rulesets:
        lines.append("\n_(无规则配置)_\n")
    else:
        lines.append("\n## 规则详情\n")
        for rs in rulesets:
            rs_name = rs.get('rulesetName', '?')
            rs_mode = rs.get('executionMode', '?')
            lines.append(f"\n**规则集: {rs_name}** (mode={rs_mode})\n")

            rules = rs.get('ruleList', [])
            if rules:
                lines.append("| 规则 | 条件 | 动作 |")
                lines.append("|------|------|------|")
                for r in rules:
                    rname = r.get('ruleName', '?')
                    cond = r.get('condition', 'true')
                    if cond == 'true' or not cond:
                        cond = '无条件'
                    action = r.get('action', '')
                    # Clean up for table display
                    cond = cond.replace('\n', '<br/>').replace('|', '\\|')
                    action = action.replace('\n', '<br/>').replace('|', '\\|')
                    lines.append(f"| {rname} | `{cond}` | `{action}` |")

                    # If there's an elseAction
                    else_action = r.get('elseAction', '')
                    if else_action and else_action.strip():
                        else_action = else_action.replace('\n', '<br/>').replace('|', '\\|')
                        lines.append(f"| _(else)_ | | `{else_action}` |")
                lines.append("")

    return '\n'.join(lines)

def generate_subflow_md(parent_name, child_nodes, line_list):
    """Generate markdown for a SUB_FLOW node including mermaid flowchart."""
    md_lines = []
    md_lines.append(f"# {parent_name}\n")
    md_lines.append(f"- 类型: `SUB_FLOW`，执行模式: `ALL`")
    md_lines.append(f"- 子流程节点数: {len(child_nodes)}\n")

    # Build node key mapping
    key_to_idx = {}
    key_to_name = {}
    for i, n in enumerate(child_nodes):
        key = n.get('nodeKey', f'unknown_{i}')
        key_to_idx[key] = i
        key_to_name[key] = n.get('nodeName', f'node_{i}')

    # Generate mermaid flowchart
    md_lines.append("## 流程图\n")
    md_lines.append("```mermaid")
    md_lines.append("flowchart TD")

    for i, n in enumerate(child_nodes):
        name = n.get('nodeName', f'node_{i}')
        ntype = n.get('nodeType', '?')
        escaped_name = name.replace('"', "'")

        if ntype == 'START':
            md_lines.append(f'    N{i}(["{escaped_name}"])')
        elif ntype == 'SUB_FLOW':
            md_lines.append(f'    N{i}[["{escaped_name}"]]')
        elif ntype == 'SCRIPT':
            md_lines.append(f'    N{i}[/"{escaped_name}"\\]')
        elif n.get('executionMode') == 'EXCLUSIVE':
            md_lines.append(f'    N{i}{{"{escaped_name}"}}')
        else:
            md_lines.append(f'    N{i}["{escaped_name}"]')

    for li in line_list:
        source_key = li.get('sourceNodeKey')
        target_key = li.get('targetNodeKey')
        condition = li.get('condition')
        
        src_idx = key_to_idx.get(source_key, -1)
        tgt_idx = key_to_idx.get(target_key, -1)
        if src_idx >= 0 and tgt_idx >= 0:
            if condition:
                short_cond = condition[:50].replace('"', "'").replace('\n', ' ')
                if len(condition) > 50:
                    short_cond += '...'
                md_lines.append(f'    N{src_idx} -->|"{short_cond}"| N{tgt_idx}')
            else:
                md_lines.append(f'    N{src_idx} --> N{tgt_idx}')

    md_lines.append("```\n")

    # Branch conditions summary
    cond_lines = [li for li in line_list if li.get('condition')]
    if cond_lines:
        md_lines.append("## 分支条件汇总\n")
        md_lines.append("| 源节点 | 目标节点 | 条件 |")
        md_lines.append("|--------|----------|------|")
        for li in cond_lines:
            src_name = key_to_name.get(li.get('sourceNodeKey'), li.get('sourceNodeKey'))
            tgt_name = key_to_name.get(li.get('targetNodeKey'), li.get('targetNodeKey'))
            cond = li['condition'].replace('\n', ' ').replace('|', '\\|')
            md_lines.append(f"| {src_name} | {tgt_name} | `{cond}` |")
        md_lines.append("")

    # Node details
    md_lines.append("## 节点详情\n")
    for i, n in enumerate(child_nodes):
        ntype = n.get('nodeType', '?')
        nname = n.get('nodeName', '?')
        mode = n.get('executionMode', '?')

        md_lines.append(f"### {nname}\n")

        if ntype == 'SUB_FLOW':
            sub_children = n.get('subFlowConfig', {}).get('nodeList', [])
            md_lines.append(f"> 子决策流（包含 {len(sub_children)} 个节点），详见对应文档。\n")
        elif ntype == 'START':
            md_lines.append(f"- 类型: `{ntype}`\n")
        else:
            md_lines.append(f"- 类型: `{ntype}`，执行模式: `{mode}`\n")
            
            rulesets = n.get('rulesetList', [])
            if not rulesets:
                md_lines.append("_(无规则配置)_\n")
            else:
                for rs in rulesets:
                    rs_name = rs.get('rulesetName', '?')
                    rs_mode = rs.get('executionMode', '?')
                    md_lines.append(f"**规则集: {rs_name}** (mode={rs_mode})\n")

                    rules = rs.get('ruleList', [])
                    if rules:
                        md_lines.append("| 规则 | 条件 | 动作 |")
                        md_lines.append("|------|------|------|")
                        for r in rules:
                            rname = r.get('ruleName', '?')
                            cond = r.get('condition', 'true')
                            if cond == 'true' or not cond:
                                cond = '无条件'
                            action = r.get('action', '')
                            cond = cond.replace('\n', '<br/>').replace('|', '\\|')
                            action = action.replace('\n', '<br/>').replace('|', '\\|')
                            md_lines.append(f"| {rname} | `{cond}` | `{action}` |")

                            else_action = r.get('elseAction', '')
                            if else_action and else_action.strip():
                                else_action = else_action.replace('\n', '<br/>').replace('|', '\\|')
                                md_lines.append(f"| _(else)_ | | `{else_action}` |")
                        md_lines.append("")

    return '\n'.join(md_lines)

def process_subflow_recursive(subflow_config, prefix):
    """Recursively process a SUB_FLOW config, writing files."""
    node_list = subflow_config.get('nodeList', [])
    line_list = subflow_config.get('lineList', [])
    flow_key = subflow_config.get('decisionFlowKey', '')
    
    # We need a name for the subflow if it's not provided
    # Usually it comes from the parent node name
    
    # Write each child node as a JSON file
    for i, child in enumerate(node_list):
        child_name = child.get('nodeName', f'node_{i}')
        child_safe = safe_filename(child_name)
        child_file = f"{prefix}-sub-{i:02d}-{child_safe}.json"

        with open(child_file, 'w', encoding='utf-8') as f:
            json.dump(child, f, indent=2, ensure_ascii=False)

        # If child is also SUB_FLOW, recurse
        if child.get('nodeType') == 'SUB_FLOW':
            sub_cfg = child.get('subFlowConfig', {})
            if sub_cfg:
                # Write subflow base and MD
                sub_prefix = f"{prefix}-sub-{i:02d}"
                sub_safe_name = safe_filename(child_name)
                
                base_json = {
                    'decisionFlowKey': sub_cfg.get('decisionFlowKey', ''),
                    'lineList': sub_cfg.get('lineList', [])
                }
                with open(f"{sub_prefix}-{sub_safe_name}_base.json", 'w', encoding='utf-8') as f:
                    json.dump(base_json, f, indent=2, ensure_ascii=False)
                
                md_content = generate_subflow_md(child_name, sub_cfg.get('nodeList', []), sub_cfg.get('lineList', []))
                with open(f"{sub_prefix}-{sub_safe_name}.md", 'w', encoding='utf-8') as f:
                    f.write(md_content)
                
                process_subflow_recursive(sub_cfg, sub_prefix)

def main():
    print(f"Reading {INPUT_FILE}...")
    with open(INPUT_FILE, 'r', encoding='utf-8') as f:
        data = json.load(f)

    os.makedirs(OUTPUT_DIR, exist_ok=True)

    # 1. Meta
    meta = {}
    for key in ['copyFlag', 'decisionKey', 'decisionName', 'migrateFlag', 'platformCode', 'version']:
        if key in data:
            meta[key] = data[key]
    
    with open(f'{OUTPUT_DIR}/00-meta.json', 'w', encoding='utf-8') as f:
        json.dump(meta, f, indent=2, ensure_ascii=False)
    print("Written 00-meta.json")

    # 2. Custom Function Config
    if 'customFunctionConfig' in data:
        with open(f'{OUTPUT_DIR}/01-customFunctionConfig.json', 'w', encoding='utf-8') as f:
            json.dump(data['customFunctionConfig'], f, indent=2, ensure_ascii=False)
        print("Written 01-customFunctionConfig.json")

    # 3. Decision Flow Config (Main)
    if 'decisionFlowConfig' in data:
        dfc = data['decisionFlowConfig']
        base = {
            'decisionFlowKey': dfc.get('decisionFlowKey', ''),
            'lineList': dfc.get('lineList', [])
        }
        with open(f'{OUTPUT_DIR}/02-decisionFlow-base.json', 'w', encoding='utf-8') as f:
            json.dump(base, f, indent=2, ensure_ascii=False)
        print("Written 02-decisionFlow-base.json")

        node_list = dfc.get('nodeList', [])
        print(f"Main flow has {len(node_list)} nodes")

        for i, node in enumerate(node_list):
            node_name = node.get('nodeName', f'node_{i}')
            node_type = node.get('nodeType', '?')
            safe_name_str = safe_filename(node_name)
            prefix = f'{OUTPUT_DIR}/03-node-{i:02d}'

            # Write node JSON
            json_file = f"{prefix}-{safe_name_str}.json"
            with open(json_file, 'w', encoding='utf-8') as f:
                json.dump(node, f, indent=2, ensure_ascii=False)

            if node_type == 'SUB_FLOW':
                sub_cfg = node.get('subFlowConfig', {})
                md_content = generate_subflow_md(node_name, sub_cfg.get('nodeList', []), sub_cfg.get('lineList', []))
                md_file = f"{prefix}-{safe_name_str}.md"
                with open(md_file, 'w', encoding='utf-8') as f:
                    f.write(md_content)

                # Write subflow base
                base_sub = {
                    'decisionFlowKey': sub_cfg.get('decisionFlowKey', ''),
                    'lineList': sub_cfg.get('lineList', [])
                }
                base_file = f"{prefix}-{safe_name_str}_base.json"
                with open(base_file, 'w', encoding='utf-8') as f:
                    json.dump(base_sub, f, indent=2, ensure_ascii=False)

                # Recurse
                process_subflow_recursive(sub_cfg, prefix)
            else:
                md_content = generate_node_md(node)
                md_file = f"{prefix}-{safe_name_str}.md"
                with open(md_file, 'w', encoding='utf-8') as f:
                    f.write(md_content)

            print(f"Written node {i}: [{node_type}] {node_name}")

    # 4. Top-level subFlowConfig
    if 'subFlowConfig' in data:
        sfc_list = data['subFlowConfig']
        print(f"Top-level subFlowConfig has {len(sfc_list)} subflows")
        for idx, sf in enumerate(sfc_list):
            flow_key = sf.get('decisionFlowKey', f'subflow_{idx}')
            
            # Label from first non-START node
            sf_label = flow_key
            for n in sf.get('nodeList', []):
                if n.get('nodeType') != 'START':
                    sf_label = n.get('nodeName', flow_key)
                    break
            
            safe_label = safe_filename(sf_label)
            prefix = f"{OUTPUT_DIR}/03-subflow-{idx:02d}-{safe_label}"
            
            with open(f"{prefix}.json", 'w', encoding='utf-8') as f:
                json.dump(sf, f, indent=2, ensure_ascii=False)
            
            # Also generate MD and recurse
            md_content = generate_subflow_md(sf_label, sf.get('nodeList', []), sf.get('lineList', []))
            with open(f"{prefix}.md", 'w', encoding='utf-8') as f:
                f.write(md_content)
                
            process_subflow_recursive(sf, prefix)
            print(f"Written subflow {idx}: {sf_label}")

    # 5. Variable Summary
    if 'variableSummary' in data:
        vs = data['variableSummary']
        if isinstance(vs, dict):
            for key, value in vs.items():
                safe_key = safe_filename(key)
                with open(f'{OUTPUT_DIR}/04-variableSummary-{safe_key}.json', 'w', encoding='utf-8') as f:
                    json.dump(value, f, indent=2, ensure_ascii=False)
        elif isinstance(vs, list):
            for i, item in enumerate(vs):
                var_type = item.get('varType', item.get('varKey', f'item{i}'))
                with open(f'{OUTPUT_DIR}/04-variableSummary-{safe_filename(str(var_type))}-{i:02d}.json', 'w', encoding='utf-8') as f:
                    json.dump(item, f, indent=2, ensure_ascii=False)
        print("Written variableSummary files")

    print(f"Done! All files written to {OUTPUT_DIR}")

if __name__ == '__main__':
    main()
