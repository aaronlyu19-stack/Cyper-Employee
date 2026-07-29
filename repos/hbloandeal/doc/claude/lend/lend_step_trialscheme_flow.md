# 借款四步流程 - 试算(trialScheme)业务流程说明

> 流程ID: `PF-lendbiz20220310141858_migrate` (v3)
> 试算子流程ID: `PF-subflow20220413162127_migrate` (v7)
> 生成日期: 2026-03-09
> 时序图: [lend_step_trialscheme_sequence.puml](lend_step_trialscheme_sequence.puml)

## 一、概述

借款四步流程（`PF-lendbiz20220310141858_migrate`）是当前 hbloandeal 借款的主流程，通过 BizPlan 画布引擎驱动。试算（trialScheme）是借款四步中的**第二步**，负责根据用户的借款参数（金额、期数、还款方式、优惠券等）执行试算，返回组件化的试算页面数据。

### 已全量开启的配置（以下分支不再列出）

| 配置项 | 当前值 | 说明 |
|--------|--------|------|
| `layoutSchemeGrayManage` | 代码硬编码 `return true` | 试算始终走组件化布局路径，非组件化旧路径已废弃 |
| `hbloandeal_lend_parallel_gray_config` | 1 | 组件并行化全量开启，不走串行"组件运作"子流程 |
| `hbloandeal_page_factory_lend_gray` | 1 | 页面布局从 CMS 动态获取，不走固定配置 |
| `hitLendV4Gray` (重+轻) | 默认值均为1 | 借款4.0全量，低版本App走强制升级拦截 |

---

## 二、入口调用链

```
Controller (借款试算API)
    └── LendBizFlowProcess.trialScheme(TrialSchemeV2Req)
            │
            ├── 1. 设置借款耗时流水 (costTrackBizId)
            ├── 2. 缓存借款5.0标识 (lendV5Flag)
            ├── 3. 构建 LendReq，step="trialScheme"
            ├── 4. LendRunBizFlowManage.runBizFlow(lendReq, "trialScheme")
            │       └── 触发 BizPlan 画布引擎 (PF-lendbiz20220310141858_migrate v3)
            ├── 5. hbloandealLoanMapService.trialSchemeEnd() 记录结束
            └── 6. 设置 bizSchemeTrackId 埋点返回
```

**关键代码位置：**
- `LendBizFlowProcess.trialScheme()` → `hbloandeal-lend/.../bizflow/step/LendBizFlowProcess.java:120`
- `LendRunBizFlowManage.runBizFlow()` → `hbloandeal-lend/.../bizflow/LendRunBizFlowManage.java:63`

---

## 三、主流程画布（PF-lendbiz20220310141858_migrate v3）

### 试算路径

```
系统触发
  │
  ▼
[借款步骤处理] LendStepProcess
  │  提取 step="trialScheme"，写入 facts.lendStep
  ▼
<借款步骤分发> lendStep == "trialScheme"
  │
  ▼
[借款试算] TrialSchemeProcess
  │  1. 获取轻重类型 accountType
  │  2. 初始化试算上下文参数 (LendSchemeLayoutInfo)
  │  3. 设置 facts.isLayout = true（全量）
  │  4. 缓存 layoutType = true
  ▼
<是否走组件化> isLayout == true（全量走此路径）
  │
  ▼
[试算布局化] → 进入子流程 PF-subflow20220413162127_migrate
  │
  ▼
结束
```

**关键代码位置：**
- `LendStepProcess` → `hbloandeal-lend/.../bizflow/step/process/LendStepProcess.java`
- `TrialSchemeProcess` → `hbloandeal-lend/.../bizflow/step/process/TrialSchemeProcess.java`

---

## 四、试算子流程画布（PF-subflow20220413162127_migrate v7）

### 完整流程图

```
开始
  │
  ▼
[P1 轻重类型判断] P1AccountTypeProcess
  │  1. 记录进入试算流水 (storageSchemeRecord)
  │  2. 记录金额/还款方式/期数流水 (storageAmountRecord)
  │  3. 根据 accountType 写入 facts.isHeavy
  │  4. 读取并行灰度配置，写入 facts.isParallelGray=true（全量）
  │
  ▼
<重/轻分支> isHeavy ?
  │
  ├─── isHeavy=true ──────────────────┐
  │                                    │
  │                                    ▼
  │                     [P2 获取重页面布局] P2SchemeLayoutProcess
  │                       │  从CMS获取重资产组件布局列表（全量CMS）
  │                       │  初始化所有组件状态="0"
  │                       ▼
  │                     [P3 重基础RPC数据准备] P3BaseRpcPrepareProcess
  │                       │  (1) 路由处理 dealRoute:
  │                       │      - 判断是否需要重新路由（金额/期数/还款方式/优惠券变化）
  │                       │      - 不变则从缓存读取路由结果
  │                       │      - 变化则调用 LendRouteManage.lendRoute() 撮合资金方
  │                       │      - 处理期数降级、还款方式降级
  │                       │  (2) 试算与数据准备 dealTrialSchemeAndDataPrepare:
  │                       │      - 异步并行: 优惠券查询 + 银行卡列表 + 协议强弹查询
  │                       │      - 主线程: 调用 LendV2ObtainDataProcessor.obtainLendSchemeInfo() 试算
  │                       │      - 会员优惠券处理
  │                       ▼
  │                     <重转轻?> heavyToLight ?
  │                       │
  │                       ├── heavyToLight=true ──► [P5 数据映射] ──► 结束
  │                       │   (路由返回 lendConvertToken，
  │                       │    将 TryLendV2Info 转为对客响应)
  │                       │
  │                       └── heavyToLight=false（默认）
  │                            │
  │                            ▼
  │                     ┌──────────────────────┐
  │                     │  汇合点: 是否并行化     │◄──── 轻资产正常路径也汇入此处
  │                     └──────────────────────┘
  │
  └─── isHeavy=false（默认）──┐
                              │
                              ▼
               [P2 获取轻页面布局] P2LightSchemeLayoutProcess
                 │  从CMS获取轻资产组件布局列表（全量CMS）
                 │  初始化所有组件状态="0"
                 ▼
               [P3 轻基础RPC数据准备] P3LightBaseRpcPrepareProcess
                 │  (1) 从缓存获取tryLend阶段的路由结果 TryLendV2Info
                 │  (2) 分布式锁保护下初始化轻资产数据:
                 │      - 解析资金方/资产ID
                 │      - 缓存资金包信息
                 │      - 二次加工: washAgainMaxAmount/VipBank/DefaultBank/DefaultStage
                 │      - 构建轻资产固定话术
                 │  (3) 调用 LendV2ObtainDataProcessor.obtainLendSchemeInfo() 轻资产试算
                 │  (4) 试算异常处理: 特定错误码不抛异常，写入 lightTrialErrorFlag=true
                 ▼
               <是否异常?> lightTrialErrorFlag ?
                 │
                 ├── lightTrialErrorFlag=true
                 │     │
                 │     ▼
                 │   [轻资产异常分流] LightTrialErrorProcess
                 │     │  1. 解析嵌套异常信息，提取错误码
                 │     │  2. 根据错误码匹配分流配置 (lightTrialErrorRoutingConfig)
                 │     │  3. 动作类型:
                 │     │     - SHOW_LAST_TRIAL: 展示上次成功试算（无历史则降级为TOAST）
                 │     │     - JUMP_NEXT_FUND: 跳转下一资方（无可用资方则降级为ERROR_DIALOG）
                 │     │     - TOAST_ONLY / ERROR_DIALOG: 直接提示
                 │     │  4. 构建 LightTrialErrorInfo 返回
                 │     ▼
                 │   结束
                 │
                 └── 正常（默认）
                       │
                       ▼
                ┌──────────────────────┐
                │  汇合点: 是否并行化     │
                └──────────────────────┘
                       │
                       │  isParallelGray=true（全量走此路径）
                       ▼
               [P4 并行化处理] P4ParallelProcess
                 │  1. 获取全部页面组件列表
                 │  2. 根据 parallelComponentKeyListGroup 配置分组
                 │  3. 每组一个线程，通过线程池并行执行:
                 │     QUERY_DATA(查询数据) → HANDLE_DATA(处理数据) → BUILD_DATA(构建数据)
                 │  4. Future.get(10s) 等待所有组件完成
                 │  5. 执行组件去重 deleteRepeatedReference()
                 ▼
               [P4 数据拼装] P4DataAssemblyProcess
                 │  遍历已完成组件，执行 BUILD_DATA 补充拼装
                 │  删除重复引用的组件
                 ▼
               [P5 数据映射] P5DataMappingProcess
                 │  1. 记录成功试算流水
                 │  2. 设置 accountType 标记 (H/L)
                 │  3. 结果组件按 componentOrder 排序
                 │  4. 设置 needComponentProcess=true（前端组件化渲染标记）
                 │  5. 异步发送组件日志
                 │  6. 处理二次路由成功确认框
                 │  7. 设置借款5.1页面配置（银行卡固定、优惠券独立等）
                 │  8. ��换为对客响应 TrialSchemeV2RespForClient
                 │  9. 轻资产额外构建半屏弹窗
                 │  10. 设置 loanFundMode
                 ▼
               结束
```

---

## 五、关键节点详细说明

### 5.1 P1AccountTypeProcess - 轻重类型判断

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P1AccountTypeProcess.java` |
| 职责 | 判断用户资产类型（重/轻），设置并行标识 |
| 输出 facts | `isHeavy`(bool)、`isParallelGray`(bool=true全量) |
| 副作用 | 记录试算进入流水、金额流水 |

### 5.2 P2SchemeLayoutProcess / P2LightSchemeLayoutProcess - 获取页面布局

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P2SchemeLayoutProcess.java` |
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P2LightSchemeLayoutProcess.java` |
| 职责 | 从 CMS 获取对应资产类型的组件布局列表 |
| 关键调用 | `LendComponentDealService.queryComponentListByCMS()` |
| 输出 | 组件列表写入上下文 `LendSchemeLayoutInfo` |

### 5.3 P3BaseRpcPrepareProcess - 重资产RPC数据准备

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P3BaseRpcPrepareProcess.java` (878行，最复杂) |
| 职责 | 重资产路由 + 试算 + 优惠券/银行卡/协议并行查询 |
| 关键调用 | `LendRouteManage.lendRoute()`、`LendV2ObtainDataProcessor.obtainLendSchemeInfo()`、`LendV2CouponService.obtainCouponDetailBoV2()` |
| 输出 facts | `heavyToLight`(bool) - 重转轻标识 |
| 特殊处理 | 路由结果缓存复用、期数/还款方式降级、优惠券异步查询 |

### 5.4 P3LightBaseRpcPrepareProcess - 轻资产RPC数据准备

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P3LightBaseRpcPrepareProcess.java` |
| 职责 | 从缓存获取tryLend路由结果，初始化轻资产数据，执行轻资产试算 |
| 关键调用 | `LightTrialSchemeService.wash*()` 系列方法、`LendV2ObtainDataProcessor.obtainLendSchemeInfo()` |
| 输出 facts | `lightTrialErrorFlag`(bool) - 轻资产试算异常标识 |
| 特殊处理 | 分布式锁保护、特定错误码不抛异常而是走异常分流 |

### 5.5 LightTrialErrorProcess - 轻资产异常分流

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/LightTrialErrorProcess.java` |
| 职责 | 根据轻资产试算异常的错误码，决定对客展示策略 |
| 动作类型 | `SHOW_LAST_TRIAL`(展示上次成功试算) / `JUMP_NEXT_FUND`(跳转下一资方) / `TOAST_ONLY` / `ERROR_DIALOG` |

### 5.6 P4ParallelProcess - 组件并行化处理

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P4ParallelProcess.java` |
| 委托 | `ParallelSupportService.parallelProcess()` |
| 职责 | 按配置分组，多线程并行执行组件的 QUERY_DATA → HANDLE_DATA → BUILD_DATA |
| 超时 | 10秒 |

### 5.7 P5DataMappingProcess - 数据映射

| 项目 | 说明 |
|------|------|
| 文件 | `hbloandeal-lend/.../bizflow/layout/process/P5DataMappingProcess.java` |
| 职责 | 最终数据转换：排序组件、转换为对客响应、设置各类标记和配置 |
| 关键转换 | `TrialSchemeV2Resp` → `TrialSchemeV2RespForClient` |

---

## 六、流程关键分支说明

| 分支条件 | 触发场景 | 路径说明 |
|----------|----------|----------|
| `isHeavy=true` | 重资产用户 | P2重布局 → P3重RPC → (重转轻判断) → P4并行 → P5映射 |
| `isHeavy=false` | 轻资产用户 | P2轻布局 → P3轻RPC → (异常判断) → P4并行 → P5映射 |
| `heavyToLight=true` | 重资产路由后发生重转轻 | 跳过组件处理，直接 P5 数据映射返回 |
| `lightTrialErrorFlag=true` | 轻资产试算特定异常 | 走 LightTrialErrorProcess 异常分流，直接结束 |

### 已废弃（全量后不走的路径）

| 分支 | 废弃原因 |
|------|----------|
| `isLayout=false` (TrialSchemeProcess) | `layoutSchemeGrayManage` 代码硬编码返回 `true`，非组件化路径已废弃 |
| `isParallelGray=false` → 串行"组件运作"子流程 | `hbloandeal_lend_parallel_gray_config=1` 全量 |
| 固定配置布局（非CMS） | `hbloandeal_page_factory_lend_gray=1` 全量 |
| `hitLendV4Gray=false` → 强制升级拦截 | V4灰度重/轻默认值均为1，仅极低版本触发 |
| `loopFlag=true` → 组件运作循环 | 并行化全量后，不再经过"是否循环"判断节点 |

---

## 七、子组件业务处理详情

> 详细时序图：
> - 重资产：[lend_step_trialscheme_component_sequence.puml](lend_step_trialscheme_component_sequence.puml)
> - 轻资产：[lend_step_trialscheme_light_component_sequence.puml](lend_step_trialscheme_light_component_sequence.puml)

### 7.1 组件执行架构

每个组件通过模板方法模式执行三阶段处理：

```
LendSchemeBaseManage.executeComponent(enum, handleType, context)
  → switch(enum) → 具体组件.dealData(handleType, context, enum)
    → LendBaseComponent.dealData()  [模板方法]
      → switch(handleType):
          QUERY_DATA  → this.query(context)        // 数据预加载
          HANDLE_DATA → this.handle(context, enum)   // 核心业务逻辑
          BUILD_DATA  → this.buildFree()/build()     // 组装输出到响应
```

### 7.2 重资产组件列表（19个）

| 组件 | 类名 | query() | handle() 核心逻辑 | build() | 外部依赖 |
|------|------|---------|-------------------|---------|----------|
| LEND_TITLE | LendTitleLayoutComponent | processEnd | - | 读取Nacos标题配置,按bizType匹配 | Cache, Configs |
| LEND_AMOUNT | LendAmountLayoutComponent | - | 数据透传(P3已填充) | - | 无 |
| LEND_COUPON_MARKET | LendCouponMarketLayoutComponent | - | **最复杂**: 构建营销策略参数→resolveTrialSchemeProcess()获取营销券 | 设入响应 | Cache, RepaymentService, CouponMarketManage |
| LEND_STAGE | LendStageLayoutComponent | - | 数据透传(P3已填充) | - | 无 |
| LEND_REPAY_METHOD | LendRepayMethodLayoutComponent | - | obtainTryLendV2Info()处理老流程+buildRepayMethod()构建H5还款方式 | 设入响应 | Cache, TrialSchemeV2Service, RepayMethodService |
| LEND_REPAY_PLAN | LendRepayPlanLayoutComponent | - | 校验试算结果→obtainRepayDetailInfo()计算还款计划明细 | 设入响应 | RepaymentService |
| LEND_CARD | LendCardLayoutComponent | **获取银行卡**(P3异步兜底) | 缓存金额/期数,提取放款卡/还款卡/开关 | 设入响应 | ObtainDataProcessor(cardengine), Cache |
| LEND_COUPON | LendCouponLayoutComponent | - | 从上下文取优惠券(P3已预获取),写入组件列表 | 设入响应 | 无(纯透传) |
| LEND_DISCOUNT | LendDiscountLayoutComponent | - | proxyCostLendDiscount()获取降息优惠+记录流水 | 设入响应 | DiscountService, RecordService |
| LEND_PERSONAL | LendPersonalSupplementComponent | - | proxyCostPersonalSupplement()获取收入/婚姻/公司/学历+记录流水 | 设入响应 | PersonalInfoService, RecordService |
| LEND_OCCUPATION | LendOccupationLayoutComponent | - | proxyCostLendOccupation()获取职业信息+记录流水 | 设入响应 | ProfessionService, RecordService |
| LEND_VIP | LendVipLayoutComponent | - | 判断权益/会员分支→构建弹窗/toast配置 | - | Cache, Configs |
| LEND_LOCATION | LendLocationLayoutComponent | - | proxyCostLendLocation()获取所在地+V5位置适配 | 设入响应 | LocationService, Cache |
| LEND_PURPOSE | LendPurposeLayoutComponent | - | proxyCostLendPurpose()获取用途列表+构建默认用途+缓存选中用途 | 设入响应 | PurposeService, TrialSchemeV2Service, Cache |
| LEND_AGREEMENT | LendAgreementLayoutComponent | - | proxyCostAgreement()生成协议信息(需银行卡数据)+记录协议强弹 | 设入响应 | AgreementService, ObtainDataProcessor, RecordService |
| LEND_RATE | LendRateLayoutComponent | - | proxyCostLendRate()→lendRateManage()计算利率 | 设入响应 | RateManage, Cache |
| LEND_BANK_RATE | LendBankRateLayoutComponent | - | signBankRateInfo()根据资方+IRR前置信息生成资方利率 | 设入响应 | TrialSchemeV2Service, Cache |
| LEND_SUBMIT_BUTTON | LendSubmitButtonLayoutComponent | - | getAgreementSubmitButton()获取按钮文案+判断固定底部开关 | 设入响应 | TrialSchemeV2Service, Configs |
| LEND_OPEN_ACCOUNT | LendOpenAccountLayoutComponent | - | obtainAssetOpenAccountAgreement()获取资方开户协议 | 设入响应 | FaceIdentifyService, Cache |

### 7.3 轻资产组件列表（18个）

#### 轻资产特有组件（10个）

| 组件 | 类名 | query() | handle() 核心逻辑 | build() | 外部依赖 |
|------|------|---------|-------------------|---------|----------|
| LEND_LIGHT_TITLE | LendLightTitleLayoutComponent | - | 读取轻资产标题配置,按bizType匹配 | - | Cache, Configs |
| LEND_LIGHT_DISCOUNT | LendLightDiscountLayoutComponent | - | raiseWithReduction()获取提额降息→buildLendLowerInterestRate()→**存入上下文供下游复用** | 设入响应 | LightTrialSchemeService |
| LEND_LIGHT_COUPON_MARKET | LendLightCouponMarketLayoutComponent | - | 复用上游RaiseWithReductionBo→buildLightLendMarket()构建营销券 | - | LightTrialSchemeService |
| LEND_LIGHT_STAGE | LendLightStageLayoutComponent | - | buildLightH5StageInfo()加工分期数据(原地修改bankBorrowInfo) | - | LightTrialSchemeService |
| LEND_LIGHT_REPAY_METHOD | LendLightRepayMethodLayoutComponent | - | buildLightH5RepaymentMethodInfo()加工还款方式(原地修改) | - | LightTrialSchemeService |
| LEND_LIGHT_REPAY_PLAN | LendLightRepayPlanLayoutComponent | - | 复用RaiseWithReductionBo→buildRepayPlanLightInfo()构建还款计划 | 设入响应 | LightTrialSchemeService |
| LEND_LIGHT_BANK | LendLightBankLayoutComponent | - | getDisplayNameToGuest()获取放款机构展示名 | 设入响应 | AssetBankConfigService, Cache |
| LEND_LIGHT_PERSONAL | LendLightPersonalComponent | - | lightPersonalInformation()获取收入/婚姻/公司/学历 | 设入响应 | LightTrialSchemeService, Cache |
| LEND_LIGHT_LOCATION | LendLightLocationLayoutComponent | - | proxyCostLendLocation()获取所在地+V5位置适配 | 设入响应 | LocationService, Cache |
| LEND_LIGHT_RATE | LendLightRateLayoutComponent | - | 复用RaiseWithReductionBo→buildLightRateInfo()构建利率 | 设入响应 | TrialSchemeV2Service, LightTrialSchemeService, Cache |

#### 轻资产复用的共享组件（8个）

| 组件 | 说明 |
|------|------|
| LEND_AMOUNT | 借款金额，逻辑与重资产一致 |
| LEND_CARD | 银行卡，逻辑与重资产一致 |
| LEND_OCCUPATION | 职业信息，逻辑与重资产一致 |
| LEND_VIP | 会员/权益，逻辑与重资产一致 |
| LEND_UNION | 联合贷/排队借款，V5检查联合贷配置或调用checkUnion() |
| LEND_AGREEMENT | 借款协议，逻辑与重资产一致 |
| LEND_PURPOSE | 借款用途，逻辑与重资产一致 |
| LEND_SUBMIT_BUTTON | 提交按钮，逻辑与重资产一致 |

### 7.4 轻资产组件间数据依赖关系

```
LEND_LIGHT_DISCOUNT (降息组件)
  │  首先调用 raiseWithReduction() 获取提额降息信息
  │  将 RaiseWithReductionBo 存入上下文
  │
  ├── LEND_LIGHT_COUPON_MARKET (营销券) → 从上下文取 RaiseWithReductionBo
  ├── LEND_LIGHT_REPAY_PLAN (还款计划)  → 从上下文取 RaiseWithReductionBo
  └── LEND_LIGHT_RATE (利率)            → 从上下文取 RaiseWithReductionBo
```

**注意**: 这4个组件均在线程5中串行执行，因此上下文数据共享是线程安全的。若这些组件被拆分到不同线程，需要额外的同步机制。

---

## 八、外部服务依赖

| 服务 | 用途 | 调用位置 |
|------|------|----------|
| lendengine (LendRouteManage) | 借款路由/撮合资金方 | P3重RPC |
| lendengine (LendV2ObtainDataProcessor) | 试算方案计算 | P3重/轻RPC |
| couponfront (LendV2CouponService) | 优惠券查询 | P3重RPC |
| cardengine | 银行卡列表查询 | P3重RPC, LEND_CARD组件 |
| CMS (LendComponentDealService) | 页面组件布局 | P2重/轻布局 |
| Redis | 路由缓存/试算缓存/分布式锁 | 多个节点 |
| LendCouponMarketManage | 营销优惠券策略 | LEND_COUPON_MARKET组件 |
| LendRateDiscountService | 降息优惠 | LEND_DISCOUNT组件 |
| PersonalInformationService | 个人信息补全 | LEND_PERSONAL组件 |
| UserProfessionConfigService | 职业信息 | LEND_OCCUPATION组件 |
| LendLocationService | 所在地信息 | LEND_LOCATION/LEND_LIGHT_LOCATION组件 |
| LendPurposeService | 借款用途 | LEND_PURPOSE组件 |
| AgreementAppendService | 协议生成 | LEND_AGREEMENT组件 |
| LendRateManage | 利率计算 | LEND_RATE组件 |
| FaceIdentifyService | 开户协议 | LEND_OPEN_ACCOUNT组件 |
| LightTrialSchemeService | 轻资产试算(提额降息/分期/还款方式/还款计划/个人信息) | 多个轻资产组件 |
| AssetBankConfigService | 资方展示配置 | LEND_LIGHT_BANK组件 |
| UnionLoanService | 联合贷资格校验 | LEND_UNION组件 |
