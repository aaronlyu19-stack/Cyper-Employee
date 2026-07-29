# LendEngine 核心流程索引文档

> **用途**: 需求进来时，根据需求描述快速定位需要修改的流程和代码
> **维护人**: Claude + User
> **更新时间**: 2026-03-05

---

## 📋 流程总览

| 序号 | 流程名称 | 文档路径 | 业务类型 | 触发入口 | 核心Service |
|------|---------|---------|---------|---------|------------|
| 1 | 借款撮合 | [01-重资产-借款撮合.md](./01-重资产-借款撮合.md) | 重资产(CASH) | `POST /lendV3/lendMatchV2` | `LendMatchV2Service` |
| 2 | 借款路由 | [02-重资产-借款路由.md](./02-重资产-借款路由.md) | 重资产(CASH) | `GET /lendV3/lendRoute` | `LendRouteV3Service` |
| 3 | 借款试算 | [03-重资产-借款试算.md](./03-重资产-借款试算.md) | 重资产(CASH) | `POST /lend/lend_scheme` | `LoanCoreTrialService` |
| 4 | 借款提交 | [04-重资产-借款提交-BizFlow完整流程.md](./04-重资产-借款提交-BizFlow完整流程.md) | 重资产(CASH) | `POST /lend/lend_confirm` | `LendApplyCommitService` |

---

## 🔍 快速定位表

### 按需求关键词定位

| 需求关键词 | 可能涉及的流程 | 说明 |
|-----------|---------------|------|
| 额度、可用额度、可借额度 | 流程1: 借款撮合 | 额度查询和匹配 |
| 资方、资金方、路由、匹配资方 | 流程2: 借款路由 | 资方筛选和路由 |
| 费率、利息、费用、还款计划、每期应还 | 流程3: 借款试算 | 费用计算 |
| 提交借款、确认借款、放款、审核 | 流程4: 借款提交 | 申请提交和放款 |
| 风险阻断、风控、补件 | 流程1: 借款撮合 | 风控前置检查 |
| 权益、息差、优惠 | 流程2/3 | 权益相关处理 |
| 重转轻、轻资产 | 流程2 | 重资产转轻资产逻辑 |

### 按接口路径定位

| 接口路径 | 对应流程 | 业务类型 |
|---------|---------|---------|
| `POST /lendV3/lendMatchV2` | 借款撮合 | 重资产/轻资产 |
| `GET /lendV3/lendRoute` | 借款路由 | 重资产 |
| `POST /lend/lend_scheme` | 借款试算 | 重资产/轻资产 |
| `POST /lend/lend_confirm` | 借款提交 | 重资产/轻资产 |

### 按代码模块定位

| 模块包路径 | 负责流程 | 说明 |
|-----------|---------|------|
| `cn.caijiajia.lendengine.service.lend.v4.service` | 借款撮合 | LendMatchV2Service |
| `cn.caijiajia.lendengine.service.lend.v3` | 借款路由 | LendRouteV3Service |
| `cn.caijiajia.lendengine.service.trial` | 借款试算 | LoanCoreTrialService |
| `cn.caijiajia.lendengine.lendapply.service` | 借款提交 | LendApplyCommitService |
| `cn.caijiajia.lendengine.lendapply.bizflow` | 借款提交 | BizFlow流程处理 |

---

## 📖 流程详情

### 流程1: 借款撮合 (LendMatchV2)

**功能**: 返回用户可用额度、还款方式、分期方案列表，前置风控检查

**触发条件**: 用户进入借款页面，发起撮合请求

**核心逻辑**:
1. 查询用户可用额度
2. 获取产品配置的分期方案
3. 额度与方案匹配筛选
4. 风控前置检查（风险阻断、补件项）

**关键类**:
- Controller: `LendV3Controller.lendMatchV2()`
- Service: `LendMatchV2Service`
- Domain: `LendMatchV2Domain`

**外部依赖**:
- loan 服务（额度查询）
- realrisk 服务（风控检查）

---

### 流程2: 借款路由 (LendRouteV3)

**功能**: 根据用户选择的金额、期数，路由匹配最优资方

**触发条件**: 用户选择借款金额和分期数后，发起路由请求

**核心逻辑**:
1. 计算产品编码
2. 获取用户输入项
3. 执行BizFlow流程（资方筛选、额度校验、风控过滤等）
4. 返回匹配的资方和分期方案

**关键类**:
- Controller: `LendV3Controller.lendRoute()`
- Service: `LendRouteV3Service`
- BizFlow: `PF-lendbiz20201104101455_migrate`

**外部依赖**:
- loan 服务
- fundconfig 服务（资方配置）
- decisionflow（决策引擎）

---

### 流程3: 借款试算 (LoanCoreTrial)

**功能**: 计算借款费用明细，生成还款计划

**触发条件**: 用户确认借款金额和分期数后，发起试算请求

**核心逻辑**:
1. 参数校验
2. 调用费用计算服务
3. 生成每期还款计划
4. 计算总利息、总费用
5. 处理权益息差（重资产）
6. 处理24利率试算（重资产）

**关键类**:
- Controller: `LendController.trailLendScheme()`
- Service: `LoanCoreTrialService`
- Resolver: `HeavyTrialV2Resolver`

**外部依赖**:
- feecalculator 服务（费用计算）
- loan 服务

---

### 流程4: 借款提交 (LendApplyCommit)

**功能**: 提交借款申请，触发BizFlow执行审核和放款

**触发条件**: 用户确认借款，发起提交请求

**核心逻辑**:
1. 参数校验
2. 构建提交上下文
3. 执行BizFlow流程（风控审核、资方放款等）
4. 创建LendApply记录
5. 调用loan服务创建订单
6. 触发放款

**关键类**:
- Controller: `LendController.confirmLend()`
- Service: `LendApplyCommitService`
- BizFlow: `PF-lendbizLendEngine_LendApply_HeavyAsset_Commit_migrate`

**外部依赖**:
- loan 服务（订单创建）
- paymentcore（支付处理）
- realrisk（风控审核）

---

## 🛠️ 常用排查清单

### 额度问题

- [ ] 检查 `LendMatchV2Service` 中的额度查询逻辑
- [ ] 检查 loan 服务额度返回
- [ ] 检查产品配置中的额度范围

### 资方路由问题

- [ ] 检查 `LendRouteV3Service` 资方筛选逻辑
- [ ] 检查 BizFlow 节点配置
- [ ] 检查 fundconfig 资方配置
- [ ] 检查决策引擎规则

### 费用计算问题

- [ ] 检查 `LoanCoreTrialService` 试算逻辑
- [ ] 检查 feecalculator 服务返回
- [ ] 检查产品费率配置
- [ ] 检查权益息差计算

### 提交放款问题

- [ ] 检查 `LendApplyCommitService` 提交逻辑
- [ ] 检查 BizFlow 节点执行状态
- [ ] 检查风控审核结果
- [ ] 检查放款结果回调

---

## 📞 支持

如有流程相关问题，请参考各流程详情文档。

**相关文档**:
- [借款撮合文档](./01-重资产-借款撮合.md)
- [借款路由文档](./02-重资产-借款路由.md)
- [借款试算文档](./03-重资产-借款试算.md)
- [借款提交文档](./04-重资产-借款提交-BizFlow完整流程.md)
- [风控审核子流程](./04-1-风控审核子流程.md)
- [资方放款子流程](./04-2-资方放款子流程.md)
