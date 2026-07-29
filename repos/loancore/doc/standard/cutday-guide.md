# 业务层日切流程指南

> 适用范围：`loancore-loancorebatch` 模块中的 `DailyCuttingJob` Spring Batch 作业，包含 cutday/compensate/buyback/summary 四个步骤

## 1. 整体架构

### 1.1 入口配置

**配置类：** `loancore-loancorebatch/src/main/java/cn/caijiajia/loancore/loancorebatch/processor/daily/DailyCuttingJobConfig.java`

**调度入口：** `loancoreapi/src/main/java/cn/caijiajia/loancore/job/StartJob.java` 通过 `CutDayService.run()` 启动作业

**编排服务：** `CutDayService`（`loancore-loancorebatch/src/main/java/cn/caijiajia/loancore/loancorebatch/CutDayService.java`）
- `cutDay()` — 推进系统日期（`SystemStatusDO` 各日期字段 +1 天）
- `run(podIndex, dailyPodSize, jobName, extParams)` — 启动 Spring Batch Job
  - Pod 0（主节点）：调用 `jobExecutionService.runJob()` 启动作业
  - Pod N（工作节点）：调用 `jobExecutionService.executeStepExecution()` 执行分配的分区

### 1.2 Step 执行顺序

```
cutDayStep (日切核心)
  → compensateStep (代偿处理)
    → buybackStep (回购处理)
      → summaryStep (账户客户统计)
```

### 1.3 通用批量配置

| 配置项 | 环境变量 | 默认值 | 说明 |
|--------|----------|--------|------|
| 日切提交间隔 | `dailyCommitInterval` | 100 | 每 N 条 loan 提交一次 |
| 代偿提交间隔 | `compensateCommitInterval` | 100 | |
| 回购提交间隔 | `buybackCommitInterval` | 100 | |
| 统计提交间隔 | `summaryCommitInterval` | 10 | |
| 重试次数 | `dailyRetryLimit` | 3 | |
| 跳过上限 | `dailySkipLimit` | 10 | |
| Pod 数量 | `dailyPodSize` | 1 | 并行 Pod 数 |
| 线程数 | `dailyThreadSize` | 1 | 每个 Pod 的线程数 |

**分区网格大小：** `podSize * 100 + threadSize`

**可重试异常：** `OptimisticLockException`、`StaleObjectStateException`、`Throwable`

**事务管理：** `ResourcelessTransactionManager`（事务在 Writer 层 `@Transactional` 中控制）

---

## 2. cutDayStep — 日切核心

### 2.1 数据流概览

```
CutDayPrepareDataProvider (数据分片 → 写 OSS 文件)
  → CutDayDataItemReader (读 OSS 文件 → 创建 CutDayContext)
    → CutDayRouteProcessor (路由: 有担保/无担保)
      → CutDayDataItemWriter (批量持久化 13 种实体)
```

### 2.2 数据准备: CutDayPrepareDataProvider

**文件：** `loancore-loancorebatch/.../cutday/CutDayPrepareDataProvider.java`

**SQL 查询：**
```sql
select id, uid from cls_loan_{tableIndex} force index(idx_loan_status_id)
where id > :minOffset
  AND loan_status in('N','O','T')
  AND bank != 'FOCUS_LOAN'
  AND lending_date < :deadline
order by id limit :selectSize
```

- 按 `id` 分页游标扫描
- 支持分库分表（`tableIndex` 运行时替换为分片后缀）
- SQL 可通过 `configs.getCutDaySelectSql()` 覆盖
- 输出 `id,uid` 键对到 OSS 文件

### 2.3 Reader: CutDayDataItemReader

**文件：** `loancore-loancorebatch/.../cutday/CutDayDataItemReader.java`

**继承：** `AbstractBatchJobDataItemFileReader<CutDayContext, CutDayContext>`

**逻辑：** 从 OSS 文件逐行读取 `id,uid`，创建最小化的 `CutDayContext`（仅含 id + uid）。首次读取时从 `SystemStatusDO` 初始化 `BatchGlobalContext.bizDate`。

### 2.4 路由处理器: CutDayRouteProcessor

**文件：** `loancore-loancorebatch/.../cutday/process/CutDayRouteProcessor.java`

**路由逻辑：** 根据 `loanDO.guarType` 选择处理链：
- **无担保**（`GuaranteeType.UNSECURED`）→ `cutDayNoGuaranteeProcess`
- **有担保**（INDEPENDENT/INDEPENDENT_B/UNION）→ `cutDayProcess`

### 2.5 Processor 链 — 有担保

```
loadCutDayDataProcess → CutDayRouteProcessor → [
    outAccountItemProcess
    → shiftOverDueStageDataItemProcess
    → acctingItemProcess
    → prepareCompensateProcess
    → penaltyDataItemProcess
    → prepareBuybackProcess
]
```

| 序号 | Processor | 职责 | 服务委托 | TC 代码 |
|------|-----------|------|----------|---------|
| 1 | `LoadCutDayDataProcess` | 加载完整上下文 | `LoanInfoService.loadCutDayContext()` | — |
| 2 | `OutAccountItemProcess` | 出账标记 | `OutAccountService.outAccount()` | OUT_ACCOUNT |
| 3 | `ShiftOverDueStageDataItemProcess` | 逾期阶段迁移 | `ShiftOverDueStageService.shiftOverdueStage()` | 8001/8002 |
| 4 | `AcctingItemProcess` | 利息计提 | `AcctingService.accting()` | 0005 |
| 5 | `PrepareCompensateProcess` | 代偿预标记 | `CompensateService.prepareCompensate()` | — |
| 6 | `PenaltyDataItemProcess` | 罚息计算 | `PenaltyService.penalty()` | 2010 |
| 7 | `PrepareBuybackProcess` | 回购预标记 | `BuybackService.prepareBuyback()` | — |

### 2.6 Processor 链 — 无担保

```
loadCutDayDataProcess → CutDayRouteProcessor → [
    addTermExtDataProcess
    → outAccountItemProcess
    → acctingItemProcess
]
```

| 序号 | Processor | 职责 | 说明 |
|------|-----------|------|------|
| 1 | `LoadCutDayDataProcess` | 加载完整上下文 | 同上 |
| 2 | `AddTermExtDataProcess` | 加载期供扩展 | `TermExtDO` 中的 `oriUnAcctingInt` 用于无担保利息计提 |
| 3 | `OutAccountItemProcess` | 出账标记 | 同上 |
| 4 | `AcctingItemProcess` | 利息计提 | 无担保走独立的 `ProcessorChain`（`AcctingWithoutGuaranteeProcessorType`） |

### 2.7 各 Processor 详解

#### LoadCutDayDataProcess — 上下文加载

**文件：** `loancore-loancorebatch/.../cutday/process/LoadCutDayDataProcess.java`

通过 `LoanInfoService.loadCutDayContext()` 加载完整上下文：
1. 重置所有字段（反射清空 `setFiledNull`）
2. 设置 `bizDate`（从 `BatchGlobalContext`）
3. 加载 `LoanDO`、`LoanExtDO`、`List<TermDO>`
4. **结清检查：** 如果所有期供和借据已结束 → `isPayOff = true`，后续所有 Processor 跳过
5. 加载 `LedgerSeqDO`（分户账事件序列）
6. **联合贷处理：** 加载 `SubLoanDO`、子期供、子分户账
7. 加载 `CutDayConfig`（罚息/代偿/回购配置）
8. 加载 `LoanCodeConfigDO`（交易码配置）

**事务：** `@Transactional(propagation = NOT_SUPPORTED)`

#### OutAccountItemProcess — 出账

**文件：** `loancore-loancorebatch/.../cutday/process/OutAccountItemProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（OutAccountService）：**
- 筛选未结束、`pmtDueDate < bizDate`、尚未出账的期供
- 设置 `outAccount = Y`、`acctingInt = 0`、`outAccountAt = bizDate`
- 生成 `LoanCodeDO` 出账交易码
- 递增 `LedgerSeqDO` 事件计数
- 联合贷：逐子借据处理后通过 `JoinMergeService` 合并到主借据

#### ShiftOverDueStageDataItemProcess — 逾期阶段迁移

**文件：** `loancore-loancorebatch/.../cutday/process/ShiftOverDueStageDataItemProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（ShiftOverDueStageService）：**
- 计算各期供逾期天数：`overdueDay = max(betweenDay(pmtDueDate, bizDate), 0)`
- 映射到 `OverDueStage`（M0-M7）
- 取所有未结清期供中的**最大**逾期阶段作为借据级阶段
- 阶段变化时生成 TC：`8001`（恶化/backward）或 `8002`（好转/forward）
- 调用 `loanManager.statLoan()` 和 `loanCheckManager.checkLoan()` 校验余额

**逾期阶段定义：**

| 阶段 | 逾期天数 |
|------|----------|
| M0 | 未逾期 |
| M1 | 1-30 天 |
| M2 | 31-60 天 |
| M3 | 61-90 天 |
| M4 | 91-120 天 |
| M5 | 121-150 天 |
| M6 | 151-180 天 |
| M7 | >180 天 |

#### AcctingItemProcess — 利息计提

**文件：** `loancore-loancorebatch/.../cutday/process/AcctingItemProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（AcctingService）：**
- 找到当前期供（首个 `pmtDueDate >= bizDate` 的未结清期供）
- **无担保**：走独立 ProcessorChain（`AcctingWithoutGuaranteeProcessorType`），使用 `TermExtDO.oriUnAcctingInt`
- **有担保**：
  - 计算在贷本金 `acctCalcAmt = sum(当前期及后续期的 unpaidPrin)`
  - 计算天数 `usedDays`（自上次计提日起）
  - 计算利息 `calcFeeByDayRate(acctCalcAmt, dayRate, usedDays)`
  - 加入精度补差 `acctingAccuracyAmt`（存在 `LoanExtDO.extension` 中）
  - **到期日当天**：一次性计提全部剩余未计提利息
  - 生成 TC `0005`（INTEREST 组件）
  - 更新 `term.acctingInt`、`term.lastAcctingAt`、`loan.lastAcctingDate`

#### PenaltyDataItemProcess — 罚息计算

**文件：** `loancore-loancorebatch/.../cutday/process/PenaltyDataItemProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（PenaltyService）：**
- 筛选已逾期、未结清、未代偿的期供
- **宽限期内**（`overdueDays <= penGraceDays`）：计算罚息但仅累积到 `acruPen`，不出交易码
- **宽限期外**：
  - 检查停息条件（`penTerminalType`）：逾期天数超限或逾期阶段超限 → 标记 `termDealType = S`
  - 计算 `penaltyAmt = calcFeeByDayRate(basePrincipal, penaltyRate, usedDays) + acruPen`
  - 基数由配置决定：`TERM_UNPAID_PRINCIPAL` 或 `TERM_UNPAID_PRINCIPAL_INTEREST`
  - 利率类型：当前仅支持 `FIX`（取 `min(fixPenDayRate, maxPenDayRate)`）
  - 生成 TC `2010`（PENALTY 组件）
  - 通过 `LoanCodeOperationService.updateLoanByLoanCode()` 更新借据/期供

#### PrepareCompensateProcess — 代偿预标记

**文件：** `loancore-loancorebatch/.../cutday/process/PrepareCompensateProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（CompensateService.prepareCompensate）：**
- `supportCompensate` 为 N 时跳过
- 筛选未结清、未代偿、已过到期日的期供
- `overdueDays >= compensateDays` → 设置 `compensated = CompensateStatus.P`（预标记）
- 联合贷同步标记子期供

#### PrepareBuybackProcess — 回购预标记

**文件：** `loancore-loancorebatch/.../cutday/process/PrepareBuybackProcess.java`

**跳过条件：** `context == null` 或 `isPayOff == true`

**业务逻辑（BuybackService.prepareBuyback）：**
- `supportBuyback` 为 false 或 `buybackConfig` 为 null 时跳过
- 借据级 `overdueDays < buybackDays` 时跳过
- 标记未结清、未锁定（`payFlag != Y`）的期供 `buyback = BuybackStatus.P`

### 2.8 Writer: CutDayDataItemWriter

**文件：** `loancore-loancorebatch/.../cutday/CutDayDataItemWriter.java`

**继承：** `AbstractBatchJobDataItemWriter<CutDayContext, CutDayContext>`

从每个 `CutDayContext` 中汇总 **13 种实体**，调用 `DailyRepositoryProxy.cutDay()` 批量持久化：

| 实体 | 来源字段 | 说明 |
|------|----------|------|
| `LoanDO` | `context.loanDO` | 借据主体 |
| `LoanExtDO` | `context.loanExtDO` | 借据扩展（计提精度） |
| `TermDO` | `context.termDOList` | 期供 |
| `TermExtDO` | `context.termExtDOList` | 期供扩展 |
| `LoanLogDO` | `context.loanLogDOs` | 借据变更日志 |
| `TermLogDO` | `context.termLogDOS` | 期供变更日志 |
| `TermExtLogDO` | `context.termExtLogDOList` | 期供扩展变更日志 |
| `LoanCodeDO` | `context.loanCodeDOS` | 交易码 |
| `LedgerSeqDO` | `context.currentLedgerSeqMap` | 分户账序列 |
| `SubLoanDO` | `context.subLoanDos` → convert | 子借据（联合贷） |
| `SubTermDO` | `context.subTemMap` → convert | 子期供（联合贷） |
| `SubLoanLogDO` | `context.subLoanLogDOS` | 子借据日志 |
| `SubTermLogDO` | `context.subTermLogDOS` | 子期供日志 |

### 2.9 SkipListener: CutDaySkipListener

**文件：** `loancore-loancorebatch/.../cutday/CutDaySkipListener.java`

跳过时记录：业务键 `{loanDO.id}_{loanDO.uid}`，更新文件游标位置，持久化 `BatchSkipRecordDO`。

---

## 3. compensateStep — 代偿处理

### 3.1 什么是"代偿"

当借款人逾期未还时，担保方/保险公司代为偿还。标准层中代偿是两阶段过程：cutday 步骤预标记（`compensated = P`），compensate 步骤实际执行扣款和还款入账。

### 3.2 数据流

```
CompensatePrepareDataProvider (查询 cls_term where compensated='P')
  → CompensateDataItemReader (读 billNo,uid → 加载上下文)
    → CompensateDataItemProcess (重新加载上下文)
      → CompensateDataItemWriter (逐期执行代偿)
```

### 3.3 数据准备: CompensatePrepareDataProvider

**SQL：**
```sql
select uid, bill_no from cls_term_{tableIndex}
where bill_no > :minOffset AND compensated='P'
order by bill_no asc limit :selectSize
```

输出复合键 `billNo,uid` 到 OSS 文件。

### 3.4 处理逻辑: CompensateDataItemWriter

对每个 `CompensateContext` 中的每一期供，调用 `CompensateService.compensate()`：

1. **守卫检查：** 仅处理 `compensated == 'P'` 的期供
2. **计算未还金额：** `totalAmtByType(termDO, UNPAID)`
3. **扣款登记：** `deductService.deductIncome()`（`DeductWayEnum.COMPENSATION_DEDUCT`）
4. **还款入账：** `repayService.compensateRepayIncome()`（事件 `REPAY_COMPENSATE`）
5. **逾期阶段重算：** `shiftOverdueStage()` → 重新查询借据/期供 → 更新阶段 → 持久化
6. **发送 MQ 消息：** `mqClient.sendMq()` 到 `LOAN_EXCHANGE_COMPENSATE`

**处理粒度：** 逐期处理（每期单独执行代偿）

### 3.5 CompensateContext

| 字段 | 说明 |
|------|------|
| `uid` | 用户 ID |
| `billNo` | 借据号 |
| `bizDate` | 业务日期 |
| `loanDO` | 借据 |
| `termDOList` | 期供列表 |
| `ledgerSeqDO` | 分户账序列 |
| `subLoanDos` | 子借据（联合贷） |
| `subTemMap` | 子期供（联合贷） |
| `loanCodeConfigMap` | 交易码配置 |

---

## 4. buybackStep — 回购处理

### 4.1 什么是"回购"

当已转让/证券化的贷款资产因严重逾期需要由发起方回购。回购结清全部剩余欠款。

### 4.2 数据流

```
BuybackPrepareDataProvider (查询 cls_term where buyback='P')
  → BuybackDataItemReader (读 billNo,uid)
    → BuybackDataItemProcess (加载上下文)
      → BuybackDataItemWriter (执行回购)
```

**BuybackPrepareDataProvider** 继承 `CompensatePrepareDataProvider`，仅覆盖 SQL 中 `compensated='P'` 为 `buyback='P'`，并加 `DISTINCT`。

### 4.3 处理逻辑: BuybackDataItemWriter

调用 `BuybackService.buyback()`：

1. 筛选 `buyback == 'P'`、未结清、未锁定的期供
2. **试算：** `repayService.repayTrial()` 计算回购总金额
3. **扣款登记：** `deductService.deductIncome()`（`DeductWayEnum.BUYBACK_DEDUCT`）
4. **还款入账：** `repayService.commonRepayIncome()`（事件 `LoanEventEnum.BUYBACK`）
5. **发送 MQ 消息：** 复用 `compensateService.compensateMessage()`

**处理粒度：** 整笔借据（所有标记期供一次性处理）

### 4.4 代偿 vs 回购对比

| 方面 | 代偿 (Compensate) | 回购 (Buyback) |
|------|-------------------|----------------|
| 触发条件 | 期供逾期天数 >= `compensateDays` | 借据逾期天数 >= `buybackDays` |
| 处理粒度 | **逐期** | **整笔借据** |
| 扣款方式 | `COMPENSATION_DEDUCT` | `BUYBACK_DEDUCT` |
| 是否试算 | 否（直接计算未还金额） | 是（先 `repayTrial()`） |
| 逾期重算 | 代偿后立即重算逾期阶段 | 无显式重算 |
| MQ 主题 | `LOAN_EXCHANGE_COMPENSATE` | 复用代偿消息方法 |

---

## 5. summaryStep — 账户客户统计

### 5.1 数据流

```
SummaryPrepareDataProvider (查询 customer_summary where loanPrincipal > 0)
  → SummaryDataItemReader (读 uid)
    → SummaryDataItemProcess (加载 AccountDO + CustomerSummaryDO)
      → SummaryDataItemWriter (重算账户/客户汇总)
```

### 5.2 数据准备

**SQL：**
```sql
select id, uid, loan_principal from customer_summary_{tableIndex}
where id > :minOffset AND created_at < :deadline
limit :selectSize
```

过滤 `loanPrincipal <= 0` 的客户（仅统计有活跃贷款的客户）。

### 5.3 处理逻辑

- **SummaryDataItemProcess：** 加载用户的 `List<AccountDO>` 和 `CustomerSummaryDO`
- **SummaryDataItemWriter：**
  - 对每个账户调用 `accountRepositoryProxy.statAccount(uid, accountNo)` — 重算账户级汇总
  - 调用 `accountRepositoryProxy.statCustomerSummary(uid, customerNo)` — 重算客户级汇总

---

## 6. 核心数据模型

### 6.1 CutDayContext — 日切上下文

**文件：** `loancore-loancorebatch/.../context/CutDayContext.java`

| 字段类别 | 关键字段 | 说明 |
|----------|----------|------|
| 标识 | `uid`, `id`, `org` | 用户/借据/机构 |
| 控制 | `isPayOff` | 已结清标记，为 true 时所有 Processor 跳过 |
| 日期 | `bizDate` | 业务日期 |
| 核心实体 | `loanDO`, `loanExtDO`, `termDOList`, `termExtDOList` | 借据和期供 |
| 分户账 | `currentLedgerSeqMap` | 事件序列号 |
| 配置 | `cutDayConfig`, `loanCodeConfigMap` | 罚息/代偿/回购配置、交易码配置 |
| 输出累积 | `loanCodeDOS`, `loanLogDOs`, `termLogDOS`, `termExtLogDOList` | 各 Processor 产出 |
| 联合贷 | `subLoanDos`, `subLoanExtDos`, `subTemMap`, `subLoanLogDOS`, `subTermLogDOS` | 子借据 |

**关键行为：** 每个 Processor 通过 `add*()` 方法累积产出到 Context，Writer 统一持久化。

### 6.2 CutDayConfig — 日切配置

**文件：** `loancore-component/.../bo/cutday/CutDayConfig.java`

```
CutDayConfig
├── PenaltyConfig
│   ├── penGraceDays (罚息宽限天数)
│   └── PenParameter
│       ├── penRateType (FIX/FLOAT)
│       ├── fixPenDayRate (固定日罚息率)
│       ├── maxPenDayRate (最大日罚息率)
│       ├── penCalcAmtType (基数: TERM_UNPAID_PRINCIPAL / TERM_UNPAID_PRINCIPAL_INTEREST)
│       ├── penTerminalType (停息条件: OVER_DUE_DAYS / OVER_DUE_STAGE / NONE)
│       └── penTerminalValue (停息阈值)
├── CompensateConfig
│   ├── compensateDays (代偿触发逾期天数)
│   └── supportCompensate (Y/N)
└── BuybackConfig
    ├── buybackDays (回购触发逾期天数)
    └── supportBuyback (true/false)
```

来源：`ParameterGatewayProxy.getCutDayConfig(productCd, assetId, channel)`

### 6.3 CutDayResult — 处理结果

**文件：** `loancore-component/.../bo/cutday/CutDayResult.java`

每个领域服务返回 `CutDayResult`，包含：
- `List<LoanCodeDO>` — 交易码
- `LoanLogDO` — 借据变更日志
- `List<TermLogDO>` — 期供变更���志
- `List<TermExtLogDO>` — 期供扩展变更日志
- `List<SubLoanLogDO>` — 子借据变更日志
- `List<SubTermLogDO>` — 子期供变更日志

联合贷时通过 `setLoanCodeDOS()`、`setSubLoanLogDOS()`、`setSubTermLogDOS()` 合并子结果。

### 6.4 CutDayCommonBo — 通用 BO 基类

**文件：** `loancore-component/.../bo/cutday/CutDayCommonBo.java`

所有日切服务输入 BO 的基类：
- `org`, `bizDate`
- `loanDO`, `termDOList`, `termExtDOList`
- `subLoanDos`, `subLoanExtDos`, `subTemMap`
- `currentLedgerSeqMap`

子类添加服务特有字段（如 `OutAccountBO` 增加 `loanCodeConfigMap` 和 `loanEventMappingConfig`）。

### 6.5 ProcessData — 批量数据包装器

**文件：** `loancore-springbatch/.../data/ProcessData.java`

泛型包装器 `ProcessData<T, R>`，持有 `readData`（输入）和 `writeDate`（输出���，以及批次元数据（`batchJobDateId`、`shardNum`、`position`、`fileSize`）。

### 6.6 关键实体表

| DO 类 | 表名 | 说明 |
|--------|------|------|
| `LoanDO` | `cls_loan` | 借据主表（含 `@LoanAmountDefinition` 反射注解） |
| `LoanExtDO` | `cls_loan_ext` | 借据扩展（计提精度 `acctingAccuracyAmt`） |
| `TermDO` | `cls_term` | 期供（含 `@TermAmountDefinition` 反射注解） |
| `TermExtDO` | `cls_term_ext` | 期供扩展（无担保计提字段） |
| `LoanLogDO` | `cls_loan_log` | 借据变更日志 |
| `TermLogDO` | `cls_term_log` | 期供变更日志（极详细的前后值对比） |
| `TermExtLogDO` | `cls_term_ext_log` | 期供扩展变更日志 |
| `LoanCodeDO` | `cls_loan_code` | 交易码记录 |
| `LedgerSeqDO` | `cls_ledger_seq` | 分户账事件序列 |
| `SubLoanDO` | `cls_sub_loan` | 子借据（联合贷） |
| `SubTermDO` | `cls_sub_term` | 子期供（联合贷） |
| `CustomerSummaryDO` | `customer_summary` | 客户汇总统计 |
| `AccountDO` | `account` | 信贷账户 |
| `SystemStatusDO` | `system_status` | 系统状态（业务日期/处理日期） |
| `BatchSkipRecordDO` | 批量跳过记录表 | 跳过的异常记录 |

---

## 7. 领域服务索引

| 服务 | 文件 | 职责 | 关键方法 |
|------|------|------|----------|
| `OutAccountService` | `component/.../cutday/OutAccountService.java` | 出账��记 | `outAccount()` |
| `ShiftOverDueStageService` | `component/.../cutday/ShiftOverDueStageService.java` | 逾期阶段迁移 | `shiftOverdueStage()` |
| `AcctingService` | `component/.../cutday/AcctingService.java` | 利息计提 | `accting()` |
| `PenaltyService` | `component/.../cutday/PenaltyService.java` | 罚息计算 | `penalty()` |
| `CompensateService` | `component/.../cutday/CompensateService.java` | 代偿（预标记+执行） | `prepareCompensate()`, `compensate()` |
| `BuybackService` | `component/.../cutday/BuybackService.java` | 回购（预标记+执行） | `prepareBuyback()`, `buyback()` |
| `JoinMergeService` | `component/.../cutday/JoinMergeService.java` | 联合贷结果合并 | `mergeMainLoanAndTerm()` |
| `LoanInfoService` | `loancorebatch/.../LoanInfoService.java` | 上下文数据加载 | `loadCutDayContext()`, `loadCompensateContext()`, `loadBuybackContext()`, `loadSummaryContext()`, `addTermExt()` |
| `DailyRepositoryProxy` | `dal/.../DailyRepositoryProxy.java` | 批量持久化 | `cutDay()`, `skipRecord()`, `querySystemStatus()` |
| `LoanCodeOperationService` | `component/.../LoanCodeOperationService.java` | 交易码应用 | `updateLoanByLoanCode()` |

---

## 8. 基础设施类

| 类 | 文件 | 说明 |
|-----|------|------|
| `BatchGlobalContext` | `loancorebatch/.../context/BatchGlobalContext.java` | 静态全局缓存（bizDate），23:00 定时清理 |
| `AbstractBatchJobDataItemFileReader` | `springbatch/.../reader/file/AbstractBatchJobDataItemFileReader.java` | OSS 文件 Reader 基类，支持断点续读 |
| `AbstractBatchJobDataItemWriter` | `springbatch/.../AbstractBatchJobDataItemWriter.java` | Writer 基类，`@Transactional`，游标检查点 |
| `AbstractBatchJobDataItemProcess` | `springbatch/.../AbstractBatchJobDataItemProcess.java` | Processor 基类，解包/封装 `ProcessData` |
| `AbstractRemotePrepareDataProvider` | `springbatch/.../provider/AbstractRemotePrepareDataProvider.java` | 数据准备基类，分页查询 → 写 OSS 文件 → 创建 `BatchJobData` |
| `RemotePartitionHandler` | `springbatch/.../ext/RemotePartitionHandler.java` | 分区处理器，多线程准备数据 → 主节点执行 → 轮询等待完成 |
| `SpringBatchBeanUtil` | `springbatch/.../config/SpringBatchBeanUtil.java` | Spring Batch 基础设施持有者 |
| `CutDayContextConvert` | `loancorebatch/.../convert/CutDayContextConvert.java` | MapStruct 转换器，CutDayContext → 各服务 BO |
| `DefaultBatchSkipListener` | `loancorebatch/.../DefaultBatchSkipListener.java` | 跳过监听器基类，记录跳过详情 |

---

## 9. 联合贷（Joint Loan）处理模式

所有领域服务共享统一的联合贷处理模式：

```
1. 检查 loanDO.isJointLoan == Y
2. 遍历子借据 (subLoanDos)
3. 对每个子借据独立执行业务逻辑
4. 通过 JoinMergeService.mergeMainLoanAndTerm() 合并到主借据
5. 合并规则：
   - 子期供的 termStatus/overdueDays/overdueStage/compensated/outAccount 必须一致
   - 主期供通过 termManager.updateTermDoBySubTermDos() 更新
   - 主借据通过 loanManager.updateMainLoanBySubLoans() 更新
```

---

## 10. 开发扩展指南

### 10.1 新增 Processor（cutday 链）

1. 在 `loancore-loancorebatch/.../cutday/process/` 下创建类
2. 继承 `AbstractBatchJobDataItemProcess<CutDayContext, CutDayContext>`
3. 实现 `doProcess(CutDayContext context)` 方法
4. **必须检查：** `context == null` 或 `context.isPayOff()` → 直接返回
5. 创建对应的领域服务类（在 `loancore-component/.../cutday/`）
6. 使用 `CutDayContextConvert` 转换上下文到服务 BO
7. 服务返回 `CutDayResult`，通过 `context.add*()` 累积到上下文
8. 在 `DailyCuttingJobConfig` 中注册 Bean 并加入 `cutDayProcess` 或 `cutDayNoGuaranteeProcess` 的 delegates 列表

### 10.2 新增独立 Step

1. 创建 `XxxPrepareDataProvider`（继承 `AbstractRemotePrepareDataProvider`）
2. 创建 `XxxDataItemReader`（继承 `AbstractBatchJobDataItemFileReader`）
3. 创建 `XxxDataItemProcess`（继承 `AbstractBatchJobDataItemProcess`）
4. 创建 `XxxDataItemWriter`（继承 `AbstractBatchJobDataItemWriter`）
5. 创建 `XxxSkipListener`（继承 `DefaultBatchSkipListener`）
6. 创建 `XxxContext`（数据上下文）
7. 在 `DailyCuttingJobConfig` 中配置 master step + slave step + partition handler
8. 在 Job 定义中接入步骤链

### 10.3 关键注意事项

- **使用 `@Component`：** 标准层 Processor 使用 Spring 注解注册（与长亮层 XML 不同）
- **联合贷：** 新增 Processor 如涉及金额变更，必须处理联合贷场景
- **isPayOff 检查：** 所有 Processor 必须在 doProcess 开头检查此标记
- **CutDayResult 累积：** 通过 `context.add*()` 方法累积而非直接赋值
- **事务边界：** Processor 本身不加事务，持久化统一在 Writer 层 `@Transactional` 中完成
- **幂等性：** 支持 retry，注意 `LoadCutDayDataProcess` 中的 `setFiledNull` 保证重试时状态清洁
