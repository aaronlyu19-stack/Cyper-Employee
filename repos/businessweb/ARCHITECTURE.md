# ARCHITECTURE.md

businessweb 系统架构文档。

---

## 项目布局

```
businessweb/
├── src/
│   ├── app.js                 # Umi 运行时配置（request、onRouteChange、render）
│   ├── routes.js              # 路由配置（online + offline）
│   ├── config.js              # API 基础 URL 配置
│   ├── global.less            # 全局样式（reset、自定义字体、动画）
│   ├── pages/                 # 页面目录（按业务模块划分）
│   │   ├── dcp/               # DCP 开户流程
│   │   ├── dcpBill/           # DCP 账单
│   │   ├── repayment/         # 还款模块
│   │   └── tradeRecord/       # 交易/借款记录
│   ├── components/            # 全局共享组件（34 个）
│   ├── hooks/                 # 全局共享 Hooks
│   ├── utils/                 # 工具函数
│   ├── services/              # 全局 API 服务
│   ├── lib/                   # 内部库（adaptAPI、track、nativeAbility）
│   ├── constant/              # 常量定义
│   ├── designs/               # 设计模式（singleton-publish）
│   ├── images/                # 静态图片
│   └── static/                # 静态资源（css/common.less、字体）
├── config/
│   ├── mpaas/                 # mPaaS 离线包配置
│   └── page-properties.js     # 页面属性配置
├── mock/                      # 本地 Mock 数据
├── script/                    # 辅助脚本（离线包打包、本地服务）
├── build/                     # 构建辅助脚本（JS）
├── sit/ dev/ prod/            # 部署环境配置（Dockerfile + Nginx）
├── CLAUDE.md                  # AI 开发强约束规范（编码规范详见此文件）
└── ARCHITECTURE.md            # 本文件
```

---

## 技术栈

| 层面 | 技术 | 版本 |
|------|------|------|
| 框架 | UmiJS | 3.5.32 |
| 视图 | React | 17.0.2 |
| 语言 | TypeScript + JavaScript | TS 4.8 |
| 状态管理 | DVA（旧页面） / React Hooks（新页面） | — |
| 样式 | Less + CSS Modules | — |
| CSS 转换 | postcss-px-to-viewport | 750px 基准 |
| 包管理 | pnpm | 7.x |
| Node | Node.js | 16.16.0 |
| 构建 | Webpack（Umi 内置） | — |
| 代码规范 | cooklint（ESLint + Prettier + Stylelint） | — |

---

## 业务模块

### pages/dcp — DCP 开户流程

| 页面 | 路由 | 说明 |
|------|------|------|
| dcphome | `/`, `/dcp-home` | DCP 首页 |
| dcphome-detail | `/dcp-detail` | DCP 详情 |
| safety | `/dcp-safety` | 安全验证 |
| lead | `/dcp-lead` | 引导页 |
| identification | `/dcp-identification` | 身份认证 |
| face | `/dcp-face` | 人脸识别 |
| card | `/dcp-card` | 激活信息确认 |
| bankList | `/dcp-banklist` | 银行卡列表 |
| open-success | `/dcp-openSuccess` | 开户成功 |
| open-error | `/dcp-openError` | 开户失败 |
| wait-openAccount | `/dcp-waitOpenAccount` | 等待开户 |
| retrieve-info | `/dcp-retrieveInfo` | 找回信息 |
| bind-fail | `/dcp-bindFail` | 绑定失败 |
| UpdateInfo | `/dcp-updateAccount` | 更新信息 |
| transfer | `/dcp-transfer` | 转账 |
| fallback | `/dcp-fallback` | 降级页 |

**状态管理**：DVA model（旧代码）

### pages/dcpBill — DCP 账单

| 页面 | 路由 | 说明 |
|------|------|------|
| billHome | `/dcpBill` | 账单首页 |
| billDetail / billDetailV2 | `/dcpBill-detail`, `/dcpBill-detailV2` | 账单详情 |
| monthDetail / monthDetailV2 | `/dcpBill-monthDetail`, `/dcpBill-monthDetailV2` | 月账单详情 |
| transactionDetail | `/dcpBill-transactionDetail` | 交易详情 |
| dcpMonthBill | `/dcp-month-bill` | 还享花月账单 |
| dcpBillRecord | `/dcp-bill-record` | 还享花交易流水 |
| dcpBillRecordDetail | `/dcp-bill-record-detail` | 流水详情 |
| dcpAllBill | `/dcp-bill-all` | 全部账单 |

**状态管理**：DVA model + Hooks 混合

### pages/repayment — 还款模块（活跃开发）

| 页面 | 路由 | 说明 |
|------|------|------|
| index | `/repayment` | 还款首页（内部引用 indexV3 渲染） |
| confirm | `/repayment-confirm` | 还款确认 |
| result | `/repayment-result` | 还款结果 |
| public | `/repayment-public` | 公共还款 |
| transfer | `/repayment-transfer` | 转账还款 |
| faceVerify | `/repayment-face` | 人脸验证 |
| showProtocol | `/repayment-showProtocol` | 协议展示 |
| generateProtocolList | `/repayment-protocolList` | 协议列表 |
| negotiateRepayDetail | `/repayment-negotiateDetail` | 协商还款详情 |
| negotiateRepayConfirm | `/repayment-negotiateConfirm` | 协商还款确认 |
| reduction | `/repayment-reduction` | 贷后减免（微信 webview） |
| allBill | `/repayment-allBill` | 全部账单 |
| monthBill | `/repayment-monthBill` | 月账单 |
| soldOrderDetail | `/repayment-soldOrderDetail` | 出让订单合作机构详情 |
| cooperationRepay | `/repayment-cooperationRepay` | 合作机构还款收银台 |

**状态管理**：DVA model（旧页面） + Hooks（新页面如 cooperationRepay、soldOrderDetail）

### pages/tradeRecord — 交易/借款记录（活跃开发）

| 页面 | 路由 | 说明 |
|------|------|------|
| home | `/tradeRecord` | 交易记录首页 |
| loanDetail | `/tradeRecord-loanDetail` | 借款详情 |
| repayDetail | `/tradeRecord-repayDetail` | 还款详情 |
| overdueImpact | `/tradeRecord-overdueImpact` | 逾期影响 |
| loanInfo | `/tradeRecord-loanInfo` | 借款信息 |
| couponInfo | `/tradeRecord-couponInfo` | 优惠券信息 |
| amcDetail | `/tradeRecord-amcDetail` | AMC 详情 |

**状态管理**：DVA model

---

## 共享层

### 全局组件（src/components/）

34 个共享组件，主要包括：
- **UI 基础**：Button、Input、Loading（3 个版本）、Dialog（2 个版本）
- **业务通用**：Contract、ConfirmModal、NormalModal、TipsModal
- **导航**：CustomNavBar、NavigationBar
- **功能**：InsuranceAddOn（保险增值服务）、Member（会员）、QuickLendPopup
- **布局**：SafePage、ExposureHoc、LazyComponent（2 个版本）

### 全局 Hooks（src/hooks/）

| Hook | 说明 |
|------|------|
| useNavigationBar | 导航栏配置 |
| useComponent | 组件加载 |
| useLayout | 布局管理 |
| useLockBodyScroll | 锁定页面滚动 |
| usePageVisibility | 页面可见性检测 |
| memberGrayHooks | 会员灰度控制 |

### 内部依赖库（src/lib/）

| 模块 | 说明 |
|------|------|
| adaptAPI | API 适配层 |
| track | 事件埋点 |
| nativeAbility | 原生能力调用 |
| component-track | 组件级埋点 |
| repaymentRouter | 还款路由工具 |
| dmlife | 生命周期管理 |
| miniDomain | 小程序域名 |
| throtter | 节流工具 |

### @shuhe 生态

| 包名 | 职责 |
|------|------|
| `@shuhejs/shuheapi` | JS Bridge，mPaaS/原生通信 |
| `@shuhejs/device` | 设备/环境检测 |
| `@shuhejs/router` | 客户端路由 |
| `@shuhejs/utils` | 通用工具函数 |
| `@shuhejs/flat-track` | 事件埋点 |
| `@shuhejs/action` | 路由动作分发（仅 repaymentRouter 使用） |
| `@shuhejs/storage` | 本地存储封装（间接依赖） |
| `@shuhejs/weapp` | 小程序适配（间接依赖） |
| `@shuhejs/mpaas-global` | mPaaS 全局配置（间接依赖） |
| `@shuhecomp/mobile-plus` | 移动端 UI 组件 |
| `@shuhecomp/hooks` | 共享 React Hooks |
| `@shuhecomp/polyfill-js` | Polyfill + UI 基础能力（Toast、Loading） |
| `@shuhe/copilot-record` | 用户操作录制（监控） |

---

## 依赖方向

**理想规则（新增代码必须遵循）：**

```
pages/
  ├── 引用 → components/（全局共享组件）
  ├── 引用 → hooks/（全局 Hooks）
  ├── 引用 → utils/（工具函数）
  ├── 引用 → services/（全局 API）
  ├── 引用 → lib/（内部库）
  ├── 引用 → constant/（常量）
  └── 引用 → @shuhe* 生态包

components/ → 不引用 pages/
hooks/      → 不引用 pages/
utils/      → 不引用 pages/、components/
lib/        → 不引用 pages/、components/
```

**现状（技术债务）：** `components/` 中有 11 个组件（RenderComponentByType、Dialog2、QuickLendPopup 等）反向引用了 `pages/`，`hooks/` 中有 2 个文件（useLayout、useComponent）引用了 `pages/dcp/`。详见 [tech-debt.md](./docs/backlog/tech-debt.md)。

---

## 构建流水线

```
源码(src/) → Umi/Webpack 编译 → dist/（在线包）
                               → zip/ → .tar（mPaaS 离线包）

环境变量控制：
  UI_RUNTIME_ENV = local | dev | sit | prod
  UMI_ENV        = offline（离线包构建时）
```

### 构建产物

- **在线包**：`dist/` 目录，标准 Web 静态资源
- **离线包**：`zip/` → `.tar` 格式，供 mPaaS 客户端加载
  - `pnpm tar` → 生产离线包
  - `pnpm tar:sit` → 测试离线包
  - `pnpm serve` → 启动本地离线包服务（生成二维码供移动端扫码下载）

### 部署

- 部署平台：BetterCDS（`http://moka.dmz.prod.caijj.net/bettercdsmgr/`）
- 离线包版本号：跟随 `package.json` 中的 `version` 字段
- 上线前必须执行 `pnpm patchversion` 更新版本号

---

## 路由系统

- 配置式路由：`src/routes.js`
- 在线路由（`onlineRouters`）：仅 `/` 首页
- 离线路由（`offlineRouters`）：所有业务页面
- `UMI_ENV=offline` 时仅打包离线路由

---

## 跨切关注点

### 埋点系统

- SDK：`@shuhejs/flat-track`
- 页面级组织：每个页面/组件下 `track/v1/` 目录
- 两种模式：回调式（组件通过 props 接收 trackFn）和 Hook 式（usePageTrack）
- 详见 [CLAUDE.md](./CLAUDE.md) 2.11 节

### 环境检测

- 统一使用 `@shuhejs/device` 检测运行环境（mPaaS、微信 WebView、小程序等）
- 禁止自行解析 User-Agent

### 导航与路由

- 页面跳转：`ShuheAPI.openUrl()`
- 深链 scheme：`huanbei://mPaaS/...`
- URL 参数解析：`composeParams()`
