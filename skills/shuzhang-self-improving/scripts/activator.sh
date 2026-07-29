#!/bin/bash
# 数账自我进化 - 激活提醒 Hook
# 在 UserPromptSubmit 时触发，提醒数账评估是否有值得记录的学习
# 输出控制在 ~80-120 tokens

set -e

cat << 'EOF'
<self-improvement-reminder>
完成当前任务后，评估是否有可提取的知识：
- 发现了非显然的解决方案？
- 同事纠正了我的理解？
- 确认了一条业务规则？
- 发现了跨系统的隐藏调用关系或资损风险？
- 工具调用失败且原因值得记录？

如是：记录到 .learnings/（LEARNINGS.md / ERRORS.md / FEATURE_REQUESTS.md）
如涉及资金（#money / #fund-risk）：标记为 critical，resolved 后必须提升到 memory/
如高价值（重复出现、广泛适用）：考虑技能抽取
</self-improvement-reminder>
EOF
