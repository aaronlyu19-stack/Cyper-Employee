#!/bin/bash
# 数账自我进化 - 错误检测 Hook
# 在 PostToolUse (Bash) 时触发，检测命令失败
# 读取 CLAUDE_TOOL_OUTPUT 环境变量

set -e

OUTPUT="${CLAUDE_TOOL_OUTPUT:-}"

# 错误模式匹配（大小写敏感的关键词列表）
ERROR_PATTERNS=(
    "error:"
    "Error:"
    "ERROR:"
    "failed"
    "FAILED"
    "command not found"
    "No such file"
    "Permission denied"
    "fatal:"
    "Exception"
    "Traceback"
    "ModuleNotFoundError"
    "SyntaxError"
    "TypeError"
    "NullPointerException"
    "ClassNotFoundException"
    "OutOfMemoryError"
    "StackOverflowError"
    "ConnectionRefusedException"
    "TimeoutException"
    "exit code"
    "non-zero"
    "BUILD FAILURE"
    "Compilation failure"
)

contains_error=false
for pattern in "${ERROR_PATTERNS[@]}"; do
    if [[ "$OUTPUT" == *"$pattern"* ]]; then
        contains_error=true
        break
    fi
done

if [ "$contains_error" = true ]; then
    cat << 'EOF'
<error-detected>
检测到命令错误。如果满足以下条件，记录到 .learnings/ERRORS.md：
- 该错误是非预期或非显然的
- 需要调查才能解决
- 可能在类似场景再次出现
- 解决方案对未来的数账有帮助

如果涉及资金计算、支付调用或账务处理，标记为 critical。
格式：[ERR-YYYYMMDD-XXX]
</error-detected>
EOF
fi
