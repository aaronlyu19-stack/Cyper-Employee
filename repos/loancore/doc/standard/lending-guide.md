# 业务层放款流程

> 适用范围：LendController、LendService、Processor 链（试算/入账/联合贷/资金账）
>
> 设计文档：
> - [账务中心放款设计](https://wiki.caijj.net/pages/viewpage.action?pageId=313951637)
> - [账务中心放款详细设计](https://wiki.caijj.net/pages/viewpage.action?pageId=317211467)

## 1. 流程概览

放款分为**试算**和**入账**两个阶段，均通过 Processor 链执行，并根据是否联合贷走不同链路。

```mermaid
flowchart TD
    A[LendController] --> B{接口类型}
    B -->|POST /lend/trial| C[lendTrial]
    B -->|POST /lend/income| D[lendIncome]
    B -->|POST /lend/rate/trial| E[lendRateTrial]

    C --> F{jointLoan?}
    F -->|false| G[LendTrialProcessorType<br/>9 步标准试算]
    F -->|true| H[JointLendTrialProcessorType<br/>4 步联合贷试算]

    D --> I{jointLoan?}
    I -->|false| J[LendIncomeProcessorType<br/>12 步标准入账]
    I -->|true| K[JointLendIncomeProcessorType<br/>7 步联合贷入账]

    style G fill:#e1f5fe
    style H fill:#fff3e0
    style J fill:#e1f5fe
    style K fill:#fff3e0
```

另有资金账入账链路 `FundLendIncomeProcessorType`（12 步），由 `fundLendIncome` 方法触发。

## 2. 入口层

### 2.1 Controller

**文件：** `loancoreapi/.../controller/LendController.java`

```java
@Api(value = "借款")
@RestController
public class LendController {

    @PostMapping(value = "/lend/rate/trial")
    public LendRateTrialResp lendRateTrial(@Valid @RequestBody LendRateTrialReq req);

    @PostMapping(value = "/lend/trial")
    public LendTrialResp lendTrial(@Valid @RequestBody LendTrialReq req);

    @PostMapping(value = "/lend/income")
    public LendIncomeResp lendIncome(@Valid @RequestBody LendIncomeReq req);
}
```

**lendIncome 特殊校验：**
- ENJOY_PAY 产品：`bankCardId` 可为空（卡卡住问题），但 `firstRepaymentDate` 必填
- 其他产品：`bankCardId` 必填

### 2.2 Service

**文件：** `loancore-component/.../service/LendService.java`

```mermaid
flowchart LR
    subgraph lendTrial
        T1[Mapper 转换 Req→LoanBO] --> T2[加载 LendConfig]
        T2 --> T3{jointLoan?}
        T3 -->|false| T4[LendTrialContext<br/>+ LendTrialProcessorType]
        T3 -->|true| T5[JointLendTrialContext<br/>+ JointLendTrialProcessorType]
    end

    subgraph lendIncome
        I1[Mapper 转换 Req→LoanBO] --> I2[查询系统状态]
        I2 --> I3{jointLoan?}
        I3 -->|false| I4[LendIncomeContext<br/>+ LendIncomeProcessorType]
        I3 -->|true| I5[JointLendIncomeContext<br/>+ JointLendIncomeProcessorType]
    end
```

**关键注解：**
- `@DistLock(lockKeyPreFix = "loancore:lendTrial:", lockKey = "#req.reqSerial")` — 试算按 reqSerial 加锁
- `@DistLock(lockKeyPreFix = "loancore:lendIncome:", lockKey = "#req.uid")` — 入账按 uid 加锁

**Service 三步式流程：** Mapper 转换 → 构建 Context → `processorChain.doProcess(context, XxxProcessorType.getProcessorList())`

## 3. Processor 链机制

### 3.1 执行流程

```mermaid
sequenceDiagram
    participant S as LendService
    participant C as ProcessorChain
    participant CF as ProcessorConfig
    participant P as IProcessor

    S->>C: doProcess(context, processorNames)
    loop 每个 processorName
        C->>CF: processorMapping.get(enumName)
        CF-->>C: beanName
        C->>C: feeFunctionProcessorMap.get(beanName)
        C->>P: process(context)
        alt 返回 STOP
            P-->>C: ExecuteStatus.STOP
            C-->>S: 终止链路，返回 context
        else 返回 CONTINUE
            P-->>C: ExecuteStatus.CONTINUE
            C->>C: 继续下一个 Processor
        end
    end
```

### 3.2 配置映射

**ProcessorConfig** 从 `config-processor.properties` 加载映射：

```properties
# 枚举名 → Spring Bean 名
loan.processor.processorMapping.LOAN_RATE_CALCULATE=InterestRateProcessor
loan.processor.processorMapping.LOAN_TRIAL_CHECK=LendTrialCheckProcessor
loan.processor.processorMapping.LEND_CONFIG=LendConfigProcessor
...
```

**ProcessorType 枚举** 定义执行顺序（按 seq 排序），`getProcessorList()` 返回枚举名列表。

### 3.3 基类层次

```
IProcessor<T>
  └── BaseFeeFunctionProcessor<T extends FeeFunctionContext>   ← process() 模板：doProcess + snapshot + 计时
        └── BaseLendProcessor<T extends LendContext>           ← doSnapshot：深拷贝 termList 到 snapshotTermMap
```

- `process()` 调用 `doProcess()`，然后自动做 snapshot（深拷贝当前 termList）和执行计时
- 子类只需重写 `doProcess()` 和可选的 `snapshot()`（返回 false 跳过快照）

## 4. 标准试算链路（LendTrialProcessorType）

### 4.1 链路总览

```mermaid
flowchart TD
    P1["[seq=10] InterestRateProcessor<br/>利率计算及校验"] --> P2["[seq=20] LendTrialCheckProcessor<br/>账务基本信息校验"]
    P2 --> P3["[seq=30] LendConfigProcessor<br/>加载借款配置"]
    P3 --> P4["[seq=40] RepayDateProcessor<br/>还款日计算"]
    P4 --> P5["[seq=50] PrincipalInterestProcessor<br/>本息计算"]
    P5 --> P6["[seq=60] GuaranteeProcessor<br/>担保费计算"]
    P6 --> P7["[seq=70] FeeFunctionNoneProcessor<br/>产品优惠计算（空操作）"]
    P7 --> P8["[seq=80] FeeFunctionNoneProcessor<br/>优惠券计算（空操作）"]
    P8 --> P9["[seq=90] LendTrialRespProcessor<br/>组装试算响应"]

    style P7 fill:#f5f5f5,stroke-dasharray: 5 5
    style P8 fill:#f5f5f5,stroke-dasharray: 5 5
    style P9 fill:#c8e6c9
```

### 4.2 各 Processor 职责

**InterestRateProcessor（利率校验）**

文件：`loancore-component/.../processor/lend/InterestRateProcessor.java`

- 校验 `riskIntRate` 非空
- 若 `interestRate` 已设置：校验 > 0 且 <= riskIntRate
- 若 `interestRate` 为空：默认取 riskIntRate
- Context 写入：`loan.setInterestRate()`

**LendTrialCheckProcessor（账户校验）**

文件：`loancore-component/.../processor/lend/LendTrialCheckProcessor.java`

- 按 uid + productCd + assetId + channel 查询信用账户
- 校验账户存在（否则抛 `ACCOUNT_NOT_EXIST`）
- Context 写入：`loan.setLoanAcctNo()` / `setRepaymentDay()` / `setStmtDay()`

**LendConfigProcessor（配置加载）**

文件：`loancore-component/.../processor/lend/LendConfigProcessor.java`

- 从参数网关加载 `LendConfig`
- 联合贷校验：jointLoan=true 时必须有联合贷配置且启用；jointLoan=false 时不能有
- Context 写入：`context.setLendConfig()` / `setLoanEventMappingConfigMap()`
- `snapshot()` 返回 false（不做快照）

**RepayDateProcessor（还款日计算）**

文件：`loancore-component/.../processor/lend/RepayDateProcessor.java`

- 通过 `TermDueDateAdapter` 计算各期还款日
- 判断首期是否按日计息
- Context 写入：`context.setCurrentTermList()` / `setFirstCalcInterestByDay()`

**PrincipalInterestProcessor（本息计算）**

文件：`loancore-component/.../processor/lend/PrincipalInterestProcessor.java`

- 通过 `TermPrincipalAndInterestAdapter` 计算各期本金和利息
- 将计算结果合并到 currentTermList 的每一期
- Context 写入：更新 `currentTermList` 中每期的本金/利息字段

**GuaranteeProcessor（担保费计算）**

文件：`loancore-component/.../processor/lend/GuaranteeProcessor.java`

- 三阶段计算：
  1. 担保费：`lendConfig.guarantee=false` → 跳过；`guaranteeRecharge=true` → 从回灌数据取；否则 → 适配器计算
  2. 子担保费：`lendConfig.doubleGuarantee=false` → 跳过；否则 → 适配器计算
  3. 合并：将担保费和子担保费写入 currentTermList

**FeeFunctionNoneProcessor（空操作）**

- 产品优惠计算和优惠券计算当前为占位符，直接返回 CONTINUE

**LendTrialRespProcessor（响应组装）**

文件：`loancore-component/.../processor/lend/LendTrialRespProcessor.java`

- 格式化 termList（金额精度处理）
- 执行 `checkManager.checkLoanBO()` 校验
- 累计各期总额：本金、利息、担保费、调整金额、优惠金额
- IRR → APR 转换计算年化利率
- 组装 `LendTrialResp` 并 `context.setResult()`
- 返回 `ExecuteStatus.STOP`（终止链路）

## 5. 标准入账链路（LendIncomeProcessorType）

### 5.1 链路总览

```mermaid
flowchart TD
    P1["[seq=1] LendIncomeIdempotentProcessor<br/>幂等校验"] --> P2["[seq=2] InterestRateProcessor<br/>利率计算"]
    P2 --> P3["[seq=3] LendCheckProcessor<br/>借款校验"]
    P3 --> P4["[seq=4] LendConfigProcessor<br/>加载借款配置"]
    P4 --> P5["[seq=5] RepayDateProcessor<br/>还款日计算"]
    P5 --> P6["[seq=6] PrincipalInterestProcessor<br/>本息计算"]
    P6 --> P7["[seq=7] GuaranteeProcessor<br/>担保费计算"]
    P7 --> P8["[seq=8] FeeFunctionNoneProcessor<br/>产品优惠（空操作）"]
    P8 --> P9["[seq=9] FeeFunctionNoneProcessor<br/>优惠券（空操作）"]
    P9 --> P10["[seq=10] LendIncomeLoanCodeProcessor<br/>生成账务码"]
    P10 --> P11["[seq=11] LendIncomeProcessor<br/>持久化入账"]
    P11 --> P12["[seq=12] LendIncomeRespProcessor<br/>组装响应"]

    style P1 fill:#ffecb3
    style P8 fill:#f5f5f5,stroke-dasharray: 5 5
    style P9 fill:#f5f5f5,stroke-dasharray: 5 5
    style P11 fill:#c8e6c9
```

入账链路与试算链路共享 seq=2~9 的计算 Processor（InterestRate → Config → RepayDate → PrincipalInterest → Guarantee），前置增加幂等校验和更严格的借款校验，后置增加账务码生成、持久化和响应组装。

### 5.2 入账专有 Processor

**LendIncomeIdempotentProcessor（幂等校验）**

文件：`loancore-component/.../processor/lend/LendIncomeIdempotentProcessor.java`

- 按 uid + exBizOrderId 查询 `LoanRegDO`
- 若 loanReg 为空：校验同一 billNo 下无重复登记（防重复订单）
- 若 loanReg 存在：
  - 状态为 S（成功）：查询实际 LoanDO，构建幂等响应
  - 其他状态：返回 loanReg 当前状态
  - 返回 `ExecuteStatus.STOP`（短路链路）
- 无重复时返回 `ExecuteStatus.CONTINUE`

**LendCheckProcessor（借款校验）**

文件：`loancore-component/.../processor/lend/LendCheckProcessor.java`

- 查询信用账户（同 LendTrialCheckProcessor）
- 额外校验：
  - 在贷本金不超过 `loanPrincipalLimit`
  - 利率在 `[loanIntRateLowerLimit, loanIntRateUpperLimit]` 范围内
  - 贷款期数不超过 `loanYearLimit * 12`
  - 贷款期数不超过 `loanTermLimit`
- Context 写入：`loan.setLoanAcctNo()` / `setRepaymentDay()` / `setStmtDay()` / `setCustomerNo()`

**LendIncomeLoanCodeProcessor（账务码生成）**

文件：`loancore-component/.../processor/lend/LendIncomeLoanCodeProcessor.java`

- 为每期生成 `termId`（`termManager.generateTermId(billNo, loanTerm, termNo)`）
- 加载账务码配置（`loanCodeRepositoryProxy.queryLoanCodeConfigMap()`）
- 构建 `LoanCodeInputBO`（事件类型 = CREATION）
- 按各期组件变化量（本金/利息/担保费等）生成 `List<LoanCodeDO>`
- 标记 `LoanTypeEnum.NORMAL`
- Context 写入：`context.setLendLoanCodeList()` / `setLoanCodeConfigMap()`，每期设置 `termId`

**LendIncomeProcessor（持久化入账）**

文件：`loancore-component/.../processor/lend/LendIncomeProcessor.java`

- 获取下一个台账序号（`ledgerManager.getNextLedgerSeq()`）
- 通过 `lendUtilService.transferIncomeObj()` 将 Context 转换为 `LoanSaveDTO`
- 调用 `loanRepositoryProxy.saveLoan()` 持久化
- 保存内容：loan、loan_ext、term、term_ext、loan_log、term_log、order、loan_reg、loan_def、accounting codes

**LendIncomeRespProcessor（响应组装）**

文件：`loancore-component/.../processor/lend/LendIncomeRespProcessor.java`

- 查询已持久化的 `LoanDO`
- 组装 `LendIncomeResp`：loanStatus、billNo、extBizOrderId
- `context.setResult()`

## 6. 联合贷试算链路（JointLendTrialProcessorType）

### 6.1 链路总览

```mermaid
flowchart TD
    J1["[seq=10] JointLoanSplitAmtProcessor<br/>金额拆分"] --> J2["[seq=20] JointSubLendTrialProcessor<br/>子借据试算"]
    J2 --> J3["[seq=30] JointMergeLendTrialProcessor<br/>合并主订单"]
    J3 --> J4["[seq=40] JointLendTrialRespProcessor<br/>组装响应"]

    style J1 fill:#fff3e0
    style J2 fill:#fff3e0
    style J4 fill:#c8e6c9
```

### 6.2 执行流程

```mermaid
sequenceDiagram
    participant S as LendService
    participant SP as SplitAmtProcessor
    participant SUB as SubLendTrialProcessor
    participant PC as ProcessorChain
    participant MG as MergeProcessor
    participant RP as RespProcessor

    S->>SP: 按出资比例拆分金额
    SP-->>SUB: List<JointSubLoanTrial>
    loop 每个子借据
        SUB->>PC: doProcess(subContext, JointSubLendTrialProcessorType)
        Note right of PC: 内嵌标准试算链路<br/>（InterestRate→Check→Config→<br/>RepayDate→PrincipalInterest→<br/>Guarantee→Resp）
        PC-->>SUB: 子借据试算结果
    end
    SUB-->>MG: 所有子借据 termTrials
    MG->>MG: 按 termNo 合并各期金额
    MG-->>RP: mainTermList
    RP->>RP: 计算总额 + APR
    RP-->>S: LendTrialResp (含 jointSubLoanTrialList)
```

### 6.3 各 Processor 职责

**JointLoanSplitAmtProcessor（金额拆分）**

文件：`loancore-component/.../processor/lend/joint/JointLoanSplitAmtProcessor.java`

- 校验联合贷配置：存在、启用、有资产配置、出资比例之和 = 1.0
- 按 `contributionRatio` 拆分 `withdrawAmt` 到各资方
- 构建 `List<JointSubLoanTrial>`（含 subAssetId、principal、backUp 标志）

**JointSubLendTrialProcessor（子借据试算）**

文件：`loancore-component/.../processor/lend/joint/JointSubLendTrialProcessor.java`

- 遍历每个 `JointSubLoanTrial`
- 复制主 LoanBO，覆盖 assetId 和 withdrawAmt
- 创建独立 `LendTrialContext`，执行内嵌标准试算链路
- 提取子借据试算结果，转换为 `JointSubTermTrial` 列表

**JointMergeLendTrialProcessor（合并主订单）**

文件：`loancore-component/.../processor/lend/joint/JointMergeLendTrialProcessor.java`

- 按 termNo 合并所有子借据的各期金额（本金、利息、担保费、优惠等逐项累加）
- 执行 `checkManager.checkJointTrialTermList()` 校验
- Context 写入：`context.setMainTermList()`

**JointLendTrialRespProcessor（响应组装）**

文件：`loancore-component/.../processor/lend/joint/JointLendTrialRespProcessor.java`

- 计算合并后的总额
- 组装 `LendTrialResp`（含 `jointSubLoanTrialList` 子借据明细）
- 返回 `ExecuteStatus.STOP`

## 7. 联合贷入账链路（JointLendIncomeProcessorType）

### 7.1 链路总览

```mermaid
flowchart TD
    J1["[seq=10] LendIncomeIdempotentProcessor<br/>幂等校验"] --> J2["[seq=20] InterestRateProcessor<br/>利率计算"]
    J2 --> J3["[seq=30] LendConfigProcessor<br/>加载借款配置"]
    J3 --> J4["[seq=40] JointLendCheckProcessor<br/>联合贷借款校验"]
    J4 --> J5["[seq=50] JointSubLendIncomeProcessor<br/>子借据放款入账"]
    J5 --> J6["[seq=60] JointLendIncomeProcessor<br/>合并主订单入账"]
    J6 --> J7["[seq=70] JointLendIncomeRespProcessor<br/>组装响应"]

    style J4 fill:#fff3e0
    style J5 fill:#fff3e0
    style J6 fill:#fff3e0
    style J7 fill:#c8e6c9
```

### 7.2 执行流程

```mermaid
sequenceDiagram
    participant S as LendService
    participant IDE as IdempotentProcessor
    participant CHK as JointLendCheckProcessor
    participant SUB as JointSubLendIncomeProcessor
    participant PC as ProcessorChain
    participant INC as JointLendIncomeProcessor
    participant RP as RespProcessor

    S->>IDE: 幂等校验
    IDE->>CHK: 利率计算 + 配置加载
    CHK->>CHK: 校验联合贷配置 + 子借据金额之和 = withdrawAmt
    CHK->>SUB: 通过校验
    loop 每个子借据
        SUB->>PC: doProcess(subContext, JointSubLendIncomeProcessorType)
        Note right of PC: 内嵌子入账链路<br/>（Config→RepayDate→<br/>PrincipalInterest→Guarantee→<br/>LoanCode→SubResult）
        PC-->>SUB: SubLoanSaveDTO
    end
    SUB-->>INC: jointSubloanSaveDTOList
    INC->>INC: 创建主订单 + 主借据 + 合并持久化
    INC-->>RP: 持久化完成
    RP-->>S: LendIncomeResp
```

### 7.3 联合贷入账专有 Processor

**JointLendCheckProcessor（联合贷校验）**

文件：`loancore-component/.../processor/lend/joint/JointLendCheckProcessor.java`

- 校验联合贷配置存在且启用
- 校验 `jointSubLoanInfoList` 非空
- 校验子借据本金之和 = `withdrawAmt`
- 查询信用账户，校验存在
- 校验额度上限、利率范围、期数上限（同 LendCheckProcessor）

**JointSubLendIncomeProcessor（子借据入账）**

文件：`loancore-component/.../processor/lend/joint/JointSubLendIncomeProcessor.java`

- 遍历每个 `JointSubLoanInfo`
- 匹配 `JointLoanAssetConfig`，生成子 billNo
- 复制 LoanBO，覆盖 billNo、assetId、withdrawAmt
- 创建独立 `LendIncomeContext`，覆盖 `guaranteeFeeTangent` 为 `jointLoanFundCostIntRate`
- 执行内嵌子入账链路（`JointSubLendIncomeProcessorType`）
- 收集各子借据的 `SubLoanSaveDTO`
- Context 写入：`context.setNextLedgerSeq()` / `setJointSubloanSaveDTOList()`

**JointLendIncomeProcessor（主订单入账）**

文件：`loancore-component/.../processor/lend/joint/JointLendIncomeProcessor.java`

- 创建主订单、主借据、主分期计划
- 合并所有子借据的持久化数据
- 统一调用 `loanRepositoryProxy` 持久化

**JointLendIncomeRespProcessor（响应组装）**

- 查询已持久化的主借据
- 组装 `LendIncomeResp`

## 8. 资金账入账链路（FundLendIncomeProcessorType）

### 8.1 链路总览

| seq | 枚举值 | Processor | 说明 |
|-----|--------|-----------|------|
| 1 | FUND_LEND_INCOME_IDEMPOTENT | FundLendIncomeIdempotentProcessor | 幂等校验 |
| 2 | FUND_LOAN_RATE_CALCULATE | InterestRateProcessor | 利率计算 |
| 3 | FUND_LOAN_CHECK | LendCheckProcessor | 借款校验 |
| 4 | FUND_LEND_CONFIG | LendConfigProcessor | 加载配置 |
| 5 | FUND_REPAY_DATE_CALCULATE | RepayDateProcessor | 还款日计算 |
| 6 | FUND_PRINCIPAL_INTEREST_CALCULATE | PrincipalInterestProcessor | 本息计算 |
| 7 | FUND_GUARANTEE_CALCULATE | GuaranteeProcessor | 担保费计算 |
| 8 | FUND_PRODUCT_COUPON_CALCULATE | FeeFunctionNoneProcessor | 产品优惠（空操作） |
| 9 | FUND_COUPON_CALCULATE | FeeFunctionNoneProcessor | 优惠券（空操作） |
| 10 | FUND_LEND_INCOME_LOAN_CODE | FundLendIncomeLoanCodeProcessor | 账务码生成 |
| 11 | FUND_LEND_INCOME | FundLendIncomeProcessor | 持久化入账 |
| 12 | FUND_LEND_INCOME_RESP | FundLendIncomeRespProcessor | 组装响应 |

资金账链路结构与标准入账链路一致（12 步），但幂等校验、账务码生成、持久化和响应使用资金账专用实现（`Fund*` 前缀 Processor）。seq=2~9 的计算 Processor 与标准链路共享。

## 9. Context 层次结构

```mermaid
classDiagram
    class FeeFunctionContext {
        +String org
        +LocalDate businessDate
        +LocalDateTime businessDateTime
    }

    class LendContext {
        +List~TermWihBigDecimalBO~ currentTermList
        +Map~String, List~ snapshotTermMap
        +boolean firstCalcInterestByDay
        +LoanBO loan
        +LendConfig lendConfig
        +Map~LoanEventEnum, LoanEventMappingConfig~ loanEventMappingConfigMap
        +LocalDateTime rechargeWithdrawDate
    }

    class LendTrialContext {
        +LendTrialResp result
    }

    class LendIncomeContext {
        +List~LoanCodeDO~ lendLoanCodeList
        +Map~String, LoanCodeConfigDO~ loanCodeConfigMap
        +LendIncomeResp result
        +SubLoanSaveDTO subloanSaveDTO
        +LedgerSeqDO nextLedgerSeq
    }

    class JointLendTrialContext {
        +List~JointSubLoanTrial~ subLoanTrials
        +List~TermTrial~ mainTermList
        +LendTrialResp result
    }

    class JointLendIncomeContext {
        +List~SubLoanSaveDTO~ jointSubloanSaveDTOList
    }

    FeeFunctionContext <|-- LendContext
    LendContext <|-- LendTrialContext
    LendContext <|-- LendIncomeContext
    LendContext <|-- JointLendTrialContext
    LendIncomeContext <|-- JointLendIncomeContext
```

| Context | 使用场景 | 关键字段 |
|---------|----------|----------|
| `FeeFunctionContext` | 所有费用计算的根 Context | org、businessDate |
| `LendContext` | 所有放款 Processor 的基础 Context | loan、lendConfig、currentTermList、snapshotTermMap |
| `LendTrialContext` | 标准试算 | result（LendTrialResp） |
| `LendIncomeContext` | 标准入账 / 资金账入账 | lendLoanCodeList、loanCodeConfigMap、result（LendIncomeResp） |
| `JointLendTrialContext` | 联合贷试算 | subLoanTrials、mainTermList |
| `JointLendIncomeContext` | 联合贷入账 | jointSubloanSaveDTOList |

**snapshotTermMap 机制：** 每个 Processor 执行后，`BaseLendProcessor.doSnapshot()` 自动将 `currentTermList` 深拷贝一份存入 `snapshotTermMap`，key 为 Processor 类名。用于调试和对账，可追溯每一步计算后的分期计划状态。

## 10. 计算组件设计

放款计算流程由四个核心组件串联完成，每个组件通过 Adapter 模式封装，Processor 调用 Adapter，Adapter 内部选择具体计算工厂。

### 10.1 组件总览

```mermaid
flowchart LR
    subgraph 计算流水线
        A[还款日组件] --> B[本息组件]
        B --> C[保费组件]
        C --> D[优惠组件]
    end

    A -.-> A1[TermDueDateAdapter]
    B -.-> B1[TermPrincipalAndInterestAdapter]
    C -.-> C1[TermGuaranteeAdapter]
    D -.-> D1[FeeFunctionNoneProcessor]
```

### 10.2 还款日组件

**Adapter：** `TermDueDateAdapter`
**Processor：** `RepayDateProcessor`

| 输入 | 输出 |
|------|------|
| withdrawDate、loanTerm、repaymentDay、repayMethod、cycleInterval | List&lt;TermDueDate&gt;（各期还款日）、firstCalcInterestByDay |

- 支持多种还款方式的还款日计算：等额本息(AI)、等额本金(AP)、先息后本(IF)、随借随还(AT)、一次性还本付息(OT)
- OT 方式必须上送 `cycleInterval`（贷款周期）
- 首期可能按日计息（首期天数与标准周期不同时）

### 10.3 本息组件

**Adapter：** `TermPrincipalAndInterestAdapter`
**Processor：** `PrincipalInterestProcessor`

| 输入 | 输出 |
|------|------|
| withdrawAmt、interestRate、loanTerm、repayMethod、currentTermList | List&lt;TermPrincipalInterest&gt;（各期本金/利息） |

- 按还款方式选择计算工厂：
  - AI（等额本息）：每期还款额固定，本金递增、利息递减
  - AP（等额本金）：每期本金固定，利息递减
  - IF（先息后本）：前 N-1 期只还利息，末期还本+利息
  - OT（一次性还本付息）：末期一次性还本付息
  - AT（随借随还）：按日计息

### 10.4 保费组件

**Adapter：** `TermGuaranteeAdapter`
**Processor：** `GuaranteeProcessor`

| 输入 | 输出 |
|------|------|
| withdrawAmt、guaranteeFeeRate、loanTerm、currentTermList、lendConfig | List&lt;TermGuaranteeFee&gt;（各期担保费） |

- 三种模式：
  - `guarantee=false`：无担保费
  - `guaranteeRecharge=true`：回灌模式，从上游传入的 `termRechargeList` 取担保费
  - 默认：通过适配器计算
- 双担保（`doubleGuarantee=true`）：额外计算子担保费

### 10.5 优惠组件

**Processor：** `FeeFunctionNoneProcessor`（当前为空操作占位符）

- 产品优惠计算（seq=70/8）和优惠券计算（seq=80/9）预留了扩展点
- 当前直接返回 CONTINUE，不做任何计算

## 11. 关键文件索引

### 入口层

| 文件 | 说明 |
|------|------|
| `loancoreapi/.../controller/LendController.java` | Controller 入口（3 个接口） |
| `loancore-component/.../service/LendService.java` | Service 编排（标准/联合贷分支） |

### Processor 链配置

| 文件 | 说明 |
|------|------|
| `loancore-function/.../enums/processor/lend/LendTrialProcessorType.java` | 标准试算链（9 步） |
| `loancore-function/.../enums/processor/lend/LendIncomeProcessorType.java` | 标准入账链（12 步） |
| `loancore-function/.../enums/processor/lend/JointLendTrialProcessorType.java` | 联合贷试算链（4 步） |
| `loancore-function/.../enums/processor/lend/JointLendIncomeProcessorType.java` | 联合贷入账链（7 步） |
| `loancore-function/.../enums/FundLendIncomeProcessorType.java` | 资金账入账链（12 步） |
| `loancore-component/.../processor/ProcessorChain.java` | 链执行器 |
| `loancore-component/.../config/ProcessorConfig.java` | 枚举名→Bean 名映射配置 |

### 标准 Processor

| 文件 | 说明 |
|------|------|
| `loancore-component/.../processor/lend/InterestRateProcessor.java` | 利率计算及校验 |
| `loancore-component/.../processor/lend/LendTrialCheckProcessor.java` | 试算账户校验 |
| `loancore-component/.../processor/lend/LendCheckProcessor.java` | 入账借款校验（含额度/利率/期数上限） |
| `loancore-component/.../processor/lend/LendConfigProcessor.java` | 加载借款配置 |
| `loancore-component/.../processor/lend/RepayDateProcessor.java` | 还款日计算 |
| `loancore-component/.../processor/lend/PrincipalInterestProcessor.java` | 本息计算 |
| `loancore-component/.../processor/lend/GuaranteeProcessor.java` | 担保费计算 |
| `loancore-component/.../processor/lend/LendTrialRespProcessor.java` | 试算响应组装 |
| `loancore-component/.../processor/lend/LendIncomeIdempotentProcessor.java` | 入账幂等校验 |
| `loancore-component/.../processor/lend/LendIncomeLoanCodeProcessor.java` | 账务码生成 |
| `loancore-component/.../processor/lend/LendIncomeProcessor.java` | 持久化入账 |
| `loancore-component/.../processor/lend/LendIncomeRespProcessor.java` | 入账响应组装 |

### 联合贷 Processor

| 文件 | 说明 |
|------|------|
| `loancore-component/.../processor/lend/joint/JointLoanSplitAmtProcessor.java` | 金额按出资比例拆分 |
| `loancore-component/.../processor/lend/joint/JointSubLendTrialProcessor.java` | 子借据试算（内嵌标准链） |
| `loancore-component/.../processor/lend/joint/JointMergeLendTrialProcessor.java` | 合并子借据试算结果 |
| `loancore-component/.../processor/lend/joint/JointLendTrialRespProcessor.java` | 联合贷试算响应 |
| `loancore-component/.../processor/lend/joint/JointLendCheckProcessor.java` | 联合贷借款校验 |
| `loancore-component/.../processor/lend/joint/JointSubLendIncomeProcessor.java` | 子借据入账（内嵌子链） |
| `loancore-component/.../processor/lend/joint/JointLendIncomeProcessor.java` | 主订单合并入账 |
| `loancore-component/.../processor/lend/joint/JointSubLendIncomeResultProcessor.java` | 子借据入账结果转换 |

### Context 类

| 文件 | 说明 |
|------|------|
| `loancore-component/.../processor/FeeFunctionContext.java` | 根 Context |
| `loancore-component/.../processor/lend/context/LendContext.java` | 放款基础 Context |
| `loancore-component/.../processor/lend/context/LendTrialContext.java` | 标准试算 Context |
| `loancore-component/.../processor/lend/context/LendIncomeContext.java` | 标准入账 Context |
| `loancore-component/.../processor/lend/context/JointLendTrialContext.java` | 联合贷试算 Context |
| `loancore-component/.../processor/lend/context/JointLendIncomeContext.java` | 联合贷入账 Context |

### 协议定义

| 文件 | 说明 |
|------|------|
| `loancore-common/.../req/LendTrialReq.java` | 试算请求 |
| `loancore-common/.../resp/LendTrialResp.java` | 试算响应 |
| `loancore-common/.../req/LendIncomeReq.java` | 入账请求 |
| `loancore-common/.../resp/LendIncomeResp.java` | 入账响应 |
| `loancore-component/.../mapper/LendMapper.java` | Req→BO 转换 |
