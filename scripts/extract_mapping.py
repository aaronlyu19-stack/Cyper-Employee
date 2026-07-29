#!/usr/bin/env python3
"""Extract reason_detail→reason_total mappings from markdown as CSV."""
import sys, re, csv

content = sys.stdin.read()
mappings = []
seen = {}  # key->reason_total

for line in content.split('\n'):
    line = line.strip()
    if ' → ' not in line:
        continue
    line = line.strip('`').strip()
    line = re.sub(r'^[★\-\*]\s*', '', line)
    
    parts = line.split(' → ')
    if len(parts) != 2:
        continue
    reason_detail = parts[0].strip()
    reason_total = parts[1].strip()
    if not reason_detail or not reason_total:
        continue
    if reason_detail in ('reason_detail',):
        continue
    if reason_detail in seen:
        if seen[reason_detail] != reason_total:
            print(f"WARN: conflict: {reason_detail!r} -> old={seen[reason_detail]!r} new={reason_total!r}", file=sys.stderr)
        continue
    seen[reason_detail] = reason_total
    mappings.append((reason_detail, reason_total))

# Output CSV
writer = csv.writer(sys.stdout, quoting=csv.QUOTE_ALL, lineterminator='\n')
writer.writerow(['reason_detail', 'reason_total'])
for d, t in mappings:
    writer.writerow([d, t])
