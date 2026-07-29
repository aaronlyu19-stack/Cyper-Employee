# REQ-34147 LE 对接权益资金验单流程 - 技术设计文档

## 1. 背景

### 1.1 需求（必填）
- **需求文档**: [https://wiki.caijj.net/pages/viewpage.action?pageId=413476350](https://wiki.caijj.net/pages/viewpage.action?pageId=413476350)
- **JIRA**: REQ-34147
- **需求概述**: 在现有的重资产路由验单子流程中增加资方配置支持权益的判断逻辑，使验单人员发起验单时可以选择支持权益的流程，完成权益验证。

### 1.2 概要设计（如有）
[待补充]

### 1.3 术语表
| 术语 | 解释 |
|------|------|
| 验单子流程 | TEST 方式的路由流程，仅加载资方配置后进行资金包可用性验证，跳过头寸、准入、客群、策略等中间环节 |
| 权益 | 借款权益，通过调用 vipship 系统创建权益订单，为用户提供利率优惠等福利 |
| 对客利率 | 展示给用户的实际借款利率，通过 LendRouteV3Resp.equityCustomerRate 字段透传 |

### 1.4 设计前提
- 验单子流程已有独立 BizFlow：`PF-subflow20210525135428_migrate`
- 资方配置中心已有是否支持权益的配置字段
- 不考虑灰度策略和白名单管理机制
- 不需要考虑异常降级处理

---

## 2. 功能设计（必填）

### 功能矩阵
| 功能名 | 功能描述 | 功能分级 |
|--------|----------|----------|
| 验单子流程权益判断 | 根据资方配置判断是否支持权益流程 | A-核心 |
| 对客利率透传 | 将权益利率透传到会员系统 | A-核心 |
| HOLD 单豁免 | 白名单用户所有资方均不执行 HOLD 单 | A-核心 |

### 2.1 验单子流程权益判断设计

#### 2.1.1 功能设计

**核心类图**:
```
┌─────────────────────────────────────────────────────────────┐
│                  LendRouteV3Service                          │
│  - lendRoute(LendRouteV3Req req)                             │
│    - doLendRoute() → testProcess (验单子流程)                 │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                  FundInsAssemblyV3Service                    │
│  - process()                                                 │
│    - 获取权益信息                                            │
│    - isSupportEquity? → 调用 equityService                   │
└─────────────────────────────────────────────────────────────┘
                              ↓
┌─────────────────────────────────────────────────────────────┐
│                   EquityService                              │
│  - getHeavyEquityConf(bank, uid, productClass)               │
│  - createEquityOrder(equityInfo)                             │
└─────────────────────────────────────────────────────────────┘
```

**时序图**:
```mermaid
sequenceDiagram
    participant Client
    participant LendV3Controller
    participant LendRouteV3Service
    participant BizFlow Engine
    participant FundInsAssemblyV3Service
    participant EquityService
    participant Vipship System

    Client->>LendV3Controller: GET /lendV3/lendRoute (testProcess)
    LendV3Controller->>LendRouteV3Service: lendRoute(req)
    LendRouteV3Service->>BizFlow Engine: runStatelessBizFlow(testProcess)

    BizFlow Engine->>FundConfigV3Service: load fund config
    FundConfigV3Service-->>BizFlow Engine: 返回资方配置

    BizFlow Engine->>FundInsAssemblyV3Service: process()
    FundInsAssemblyV3Service->>FundInsAssemblyV3Service: 检查资方是否支持权益

    alt 资方支持权益
        FundInsAssemblyV3Service->>EquityService: getHeavyEquityConf()
        EquityService-->>FundInsAssemblyV3Service: 返回权益配置

        FundInsAssemblyV3Service->>FundInsAssemblyV3Service: 计算 equityCustomerRate
        FundInsAssemblyV3Service->>Vipship System: equityNotice/equityCreate

        Vipship System-->>FundInsAssemblyV3Service: 返回权益结果
        FundInsAssemblyV3Service->>FundInsAssemblyV3Service: 设置 equityCustomerRate
    end

    FundInsAssemblyV3Service-->>BizFlow Engine: 返回路由结果
    BizFlow Engine-->>LendRouteV3Service: 返回 Context
    LendRouteV3Service->>LendRouteV3Service: arrangeResp()
    LendRouteV3Service-->>LendV3Controller: LendRouteV3Resp
    LendV3Controller-->>Client: HTTP Response
```

**流程说明**:
1. 验单人员发起验单请求，指定 `lendRouteWay=TEST`
2. BizFlow 引擎执行验单子流程（testProcess）
3. `FundInsAssemblyV3Service` 节点加载资方配置后，根据配置的 `supportEquity` 标志判断是否需要走权益流程
4. 如果支持权益，则调用 `EquityService.getHeavyEquityConf()` 获取权益配置和利率
5. 将对客利率 `equityCustomerRate` 写入响应对象，同时透传给会员系统（vipship）

#### 2.1.2 接口详细设计

##### 改造点 1: FundInsAssemblyV3Service 节点增强
- **修改文件**: `/lendengine/src/main/java/cn/caijiajia/lendengine/service/lend/v3/bizflow/FundInsAssemblyV3Service.java`
- **新增方法**: `processEquityInfo(LendRouteContextV3 context)`
- **新增逻辑**:
```java
// 1. 判断资方是否支持权益
boolean isSupportEquity = fundConfigService.isSupportEquity(bank); // 从资方配置中读取
if (!isSupportEquity) {
    return; // 不支持权益，直接返回
}

// 2. 获取权益配置
EquityConf equityConf = equityService.getHeavyEquityConf(
    bank,
    context.getLendRouteBoV3().getUid(),
    context.getLendRouteBoV3().getAssetProductId()
);

// 3. 计算对客利率并写入响应
if (equityConf != null && BooleanUtils.isTrue(equityConf.getIsOpen())) {
    BigDecimal equityRate = calculateEquityRate(context, equityConf);
    context.getLendRouteV3Resp().setEquityCustomerRate(equityRate);
}
```

##### 改造点 2: LendRouteV3Req 增加 supportEquity 参数透传
- **修改文件**: `/lendengine-common/src/main/java/cn/caijiajia/lendengine/common/req/LendRouteV3Req.java`
- **现有字段**: `Boolean supportEquity` （已在文档中发现该字段）
- **用途**: 验单人员发起请求时可指定是否支持权益流程

##### 改造点 3: LendRouteV3Resp 对客利率字段
- **修改文件**: `/lendengine-common/src/main/java/cn/caijiajia/lendengine/common/resp/LendRouteV3Resp.java`
- **现有字段**: `BigDecimal equityCustomerRate` （已在文档中发现该字段）
- **用途**: 将对客利率透传到前端和会员系统

#### 2.1.3 MQ 设计
本次需求不涉及 MQ 消息队列改造。

#### 2.1.4 调度任务设计
本次需求不涉及调度任务改造。

#### 2.1.5 配置项设计

| 配置编码 | 配置值 | 必要性说明 | 维护说明 |
|----------|--------|-----------|----------|
| fundConfig.supportEquity | Boolean | 资方配置中心的字段，标识该资方是否支持权益流程 | 已在现有资方配置中存在，无需新增 |
| equity.isOpen | Boolean | 权益开关，控制是否启用权益利率 | 已在 EquityConf 中存在 |

### 2.2 HOLD 单豁免设计

#### 2.2.1 功能设计

**核心逻辑**:
- 复用现有 `LendHoldServiceImpl.pushHoldV2()` 方法中的白名单判断逻辑
- 当 `input.getUid()` 命中魔方白名单查询时，所有资方均不执行 HOLD 单

**修改点**: 无代码改动，直接复用现有逻辑
```java
// LendHoldServiceImpl.java 第 483-497 行
private boolean isWhiteListUser(String uid) {
    return magicQueryFunctionService.whiteListCheck(uid);
}

public Pair<LendHoldResult, String> pushHoldV2(...) {
    // 白名单用户不 HOLD 单 - 已有实现
    if (input != null && isWhiteListUser(input.getUid())) {
        return Pair.of(LendHoldResult.continueLend, null);
    }
    // ... 其他 HOLD 逻辑
}
```

#### 2.2.2 数据库表设计
本次需求不涉及数据库表新增或修改。

---

## 3. 运维设计

### 3.1 灰度切换方案
本次需求不考虑灰度策略，直接全量上线。

### 3.2 系统和业务监控告警

| 告警指标 | 告警规则 | 告警内容 |
|----------|----------|----------|
| equityService.callFailCount | 错误数 > 0 | 权益服务调用失败 |
| fundInsAssembly.processError | 错误数 > 0 | 验单子流程处理异常 |
| equityCustomerRate.isNull | NULL 值比例 > 5% | 对客利率未正确透传 |

---

## 4. 权限设计
本次需求不涉及 O 系统功能改造。

---

## 5. 技术改造识别

| 技术改造项概要 | 涉及功能 | 风险和影响评估 | 改造 REQ | 计划完成时间 |
|---------------|----------|---------------|----------|-------------|
| FundInsAssemblyV3Service 改造 | 验单子流程权益判断 | 低风险 - 仅增加条件分支判断 | - | - |
| EquityService 复用 | 权益配置获取 | 低风险 - 复用已有成熟服务 | - | - |

---

## 6. 风险点

1. **资方配置依赖风险** — 影响：如果资方配置中心缺少 supportEquity 字段可能导致 NPE — 缓解措施：代码中增加判空保护
2. **权益服务超时风险** — 影响：验单子流程耗时增加 — 缓解措施：本次需求明确不考虑异常降级
3. **对客利率精度问题** — 影响：利率展示不准确导致客诉 — 缓解措施：使用 BigDecimal 类型，统一精度为 6 位小数

---

## 7. 工作量评估

| 模块 | 预估工时 | 说明 |
|------|----------|------|
| FundInsAssemblyV3Service 改造 | 1 人日 | 增加权益判断逻辑 |
| LendRouteV3Service 调用链路验证 | 0.5 人日 | 测试验单子流程端到端 |
| 单元测试编写 | 1 人日 | 覆盖权益判断分支 |
| 集成测试 | 1 人日 | 与 vipship 系统联调 |
| **合计** | **3.5 人日** | |

---

## 8. 参考资料
- [重资产 - 借款路由文档](../docs/lendengine-analysis/02-重资产 - 借款路由.md)
- [资金验单子流程分析](../docs/lendengine-analysis/04-2-资方放款子流程.md)
- [权益服务接口文档](https://wiki.caijj.net/pages/viewpage.action?pageId=xxxxx)
