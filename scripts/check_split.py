#!/usr/bin/env python3
"""Append missing entries to the CSV, and optionally split 支付协议不存在 into 3 subcategories."""
import csv, sys

# Load existing CSV
rows = []
with open('/digital-employee/openclaw/bot00178/workspace/docs/兜底扣失败原因映射_扩容.csv') as f:
    reader = csv.reader(f)
    header = next(reader)  # reason_detail, reason_total
    for row in reader:
        rows.append(row)

# 2 missing entries
additions = [
    ("厂商异常银行卡状态异常，请联系发卡行", "银行卡异常"),
    ("该银行卡当月交易金额超限", "交易超限"),
]

existing_details = {r[0] for r in rows}
for d, t in additions:
    if d not in existing_details:
        rows.append([d, t])

# Optional: split 支付协议不存在 into 3 subcategories
# Rules for splitting:
#   已解约: 协议已解约/银行已解约/持卡人已解绑/协议号已解绑/FAIL银行已解约/04898/69226/5-该协议已解约 etc
#   未签约: 未与银行签约/未签约/协议不存在/未找到快捷协议号/未进行签约/账户未签约/快捷协议号不存在 etc
#   绑卡关系缺失: 绑卡关系不存在/无此账户绑定关系/无可用渠道，无可用协议号/扣款失败：绑卡关系不存在 etc

def is_unbound(msg):
    """Check if message is about 已解约"""
    keywords = ['已解约', '已解绑', '银行已解约', '银行已解约', '持卡人已与银行解绑',
                'FAIL银行', '04898', '协议号已解绑', '该协议已解约', '已中止快捷授权',
                '协议状态为已解约', '签约信息不正确', '用户已解约']
    return any(k in msg for k in keywords)

def is_unsigned(msg):
    """Check if message is about 未签约"""
    keywords = ['未与银行签约', '未签约', '协议不存在', '协议号未找到', '未找到快捷',
                '未进行签约', '未进行协议', '账户未签约', '未签订相关', '签约协议失效',
                '银行签约关系不存在', '银行卡未与支付', '未签约的业务', '请重新发起签约',
                '用户协议异常', '未检索到该协议号', '无可用协议号', '快捷协议号不存在',
                '协议已冻结', '重新签约绑卡后支付', '代收协议号有误', '绑定卡签约被拒绝',
                '银行账户未签约', '绑卡关系不存在或与用户标识不匹配',
                '请重新绑定银行卡并完成短信验证',
                '协议不可用', '签约协议不可用', '重新绑定银行卡并完成短信验证',
                '签约已失效', '未签约或签约已失效', '签约后再发起',
                '绑卡关系不存在', '绑定关系不存在', '无此账户绑定关系',
                '绑定卡签约协议不可用', '无可用渠道，无可用协议号',
                '发卡行维护中或签约失效', '未进行签约或签约协议失效']
    return any(k in msg for k in keywords)

def is_bind_missing(msg):
    """Check if message is about 绑卡关系缺失"""
    keywords = ['绑卡关系不存在', '绑定关系不存在', '无此账户绑定关系',
                'DK0000004', '绑卡关系不存在或与用户标识不匹配',
                '扣款失败：绑卡关系不存在', '3009:[DK0000004']
    return any(k in msg for k in keywords)

# Count current breakdown
unsigned_count = 0
unbound_count = 0
bind_missing_count = 0

for row in rows:
    if row[1] == '支付协议不存在':
        msg = row[0]
        if is_bind_missing(msg):
            bind_missing_count += 1
        elif is_unbound(msg):
            unbound_count += 1
        elif is_unsigned(msg):
            unsigned_count += 1
        else:
            print(f"WARN: 未匹配到拆分子类: {msg[:80]}...", file=sys.stderr)

print(f"支付协议不存在 可拆为:")
print(f"  已解约: {unbound_count} 条")
print(f"  未签约: {unsigned_count} 条")
print(f"  绑卡关系缺失: {bind_missing_count} 条")
PYEOF
python3 /digital-employee/openclaw/bot00178/workspace/scripts/check_split.py