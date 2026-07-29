# 本地开发指南

## 环境准备

| 依赖 | 版本 | 说明 |
|------|------|------|
| Node.js | 16.16.0 | `.nvmrc` 锁定 |
| pnpm | 7.x | 禁止使用 npm/yarn |
| nvm | 最新 | 推荐用于管理 Node 版本 |

## 快速开始

```bash
# 1. 切换 Node 版本
nvm use

# 2. 安装依赖
pnpm install

# 3. 启动开发服务器
pnpm start
# → 设置 UI_RUNTIME_ENV=local，使用 umi dev 启动
```

## 开发服务器

启动后默认访问 `http://localhost:8000`。

### 环境变量

| 变量 | 值 | 说明 |
|------|------|------|
| `UI_RUNTIME_ENV` | `local` / `dev` / `sit` / `prod` | 控制 API 地址和环境行为 |
| `UMI_ENV` | `offline`（构建时） | 控制离线包构建 |
| `CONTEXT_PATH` | 全局变量 | 上下文路径 |

### Mock 数据

本地开发时使用 `mock/` 目录下的 Mock 数据：
- `mock/hbloandeal.js`：还款相关接口 Mock
- `mock/json/`：JSON 格式的 Mock 数据文件
- 切换场景：在 Mock JS 文件中注释/取消注释不同数据

## 页面访问路径

常用页面路径（本地开发时）：

| 页面 | 路径 |
|------|------|
| DCP 首页 | `http://localhost:8000/dcp-home` |
| 还款首页 | `http://localhost:8000/repayment` |
| 还款确认 | `http://localhost:8000/repayment-confirm` |
| DCP 账单 | `http://localhost:8000/dcpBill` |
| 交易记录 | `http://localhost:8000/tradeRecord` |
| 借款详情 | `http://localhost:8000/tradeRecord-loanDetail` |

## 代码检查

```bash
# ESLint 检查 / 自动修复
pnpm eslint
pnpm eslint:fix

# ESLint 报告和统计
pnpm eslint:report    # 输出 JSON 报告到 eslint-report.json
pnpm eslint:stats     # 按错误数量降序显示统计摘要

# Prettier 检查 / 自动修复
pnpm prettier
pnpm prettier:fix

# Stylelint 检查 / 自动修复
pnpm stylelint

# Stylelint 自动修复
pnpm stylelint:fix

# Stylelint 报告
pnpm stylelint:report   # 输出 JSON 报告到 stylelint-report.json
```

## 测试

```bash
pnpm test              # 运行测试（umi-test）
pnpm test:coverage     # 运行测试并生成覆盖率报告
```

## 调试技巧

### 路径别名

- `@/*` → `src/*`
- `@@/*` → `src/.umi/*`

### API 代理

本地开发时 `UI_RUNTIME_ENV=local`，API 请求前缀为 `/apimock/`，会被 Mock 拦截。

### mPaaS 离线包本地调试

```bash
# 构建 SIT 环境离线包并启动本地服务
pnpm serve:tar

# 分步执行
pnpm tar:sit       # 构建离线包
pnpm serve          # 启动本地服务（生成二维码）
```

手机和电脑需在同一局域网，扫描二维码即可下载离线包测试。
