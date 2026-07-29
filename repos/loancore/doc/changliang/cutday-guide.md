# 长亮层日切流程指南

> 适用范围：`cls-own-batch` 模块中的 `clsDailyJob` Spring Batch 作业，包含 s6000 核心批量及相关步骤

## 1. 整体架构

### 1.1 入口配置

**主配置文件：** `cls-own/cls-own-batch/src/main/resources/config/dailyJob/jobs-context.xml`

日切作业 `clsDailyJob` 是一个 Spring Batch Job，基于 chunk-oriented 模式运行。每个 step 使用 Reader-Processor-Writer 三元组处理数据。

**Job 级配置：**
- Listeners: `kbMonitorListener`（外部框架监控）、`batchStepOrgInit`（设置机构上下文）、`jobWarnListenter`（Prometheus 监控指标）
- Validator: `jobBatchDateValidator`（校验批量日期参数）
- 所有分区步骤使用 `kbPartitioner` 做数据分片

### 1.2 Step 执行顺序

```
daily6000 (核心批量)
  → stmtProcStep (s6001 账单处理)
    → daily3000 (保险产品逾期结转)
      → daily7500 (日终消息发送)
        → daily9000 (标记作业完成)
```

**注意：** s1000（调账加载）、s2000（调账处理）、s7000（渠道返佣）、s8000（存款余额快照）的 bean 定义已导入但**未接入当前作业流程**，仅作为预留能力。

### 1.3 通用批量配置

| 配置项 | 环境变量 | 默认值 | 说明 |
|--------|----------|--------|------|
| 核心步骤提交间隔 | `6000commitInterval` | 100 | 每 100 条 loan 提交一次事务 |
| 账单步骤提交间隔 | `stmtCommitInterval` | 10 | 账单处理提交间隔 |
| 通用提交间隔 | `commitInterval` | 100 | s3000 等步骤的提交间隔 |
| 重试次数 | `dailyRetryLimit` | 3 | 乐观锁冲突等异常的重试次数 |
| 跳过上限 | `dailySkipLimit` | 10 | 允许跳过的异常条数上限 |

**可重试异常：** `OptimisticLockException`、`StaleObjectStateException`、`Throwable`（兜底）

---

## 2. s6000 核心批量

### 2.1 数据流概览

```
R6000LoanInfo (Reader)
  → CompositeItemProcessor (18 个 Processor 链式执行)
    → NoneWriter (空写入器，Processor 内部通过 JPA flush 持久化)
```

### 2.2 Reader: R6000LoanInfo

**文件：** `cls-own/cls-own-batch/src/main/java/cn/sunline/cls/own/batch/daily/s6000/R6000LoanInfo.java`

**继承：** `DBLargeReader<List<Long>, List<LoanInfo>>`

**数据加载流程：**
1. `writeKeysFile()` 查询 `cls_loan` 表，条件：
   - `setupDate <= batchDate`
   - `loanStatus IN (N, O, T)`（正常、逾期、终止）
   - `bank NOT IN (notSupportArcuPenBank)`（排除特定银行）
   - `cutDayTag IN (supportCutDayTag)`（支持日切标记过滤）
2. 分页读取（每页 100,000），每 100 条 loan ID 写为一行 JSON 到文件
3. `loadItemByKey()` 加载完整 `LoanInfo` 上下文：
   - `ClsLoan` — 借据信息
   - `ClsLoanAcct` — 合同信息
   - `ClsTerm` — 期供/还款计划
   - `ClsLedgerSeq` — 分户账序列
   - `ClsLoanExt` — 借据扩展
   - `ClsTermExt` — 期供扩展
4. 过滤已结清的借据（`loanStatus.isEnd()`）
5. 创建快照副本（`preLoan`、`preTermMap`）用于变更前后对比

### 2.3 Processor 链执行顺序

| 序号 | 类名 | 职责 | 关键逻辑 |
|------|------|------|----------|
| 1 | `P6003UJumpIJump` | 跳批检查 | 检查 `lastBatchDate` 到 `batchDate` 之间是否跳过了结转日（`nextCycleDate`），如果跳过则记录批量告警 |
| 2 | `P6005CheckData` | 数据检查 | 加载产品参数 `paramService.loadProdParam()`，数据校验逻辑已注释 |
| 3 | `P6007InterestAcruFillUp` | 利息补计 | 补计跳过天数（`patchDays = lastBatchDate+1 到 batchDate`）的利息：`intAcruManager.acruAllInt(info, patchDays)` |
| 4 | `P6010LoanTransfer` | 期供结转 | 到达 `nextCycleDate` 时执行结转：将当期应还从「计划」转为「到期」，推进期次号 `termNo` |
| 5 | `P6013AcctingTransfer` | 形态结转/计提 | 逾期状态变化时生成 G904 会计分录，处理 N→I（表内逾期）和 I→O（表外逾期，>90天非应计）转换 |
| 6 | `P6020LoanAge` | 账龄更新 | 到达 `nextAgingDate` 时调用 `ageCodeManager.updateAgeCode()` 推进账龄（M0→M1→M2...） |
| 7 | `P6023LoanTerminate` | 贷款终止 | 检查终止条件：锁定码终止(B)、逾期账龄终止(O)、逾期天数终止(O)，满足则设 `loanStatus = T` |
| 8 | `P6025FiveTier` | 五级分类 | 按逾期天数计算风险分类（正常/关注/次级/可疑/损失），支持产品级自定义阈值和手工覆盖 |
| 9 | **`P6060StatLoan`（第1次）** | 借据统计 | 汇总期供数据到借据级（**累计罚息前需更新 loan 状态**） |
| 10 | `P6027InterestAcruToday` | 当日利息累计 | 计算当日 1 天利息：`intAcruManager.acruAllInt(info, 1)` |
| 11 | `P6036GenerateLateFee` | 滞纳金收取 | 到达宽限日（`graceDate`）时，按产品配置的滞纳金定义计算费用 |
| 12 | `P6050CycleDay` | 结转日处理 | 推进结转日：重置 `ctdPaidAmt`、更新 `lastCycleDate`/`nextCycleDate`/`pmtDueDate`/`graceDate`/`ddDate` |
| 13 | `P6056SpecProductProc` | 特殊产品处理 | 备用金产品和免息券逻辑：宽限期过后未还款时，恢复利息到原始金额 |
| 14 | **`P6060StatLoan`（第2次）** | 借据统计 | 所有日终变更完成后再次汇总（利息、费用、结转日处理后的最终状态） |
| 15 | `P6065StatTerm` | 期供统计 | 调用 `termManager.updateTerm(info)` 更新各期合计（应还、未还等） |
| 16 | `P6085LoanOverDueStageShift` | 逾期结转通知 | 比较昨日和今日逾期状态，生成逾期阶段变化通知发送给外部系统 |
| 17 | `P6090IntFeeNotice` | 出息费通知 | 发送利息/罚息/费用变化到数据分析平台，生成台账变更日志，处理联合贷分润 |
| 18 | `P6095UpdateCutDayFlag` | 更新日切标志 | 设置 `loan.cutDayTag = "N"` 标记已完成日切，防止重复处理 |

### 2.4 P6060StatLoan 执行两次的原因

1. **第1次**（P6025 之后、P6027 之前）：累计罚息前需要更新 loan 的逾期状态，确保利息累计使用正确的状态
2. **第2次**（P6056 之后）：所有日终变更（利息、费用、结转日、特殊产品）完成后，生成最终的借据统计

### 2.5 各 Processor 的跳过条件

| Processor | 跳过条件（return null 或跳过循环） |
|-----------|----------------------------------|
| P6003 | 从不跳过，仅记录告警 |
| P6005 | 从不跳过 |
| P6007 | `patchDays <= 0` 时不处理（无补计天数） |
| P6010 | `shouldProcess(nextCycleDate)` 为 false 或 `nextCycleDate > expireDate` |
| P6013 | `overDueDate == null` 或 `loanStatus == W` |
| P6020 | `shouldProcess(nextAgingDate)` 为 false 且非超限重建单 |
| P6023 | 无逾期 / 已终止 / 有在途还款单 / 有在途借据变更 |
| P6025 | 从不跳过，所有借据都做五级分类 |
| P6060 | `loan == null` |
| P6027 | 从不跳过，所有借据都累计当日利息 |
| P6036 | 产品未开启滞纳金 / 无逾期期供 / 停息止费 / 非宽限日 / 无费用定义 |
| P6050 | `shouldProcess(nextCycleDate)` 为 false 或 `nextCycleDate > expireDate` |
| P6056 | 由内部服务决定 |
| P6065 | `loan == null` |
| P6085 | 从不跳过 |
| P6090 | `overDueDate == null`（仅处理逾期借据） |
| P6095 | 开关 `isP6095UpdateCutDayFlagSwitch()` 为 false 时跳过 |

### 2.6 Writer: NoneWriter

所有数据持久化在 Processor 内部通过 JPA `EntityManager.flush()` 完成，由 `P6000EntityUtil` 工具类��制 flush 时机（每个 Processor 有独立的开关配置）。`NoneWriter` 是空实现，仅满足 Spring Batch 框架对 Writer 的要求。

### 2.7 错误处理机制

| 组件 | 类名 | 职责 |
|------|------|------|
| Skip Listener | `Daily6000SkipListener` | 记录跳过的借据信息（`loanAcctNo-billNo`） |
| Chunk Listener | `Daily6000ChunkListener` | 重试前从 DB 重新加载 `LoanInfo`，确保使用新鲜数据 |
| Retry Listener | `OptimisticLockListener` | 记录乐观锁重试的日志 |

---

## 3. s6001 账单处理

**执行位置：** s6000 之后

**配置文件：** `config/dailyJob/steps/s6001-core-step.xml`

| 组件 | Bean ID | 类名 | 说明 |
|------|---------|------|------|
| Reader | `r6001StmtProc` | `R6001StmtProc` | 读取未支付（`RepayStatus.U`）的 `ClsStmt` 账单 ID |
| Processor | `p6001StmtProc` | `NoneProcessor` | 空处理器（原 `P6001StmtProc` 已废弃） |
| Writer | `w6001StmtProc` | `W6001StmtProc` | **实际逻辑在 Writer 中**：批量设置账单状态为 `StmtStatus.N`（已出账），并通过 `stmtManager.updateStmtStatus()` 更新逾期账单 |

**设计说明：** 将逻辑放在 Writer 而非 Processor 中是因为 Writer 可以批量加载合同下的所有期供，比逐条处理更高效。

---

## 4. s3000 保险产品逾期结转

**执行位置：** s6001 之后

**配置文件：** `config/dailyJob/steps/s3000-loan-info-step.xml`

**适用范围：** 仅处理特定银行（大地保险等 `notSupportArcuPenBank` 列表中的产品）

| 组件 | Bean ID | 类名 | 说明 |
|------|---------|------|------|
| Reader | `rLoanInfo` | `R3000LoanInfo` | 读取特定银行产品的活跃借据 |
| Processor | `pStatTerm` | `P3100StatTerm` | 核心逻辑：期供逾期结转和统计 |
| Writer | `wLoanInfo` | `NoneWriter` | 空写入器 |

**P3100StatTerm 处理逻辑：**
1. 推进期次号和结转日（`batchDate` 匹配 `pmtDueDate` 时）
2. 将未还期供（status U/X）转为逾期（status O），结转未还金额到 `ctd*` 字段
3. 计算逾期天数和逾期阶段
4. 更新借据级逾期状态和阶段
5. 生成逾期阶段变化通知

---

## 5. s7500 日终消息发送

**执行位置：** s3000 之后

**配置文件：** `config/dailyJob/steps/s7500-cut-message-step.xml`

| 组件 | Bean ID | 类名 | 说明 |
|------|---------|------|------|
| Reader | `rDailyMes7500` | `R7500CutMessage` | 按 `uid` 汇总借据数据，更新账户逾期状态，构建消息体 |
| Processor | `pDailyMes7500` | `P7500CutMessage` | 透传（解包 `LineItem`） |
| Writer | `wDailyMes7500` | `W7500CutMessage` | 发送逾期通知消息到 MQ（`LOAN_EXCHANGE_USEREXCEED`），触发 `LOAN_USER_EXCEED` 事件 |

**消息过滤：** 默认只发送 `maxExceedStatus` 不为空且不为 "M0" 的用户消息（即只通知真正逾期的用户）。

---

## 6. s9000 作业完成标记

**执行位置：** 最后一步

**配置文件：** `config/dailyJob/steps/s9000-job-completed-step.xml`

**类名：** `T9000JobCompleted`（Tasklet，非 chunk 模式）

**逻辑：** 查询 `ClsBatchStatus` 表中 `CLS_DAILY_JOB` 记录，设置 `completedDate = batchDate`。如果记录不存在则创建。

---

## 7. 预留步骤（未接入当前流程）

| Step | 配置文件 | 说明 |
|------|----------|------|
| s1000 | `s1000-adj-load-step.xml` | 批量调账文件加载：从文件读取 `TxnAdjItem`，转为 `ClsTxnAdjReg` |
| s2000 | `s2000-adj-post-step.xml` | 批量调账处理：将调账登记 posting 到借据 |
| s7000 | `s7000-agent-fee-step.xml` | 渠道返佣：按利息 GL 分录计算渠道合作方费用 |
| s8000 | `s8000-deposit-step.xml` | 存款账户日终：将当前余额 `currBal` 快照为 `lastEndBal` |

---

## 8. TNMCutDayForAcct — TCC 日切接口

### 8.1 接口说明

日切引擎通过 TCC（Try-Confirm-Cancel）模式协调日切操作。

**Controller：** `loancore/src/main/java/cn/sunline/TNMCutDayForAcctController.java`

**实现：** `cls-own/cls-own-service/src/main/java/cn/sunline/cls/own/service/feign/TNMCutDayForAcctImpl.java`

### 8.2 TCC 三阶段

| 阶段 | HTTP 方法 | 路径 | 逻辑 |
|------|-----------|------|------|
| Try | POST | `/cutday/try/{pId}` | P210: 保存 `ClsCutdayRec`（cutDayDate/nextCutDayDate/transDeadLine） |
| Confirm | GET | `/cutday/confirm/{cutDayDate}/{pId}` | P210: 验证记录存在；P220: 检查待处理调账是否完成 |
| Cancel | PUT | `/cutday/cancel/{pId}` | 未实现（返回 null） |

### 8.3 CLS Filter 链配置

**配置文件：** `cls-own/cls-own-service/src/main/resources/config/process-tnm-context.xml`

```
P210ProcBizFilter (position=100, txnGroup=100) → 保存日切记录
P220ProcBizFilter (position=200, txnGroup=200) → 检查待处理调账
P251ProcBizFilter (position=300, txnGroup=300) → 最终确认
```

每个 Filter 运行在独立事务组中。

---

## 9. 核心数据模型

### 9.1 LoanInfo — 批量处理上下文

**文件：** `cls-base/cls-base-facility/src/main/java/cn/sunline/cls/base/facility/context/LoanInfo.java`

贯穿整个 s6000 Processor 链的数据载体，包含：

| 字段类别 | 关键字段 | 说明 |
|----------|----------|------|
| 日期 | `bizDate`, `processDate` | 业务日期、处理日期 |
| 产品 | `product`, `productSub`, `productGroup` | 产品参数 |
| 借据 | `loan` (ClsLoan), `contr` (ClsLoanAcct) | 核心实体 |
| 期供 | `termList`, `termMap`, `currTerm` | 还款计划 |
| 快照 | `preClsLoan`, `preTermMap`, `preTermExtMap` | 变更前快照，用于对比 |
| 批量标记 | `isBatch` | 标识批量环境 |

### 9.2 ClsTxnContext — CLS 框架事务上下文

**文件：** `cls-base/cls-base-service/src/main/java/cn/sunline/cls/base/service/context/ClsTxnContext.java`

```java
public class ClsTxnContext<Q extends ReqInfo, P extends RespInfo> extends Context<ReqInfo, RespInfo>
```

用于 CLS Filter 链（非批量场景），包含 `LoanInfo`、合同列表、支付结果、订单等。TNMCutDay Filter 使用 `ClsTxnContext<TNMCutDayForAcctReq, TNMCutDayForAcctResp>`。

### 9.3 关键实体表

| 实体类 | 表名 | 用途 |
|--------|------|------|
| `ClsLoan` | `cls_loan` | 借据主表 |
| `ClsLoanAcct` | `cls_loan_acct` | 合同/账户 |
| `ClsTerm` | `cls_term` | 期供/还款计划 |
| `ClsTermExt` | `cls_term_ext` | 期供扩展 |
| `ClsLoanExt` | `cls_loan_ext` | 借据扩展 |
| `ClsLedgerSeq` | `cls_ledger_seq` | 分户账序列 |
| `ClsStmt` | `cls_stmt` | 账单 |
| `ClsTxnGl` | `cls_txn_gl` | 会计分录/GL |
| `ClsBatchStatus` | `cls_batch_status` | 批量状态 |
| `ClsCutdayRec` | `cls_cutday_rec` | 日切记录 |
| `ClsFiveCategories` | `cls_five_categories` | 五级分类阈值配置 |

---

## 10. 关键服务类

| 服务类 | 说明 | 调用处 |
|--------|------|--------|
| `IntAcruManager` | 利息累计管理 | P6007, P6027 |
| `LoanManager.statLoan()` | 借据统计汇总 | P6010, P6020, P6060 |
| `TermManager.updateTerm()` | 期供统计汇总 | P6065 |
| `AgeCodeManager` | 账龄管理 | P6020 |
| `FeeAcruManager` | 费用累计管理 | P6036 |
| `TxnManager` | 交易/GL 管理 | P6013, P7001 |
| `AcctManager` | 账户管理 | TNMCutDayForAcctImpl |
| `StmtManager` | 账单状态管理 | W6001 |
| `RepayCommonService` | 还款通用服务 | P6085, P3100 |
| `SpecialProductProcessCommonService` | 特殊产品处理 | P6056 |
| `MessageCommonUtil` | 消息发送工具 | P6090, W7500 |
| `StandingBookCom` | 台账日志生成 | P6090 |
| `P6000EntityUtil` | 条件性 JPA flush | 所有 Processor |
| `BatchFacility` | 批量日期/状态工具 | Reader, 各 Processor |
| `LoanInfoService` | 数据加载服务 | R6000, Daily6000ChunkListener |

---

## 11. 开发扩展指南

### 11.1 新增 Processor

1. 在 `cls-own/cls-own-batch/src/main/java/cn/sunline/cls/own/batch/daily/s6000/` 下创建类
2. 实现 `ItemProcessor<LineItem<List<LoanInfo>>, LineItem<List<LoanInfo>>>`
3. 在 `process()` 方法中遍历 `LineItem.getItem()` 中的 `List<LoanInfo>`
4. 调用 `p6000EntityUtil.flushEntity()` 刷新 JPA（可选）
5. **始终返回 item**（不要返回 null，否则链路中断）
6. 在 `s6000-core-step.xml` 的 `pDaily6000` bean 中按顺序添加
7. 同步更新 `daily6000ProcessService` bean 的 delegates 列表

### 11.2 关键注意事项

- **不加 `@Component`：** Processor 由 XML 配置实例化，不使用 Spring 注解扫描
- **日志使用 `@Slf4j`：**（新代码标准），存量代码使用 `LoggerFactory.getLogger()`
- **异常处理：** 不要吞掉异常，让 Spring Batch 的 retry/skip 机制处理
- **flush 控制：** 通过 `LoanCoreAppConfig.getDailyJobCfgBo()` 配置各处理器的 flush 开关
- **P6060StatLoan 调用位置：** 如果新 Processor 修改了影响借据统计的数据，需要考虑是否需要在前后加 `statLoan()` 调用

### 11.3 测试工具

`Daily6000ProcessService`（bean: `daily6000ProcessService`）提供手动触发单笔/批量日切处理的能力，**仅限开发测试使用**，会自行管理事务。
