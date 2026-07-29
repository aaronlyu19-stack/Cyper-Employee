# 息费明细弹窗协议流程说明（REQ-34839）

> 需求：REQ-34839 息费明细改造
> 生成日期：2026-06-16
> 相关代码：
> - `AgreePbcAgreementResolver`（贷前协议编排）→ `hbloandeal-base/.../service/lendv2/prelend/AgreePbcAgreementResolver.java`
> - `AgreementAppendService`（协议组装/静态协议查询）→ `hbloandeal-base/.../service/impl/AgreementAppendService.java`
> - `LendV2CacheService`（路由资方缓存）→ `hbloandeal-base/.../service/lendv2/component/LendV2CacheService.java`

## 一、概述

息费明细弹窗是借款**贷前（preLend）协议环节**的一个改造：当灰度命中时，协议强弹弹窗不再只展示「当前借款资方」的协议，而是**按多个外露资方分组**展示（每个资方一个 tab，含该资方协议 + 息费明细）。

与原有单资方强弹协议流程（V1）共存，由灰度开关 + 路由资方缓存共同决定走哪条路径。

### 关键概念

| 概念 | 说明 |
|------|------|
| 路由资方大列表 | lendengine 路由返回的多资方列表（`List<RoutableFundBo>`，含 assetId/bankCode/fundGuaranteeMode/feeRate 等），借款4.0 试算时缓存 |
| 外露资方 | 从路由大列表按 bank 去重、截取前 N（`CostDetailConfig.lenderCount`）个，作为弹窗展示资方 |
| 固定借款协议 | 来自本地配置 `hbloandeal_agreement_pop_v2_config` 的借款协议，追加在每个资方协议列表末尾 |
| 强弹协议 | 协议系统（contract）返回的 `isForceRead` 协议 + 人行协议 |

---

## 二、路由资方列表的缓存来源

息费明细的资方维度数据，源头是借款4.0 试算路由结果，在试算阶段写入缓存：

```
LendRouteManage.cacheData()                         （hbloandeal-base/.../lendv4/trialScheme/LendRouteManage.java:263）
  └── lendRouteResp.getRoutableFundList()           lendengine 路由返回的大列表
        └── cacheService.cacheCostDetailRouteAssetList(loanLifeToken, routableFundList)   （:273）
```

- 缓存写入：`LendV2CacheService.cacheCostDetailRouteAssetList()`（`LendV2CacheService.java:3026`），key = `COST_DETAIL_ROUTE_ASSET_LIST + loanLifeToken`。
- 缓存读取：`LendV2CacheService.getCostDetailRouteAssetList()`（`LendV2CacheService.java:3045`）。

`RoutableFundBo`（lendengine-common）字段：`assetId`、`bankCode`、`lendInstitution`、`inSortableFundList`、`priority`、`fundGuaranteeMode`、`feeRate`（已是百分数口径）。

---

## 三、协议弹窗构建流程（贷前 pbcAgreement）

### 入口分支

```
AgreePbcAgreementResolver.pbcAgreement()            （AgreePbcAgreementResolver.java:182）
  │
  ├── isCostDetailEnabled(loanLifeToken) == true     （:1057；灰度开关开 && 路由资方缓存非空）
  │     └── resolveCostDetailAgreementV2()  → 息费明细弹窗（V2，本文档）
  │
  └── 否则 resolvePbcAgreementV1()                    原有单资方强弹协议流程
```

### V2 构建链

```
buildCostDetailAgreement()                           （:1077）
  ├── 1. getCostDetailRouteAssetList()               读路由资方缓存
  ├── 2. resolveExposedLenders()                     解析外露资方（按 bank 去重，取前 N 个）
  ├── 3. buildPbcAgreements()                        人行强弹协议（needPeopleCredit 时）
  ├── 4. fetchLenderAgreementsBatch()                批量拉协议 + 组装按资方分组列表   （:1133）
  └── 5. buildCostDetailResponse()                   组装弹窗级字段（标题/按钮/倒计时/样式）
```

### fetchLenderAgreementsBatch 内部

```
fetchLenderAgreementsBatch()                         （:1133）
  ├── buildAgreementContextParams()                  统一组装协议上下文参数 baseParams   （:1224）
  │     └── 置 appendAssetParam=true（息费明细场景标记）
  ├── buildBaseAgreementReq(baseParams)              构建批量协议请求（清空 condition.banks/assetIds）
  ├── agreementAppendService.getStaticContractsBatch()  单次批量调协议平台 showStaticCatalogsV5Batch
  └── buildLenderAgreementsByExposedOrder()          按外露资方顺序回填
        └── mapToLenderAgreement(contracts, pbcAgreements, baseParams)   （:1276）
```

### mapToLenderAgreement — 单资方协议组装

```
mapToLenderAgreement()                               （:1276）
  ├── 1. extractForceReadAgreements()                协议系统 isForceRead 协议  → fixedLendAgreement=false
  ├── 2. addAll(pbcAgreements)                       人行强弹协议             → fixedLendAgreement=false
  ├── 3. 若以上为空 → return null（该资方不展示，固定协议只追加给已有协议的资方）
  └── 4. addAll(buildFixedConfigAgreements(bank, assetId, baseParams))     （:1315）
            末尾追加固定借款协议         → fixedLendAgreement=true
```

> **`PbcAgreementV2.fixedLendAgreement`**：区分协议来源。`true`=配置固定外露的借款协议（列表末尾）；`false`=协议系统强弹/人行协议。前端据此区分渲染。

---

## 四、固定借款协议链接的拼接

固定借款协议来自配置 `hbloandeal_agreement_pop_v2_config`，按**各资方自己的 bankCode** 取（缺失回退 `default`）。

```
AgreementAppendService.getFixedConfigAgreements(assetBank, assetId, params)   （AgreementAppendService.java:1245）
  ├── 按 assetBank 取配置（缺失回退 default）
  ├── params.toBuilder().assetBank(assetBank).assetId(assetId)               派生该资方参数（不污染共享 baseParams）
  └── handleAgreementUrlParams() 逐条拼接链接参数                              （:1212）
```

`handleAgreementUrlParams` 拼接的参数：`loanLifeToken/uid/repayCardId/lendCardId/stage/lendAmount/lendType/hasSelectedEquity`；
当 `params.appendAssetParam == true`（息费明细场景）时，**额外拼接** `assetBank`、`assetId`。

> 用参数标记 `appendAssetParam` 而非全局开关来 gate，是因为 `handleAgreementUrlParams` 被 V1（getAssetLoanAgreementNew）与本流程共用，避免影响其它流程。

---

## 五、点击查看协议 → /getStaticAgreementList（按资方实时查询）

固定借款协议链接尾部带了 `assetBank`/`assetId`，用户点击后回传到 `/getStaticAgreementList`，**走息费明细新分支**（实时查询，不读试算缓存）。

```
AgreementAppendService.getStaticAgreementList(req, commonRequestParams)       （:262）
  │
  ├── req.assetBank 与 req.assetId 均非空？
  │     └── 是 → getStaticAgreementByAsset(req)        息费明细新分支            （:287）
  │
  └── 否 → 原有开关路由（getStaticAgreementNew / getStaticAgreementOld）
```

### getStaticAgreementByAsset

```
getStaticAgreementByAsset()                          （:287）
  ├── 用 req 的 assetBank/assetId 构建 paramsBo，并置 useRouteAssetCostInfo=true
  ├── getStaticContractsResp(paramsBo)                实时调协议系统 showStaticCatalogsV5
  └── buildStaticAgreementResp()                      组装静态协议列表返回
```

### buildStaticContractReq 的担保模式/费率取值（关键）

```
buildStaticContractReq(params)                        （:1374）
  guaranteeModel = queryFundGuaranteeMode(loanLifeToken)     默认：借款级缓存
  feeRate        = queryCapitalIRRPreposition(loanLifeToken) 默认：借款级缓存（内部 ×100 转百分数）
  │
  └── 若 params.useRouteAssetCostInfo == true：
        matchRouteAsset(loanLifeToken, assetBank, assetId)   按 bank+assetId 匹配路由缓存资方  （:1445）
          ├── guaranteeModel = routeAsset.getFundGuaranteeMode()
          └── feeRate        = routeAsset.getFeeRate().stripTrailingZeros().toPlainString()
                               （routeAsset.feeRate 下游已是百分数口径，不再 ×100）
```

> **为什么按资方取**：多资方弹窗下每个资方的担保模式/费率不同，试算缓存只保存「主借款资方」上下文，因此点击场景必须按该资方从路由缓存取，否则担保模式/费率会错。
>
> **口径一致性**：旧路径 `queryCapitalIRRPreposition` 读缓存原始小数后 ×100 转百分数；`RoutableFundBo.feeRate` 下游已转百分数，故新路径不再 ×100，两条路径最终都输出百分数。

---

## 六、场景标记一览（避免共用方法互相影响）

| 标记（AgreementContextParamsBo） | 置位位置 | 作用 |
|---|---|---|
| `appendAssetParam` | `buildAgreementContextParams`（批量流程） | `handleAgreementUrlParams` 时在协议链接尾部拼 assetBank/assetId |
| `useRouteAssetCostInfo` | `getStaticAgreementByAsset`（点击流程） | `buildStaticContractReq` 时按资方从路由缓存取 guaranteeModel/feeRate |

两个标记相互独立、各自只在对应流程置位，不影响 V1 及批量流程的既有行为。

---

## 七、关键代码位置速查

| 功能 | 位置 |
|------|------|
| 贷前协议入口/分支 | `AgreePbcAgreementResolver.pbcAgreement` :182 |
| 灰度判断 | `isCostDetailEnabled` :1057 |
| 弹窗构建主链 | `buildCostDetailAgreement` :1077 |
| 批量拉协议 | `fetchLenderAgreementsBatch` :1133 |
| 上下文参数组装 | `buildAgreementContextParams` :1224 |
| 单资方协议组装 | `mapToLenderAgreement` :1276 |
| 固定协议转换 | `buildFixedConfigAgreements` :1315 |
| 固定协议取配置+拼链接 | `AgreementAppendService.getFixedConfigAgreements` :1245 |
| 链接参数拼接 | `handleAgreementUrlParams` :1212 |
| 静态协议入口/分支 | `getStaticAgreementList` :262 |
| 按资方实时查协议 | `getStaticAgreementByAsset` :287 |
| 协议系统请求组装 | `buildStaticContractReq` :1374 |
| 路由资方匹配 | `matchRouteAsset` :1445 |
| 路由资方缓存写/读 | `LendV2CacheService.cacheCostDetailRouteAssetList` :3026 / `getCostDetailRouteAssetList` :3045 |
| 路由缓存写入触发 | `LendRouteManage.cacheData` :273 |