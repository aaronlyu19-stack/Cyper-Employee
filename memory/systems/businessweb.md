# businessweb - 业务Web前端

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfaerbu/qianduan/businessweb.git`
- **所属部门：** 研发二部（yanfaerbu）
- **仓库路径：** `repos/businessweb/`
- **最近更新：** 2026-05-23
- **当前版本：** v1.2.15

## 定位

业务运营Web前端，基于 UmiJS + React 技术栈，包含还款页面、DCP（Direct Credit Platform）页面、交易记录等。

> ⚠️ 这是纯前端项目，不是BFF服务。

## 技术栈

| 技术 | 说明 |
|------|------|
| **UmiJS** | 前端框架 |
| **React** | UI库 |
| **TypeScript** | 类型系统 |
| **pnpm** | 包管理 |
| **mpaas** | 蚂蚁金服小程序适配 |
| **ESLint / Prettier / StyleLint** | 代码规范 |

---

## 一、项目结构

```
businessweb/
├── src/
│   ├── pages/                    ← 页面
│   │   ├── repayment/            # 还款页面
│   │   ├── dcp/                  # DCP页面
│   │   ├── dcpBill/              # DCP账单页面
│   │   └── tradeRecord/          # 交易记录页面
│   ├── services/                 ← 接口服务
│   ├── components/               ← 组件
│   ├── hooks/                    ← Hooks
│   ├── utils/                    ← 工具函数
│   │   └── flowTrack/            # 流量追踪
│   ├── lib/                      ← 库
│   │   ├── component-track/      # 组件追踪
│   │   └── repaymentRouter/      # 还款路由
│   ├── static/                   ← 静态资源
│   ├── routes.js                 ← 路由
│   ├── app.js                    ← 入口
│   └── constant/                 ← 常量
├── mock/                         ← Mock数据
├── config/                       ← 构建配置
├── script/                       ← 脚本
├── build/                        ← 构建脚本
├── package.json
├── .umirc.ts                     ← Umi配置
└── .umirc.offline.ts             ← 离线环境配置
```

---

## 二、页面模块

### 2.1 还款页面（repayment/）
```
pages/repayment/
├── index/                         # 首页
├── indexV3/                       # V3版本
├── allBill/                       # 全部账单
├── monthBill/                     # 月账单
├── confirm/                       # 确认还款
├── result/                        # 还款结果
├── transfer/                      # 转账还款
├── cooperationRepay/              # 合作还款
├── negotiateRepayConfirm/         # 协商还款确认
├── negotiateRepayDetail/          # 协商还款详情
├── reduction/                     # 减免
├── types.ts                       # 类型定义（2026-05新增）
├── faceVerify/                    # 人脸识别
├── generateProtocolList/          # 生成协议列表
├── showProtocol/                  # 展示协议
├── soldOrderDetail/               # 已售订单详情
├── services.ts                    # 接口服务（原services.js，2026-05重命名为TS）
├── components/                    # 还款组件
├── hoc/                           # 高阶组件
├── hooks/                         # Hooks
├── img/                           # 图片资源
├── public/                        # 公共资源
└── util/                          # 工具函数
```

### 2.2 DCP页面（dcp/）
```
pages/dcp/
├── dcphome/                       # DCP首页
├── dcphomeV2/                     # DCP首页V2
├── dcphome-detail/                # DCP首页详情
├── card/                          # 银行卡
├── face/                          # 人脸识别
├── identification/                # 实名认证
├── lead/                          # 引导页
├── safety/                        # 安全
├── transfer/                      # 转账
├── bind-fail/                     # 绑卡失败
├── open-error/                    # 开户错误
├── open-success/                  # 开户成功
├── wait-openAccount/              # 等待开户
├── retrieve-info/                 # 补充信息
├── UpdateInfo/                    # 更新信息
├── bankList/                      # 银行列表
├── fallback/                      # 降级页面
├── components/                    # DCP组件
├── constant/                      # 常量
├── images/                        # 图片资源
└── lib/                           # 库
```

### 2.3 DCP账单页面（dcpBill/）
```
pages/dcpBill/
├── billHome/                      # 账单首页
├── billDetail/                    # 账单详情
├── billDetailV2/                  # 账单详情V2
├── monthDetail/                   # 月详情
├── monthDetailV2/                 # 月详情V2
├── transactionDetail/             # 交易详情
├── dcpAllBill/                    # DCP全部账单
├── dcpBillRecord/                 # DCP账单记录
├── dcpBillRecordDetail/           # DCP账单记录详情
├── dcpMonthBill/                  # DCP月账单
├── components/                    # 账单组件
├── hoc/                           # 高阶组件
├── hooks/                         # Hooks
├── imgs/                          # 图片资源
└── utils/                         # 工具函数
```

### 2.4 交易记录页面（tradeRecord/）
```
pages/tradeRecord/
├── home/                          # 首页
├── loanDetail/                    # 借款详情
├── loanInfo/                      # 借款信息
├── repayDetail/                   # 还款详情
├── amcDetail/                     # AMC详情
├── couponInfo/                    # 优惠券信息
├── overdueImpact/                 # 逾期影响
├── components/                    # 组件
├── services/                      # 服务
├── images/                        # 图片资源
└── utils/                         # 工具函数
```

---

## 三、服务层

| 文件 | 说明 |
|------|------|
| `services/api.js` | 通用API接口 |
| `services/confplus.js` | 配置中心接口 |
| `services/hbloandeal.js` | 还呗交易服务接口 |

---

## 四、核心库

| 文件 | 说明 |
|------|------|
| `lib/adaptAPI.js` | API适配 |
| `lib/adaptAPI.d.ts` | API适配类型定义（2026-05新增） |
| `lib/dmlife.js` | DM Life库 |
| `lib/miniDomain.js` | 小程序域名 |
| `lib/nativeAbility.js` | 原生能力 |
| `lib/throtter.js` | 节流 |
| `lib/track.js` | 埋点追踪 |
| `lib/index.js` | 库入口 |
| `lib/component-track/` | 组件追踪模块 |
| `lib/repaymentRouter/` | 还款路由模块 |

---

## 五、Hooks

| 文件 | 说明 |
|------|------|
| `hooks/useComponent.js` | 组件Hook |
| `hooks/memberGrayHooks.ts` | 会员灰度Hook |
| `hooks/useLockBodyScroll.ts` | 锁定滚动 |
| `hooks/useNavigationBar.ts` | 导航栏 |
| `hooks/usePageVisibility.ts` | 页面可见性 |

---

## 六、组件库（src/components/）

| 组件 | 说明 | 最近更新 |
|------|------|----------|
| `ModalFooter/` | 模态框底部（含样式和交互） | 2026-04-28 更新 |
| `InsuranceAddOnModal/` | 保险附加弹窗 | 2026-04-28 重构（REQ-34433，新增协议勾选/引导弹窗） |
| `InsuranceAddOn/` | 保险附加组件 | 2026-04-28 更新 |
| `Member/` | 会员组件 | 2026-04-28 重构（REQ-34433，新增协议勾选、弹窗展示逻辑） |
| `ProtocolGuideModal/` | 协议引导弹窗 | 2026-04-28 新增（REQ-34433） |

---

## 八、常量

| 文件 | 说明 |
|------|------|
| `constant/componentLabel.js` | 组件标签 |
| `constant/componentType.js` | 组件类型 |
| `constant/eventType.js` | 事件类型 |
| `constant/images.js` | 图片常量 |
| `constant/lodash.js` | Lodash配置 |
| `constant/mPaaSUrlMapping.js` | mPaaS URL映射 |
| `constant/safePage.js` | 安全页面 |

---

## 九、工具函数（src/utils/）

| 文件 | 说明 |
|------|------|
| `utils/openUrlWithPageVisible.ts` | 页面可见时打开URL（REQ-34433新增） |
| `utils/richText.ts` | 富文本处理（REQ-34433更新） |
| `utils/flowTrack/` | 流量追踪模块 |
| `utils/arms.ts` | ARMS监控 |
| `utils/copilotRecord.ts` | Copilot记录 |
| `utils/repaymentRequest.js` | 还款请求 |
| `utils/repaymentUtils.js` | 还款工具 |
| `utils/trackPlatTool.js` | 平台追踪工具 |
| `utils/setPageDidVisibleCallback.ts` | 页面可见回调 ||
---

## 十、Mock 数据

| 文件 | 说明 |
|------|------|
| `mock/hbloandeal.js` | 还呗交易Mock |
| `mock/cashier.js` | 收银台Mock |
| `mock/dcp.js` | DCP Mock |
| `mock/repay-sold-detail.js` | 还款已售详情Mock |
| `mock/userauth.js` | 用户认证Mock |
| `mock/creditpay.js` | 信用支付Mock |
| `mock/vipship.js` | VIP会员Mock |
| `mock/scenarios/` | 场景Mock |

---

## 十一、配置

| 文件 | 说明 |
|------|------|
| `.umirc.ts` | Umi主配置 |
| `.umirc.offline.ts` | 离线环境配置 |
| `.umirc.dll.ts` | DLL配置 |
| `config/mpaas/` | mPaaS小程序配置 |
| `config/page-properties.js` | 页面属性 |

---

## 十二、脚本与构建

| 命令 | 说明 |
|------|------|
| `pnpm start` | 本地开发 |
| `pnpm build` | 生产构建 |
| `pnpm build:sit` | SIT构建 |
| `pnpm build:dev` | 开发环境构建 |
| `pnpm deploy` | 部署 |

---

## 十三、外部依赖关系图

```
businessweb (前端)
├── → hbloandeal         (services/hbloandeal.js)
├── → confplus           (services/confplus.js)
├── → 通用API            (services/api.js)
└── → 原生能力           (lib/nativeAbility.js)
```

---

## 十四、快速定位索引

| 要找什么 | 去哪里 |
|---------|-------|
| 还款首页 | `src/pages/repayment/index/` |
| 还款V3 | `src/pages/repayment/indexV3/` |
| 确认还款 | `src/pages/repayment/confirm/` |
| 还款结果 | `src/pages/repayment/result/` |
| 月账单 | `src/pages/repayment/monthBill/` |
| 协商还款 | `src/pages/repayment/negotiateRepayConfirm/` |
| DCP首页 | `src/pages/dcp/dcphome/` |
| DCP V2 | `src/pages/dcp/dcphomeV2/` |
| DCP账单 | `src/pages/dcpBill/billHome/` |
| 交易记录 | `src/pages/tradeRecord/home/` |
| 接口服务 | `src/services/` |
| 路由配置 | `src/routes.js` |
| 全局配置 | `.umirc.ts` |
| Mock数据 | `mock/` |

---

## 十五、变更日志

| 日期 | 变更 | 说明 |
|------|------|------|
| 2026-05-23 | v1.2.15 | cooperationRepay 大幅重构（新增 useSoldVcodeFlow 验证码流程、constants.ts）；services.js→services.ts 重命名为 TS；新增 types.ts 类型定义；删除 useLayout.js hook 和 flex.less；新增 adaptAPI.d.ts 类型文件；补充文档遗漏的 dcp/fallback、dcpBill/dcpMonthBill 页面及 lib 子模块 |
| 2026-04-29 | v1.2.14 | 修复交易记录空状态加载占位（空img替换为div），避免空src引发的问题 |
| 2026-04-28 | REQ-34433 | 新增协议勾选/引导弹窗体系（InsuranceAddOn、ModalFooter、Member、ProtocolGuideModal 重构） |
