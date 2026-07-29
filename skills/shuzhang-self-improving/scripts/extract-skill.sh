#!/bin/bash
# 数账自我进化 - 技能抽取辅助脚本
# 从学习条目中创建新技能
# 用法: ./extract-skill.sh <skill-name> [--dry-run]

set -e

SKILLS_DIR="./skills"

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

usage() {
    cat << EOF
用法: $(basename "$0") <skill-name> [options]

从学习条目中创建新技能。

参数:
  skill-name     技能名称（小写、连字符分隔）

选项:
  --dry-run      预览将创建的内容，不实际创建
  --output-dir   输出目录的相对路径（默认: ./skills）
  -h, --help     显示帮助

示例:
  $(basename "$0") repayment-reconciliation
  $(basename "$0") cross-system-enum-check --dry-run
  $(basename "$0") payment-timeout-patterns --output-dir ./skills/custom

技能将创建在: \$SKILLS_DIR/<skill-name>/
EOF
}

log_info() { echo -e "${GREEN}[INFO]${NC} $1"; }
log_warn() { echo -e "${YELLOW}[WARN]${NC} $1"; }
log_error() { echo -e "${RED}[ERROR]${NC} $1" >&2; }

SKILL_NAME=""
DRY_RUN=false

while [[ $# -gt 0 ]]; do
    case $1 in
        --dry-run) DRY_RUN=true; shift ;;
        --output-dir)
            if [ -z "${2:-}" ] || [[ "${2:-}" == -* ]]; then
                log_error "--output-dir 需要一个相对路径参数"
                usage; exit 1
            fi
            SKILLS_DIR="$2"; shift 2 ;;
        -h|--help) usage; exit 0 ;;
        -*) log_error "未知选项: $1"; usage; exit 1 ;;
        *)
            if [ -z "$SKILL_NAME" ]; then SKILL_NAME="$1"
            else log_error "多余的参数: $1"; usage; exit 1
            fi
            shift ;;
    esac
done

if [ -z "$SKILL_NAME" ]; then
    log_error "需要指定技能名称"
    usage; exit 1
fi

if ! [[ "$SKILL_NAME" =~ ^[a-z0-9]+(-[a-z0-9]+)*$ ]]; then
    log_error "技能名称格式错误。只能用小写字母、数字和连字符。"
    log_error "示例: 'repayment-reconciliation', 'cross-system-enum-check'"
    exit 1
fi

if [[ "$SKILLS_DIR" = /* ]]; then
    log_error "输出目录必须是相对路径。"
    exit 1
fi

if [[ "$SKILLS_DIR" =~ (^|/)\.\.(/|$) ]]; then
    log_error "输出目录不能包含 '..' 路径段。"
    exit 1
fi

SKILLS_DIR="${SKILLS_DIR#./}"
SKILLS_DIR="./$SKILLS_DIR"
SKILL_PATH="$SKILLS_DIR/$SKILL_NAME"

if [ -d "$SKILL_PATH" ] && [ "$DRY_RUN" = false ]; then
    log_error "技能已存在: $SKILL_PATH"
    log_error "请用其他名称或先删除已有技能。"
    exit 1
fi

if [ "$DRY_RUN" = true ]; then
    log_info "预览 - 将创建:"
    echo "  $SKILL_PATH/"
    echo "  $SKILL_PATH/SKILL.md"
    echo ""
    echo "模板内容:"
    echo "---"
    cat << TEMPLATE
name: $SKILL_NAME
description: "[TODO: 简明描述该技能做什么、什么时候触发]"
---

# $(echo "$SKILL_NAME" | sed 's/-/ /g' | awk '{for(i=1;i<=NF;i++) $i=toupper(substr($i,1,1)) tolower(substr($i,2))}1')

[TODO: 简要介绍该技能解决什么问题]

## 快速参考

| 场景 | 动作 |
|------|------|
| [触发条件] | [做什么] |

## 用法

[TODO: 详细使用说明]

## 示例

[TODO: 具体示例]

## 来源

从学习条目中抽取。
- Learning ID: [TODO: 填写原始 Learning ID]
- 原始文件: .learnings/LEARNINGS.md
TEMPLATE
    echo "---"
    exit 0
fi

log_info "创建技能: $SKILL_NAME"
mkdir -p "$SKILL_PATH"

cat > "$SKILL_PATH/SKILL.md" << TEMPLATE
---
name: $SKILL_NAME
description: "[TODO: 简明描述该技能做什么、什么时候触发]"
---

# $(echo "$SKILL_NAME" | sed 's/-/ /g' | awk '{for(i=1;i<=NF;i++) $i=toupper(substr($i,1,1)) tolower(substr($i,2))}1')

[TODO: 简要介绍该技能解决什么问题]

## 快速参考

| 场景 | 动作 |
|------|------|
| [触发条件] | [做什么] |

## 用法

[TODO: 详细使用说明]

## 示例

[TODO: 具体示例]

## 来源

从学习条目中抽取。
- Learning ID: [TODO: 填写原始 Learning ID]
- 原始文件: .learnings/LEARNINGS.md
TEMPLATE

log_info "已创建: $SKILL_PATH/SKILL.md"

echo ""
log_info "技能脚手架创建成功！"
echo ""
echo "后续步骤:"
echo "  1. 编辑 $SKILL_PATH/SKILL.md"
echo "  2. 填写 TODO 部分"
echo "  3. 如有详细文档，创建 references/ 目录"
echo "  4. 如有可执行代码，创建 scripts/ 目录"
echo "  5. 更新原学习条目:"
echo "     **Status**: promoted_to_skill"
echo "     **Skill-Path**: skills/$SKILL_NAME"
