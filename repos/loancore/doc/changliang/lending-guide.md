# 长亮层放款流程

> 适用范围：TFDSetupWithdraw（建账放款）、TFBPPSyn（支付回调）及相关 Filter 链
>
> 设计文档：https://wiki.caijj.net/pages/viewpage.action?pageId=207370670

## 1. 流程概览

放款是一个**两阶段异步流程**：

```
调用方 ──POST──> TFDSetupWithdraw ──> [创建合同/借据/分期/订单] ──> 返回 contrNo/billNo
                                              │
                                        [发起支付]
                                              │
支付系统 ──POST──> TFBPPSyn ──> [更新借据状态/还款计划/订单状态] ──> 返回成功/失败
```

| 阶段 | 事务码 | 入口 | 职责 |
|------|--------|------|------|
| 建账放款 | tfdSetupWithdraw | `SetupWithdrawContoller.tfdSetupWithdraw()` | 创建合同、借据、分期计划、订单，订单状态置为 J（支付中） |
| 支付回调 | tfbPPSyn | `PpsyncContoller.tfbPPSyn()` | 根据支付结果更新订单状态、借据状态，成功时落地资方还款计划 |

## 2. 建账放款（tfdSetupWithdraw）

### 2.1 入口

**Controller：** `loancore/.../cn/sunline/SetupWithdrawContoller.java`

```java
private final static String SETUP_WHTHDRAW = "tfdSetupWithdraw";

@PostMapping(value = "/tfdSetupWithdraw")
public TFDSetupWithdrawResp tfdSetupWithdraw(@RequestBody TFDSetupWithdrawReq req) {
    return controllerHandler.handler(SETUP_WHTHDRAW, req, TFDSetupWithdrawResp.class);
}
```

**XML 配置：** `cls-own/.../config/process-tfd-context.xml`，bean id = `tfdSetupWithdraw`

### 2.2 Filter 链

```
SetupWithdrawCustomerFilter.beforeProcess()   ← 分布式锁（applyNo / contrNo / uid+productGroup）
  │
  ├─ [pos=100] TFDSetupWithdrawIdeFilter       ← 幂等校验
  ├─ [pos=200] TFDSetupWithdrawLoadCheckFilter  ← 参数加载与校验
  ├─ [pos=300] TFDSetupWithdrawProcBizFilter    ← 核心业务：建合同、开户、放款
  └─ [pos=400] TFDSetupWithdrawProcPayFilter    ← 支付订单处理、组装响应
  │
SetupWithdrawCustomerFilter.afterProcess()    ← 释放分布式锁
```

所有 Filter 在同一事务组（transactionalGroup=100）内执行。

### 2.3 各 Filter 职责

**SetupWithdrawCustomerFilter（分布式锁）**

文件：`cls-base/.../tfd/setupwithdraw/SetupWithdrawCustomerFilter.java`

- `beforeProcess`：按 applyNo、contrNo、uid+productGroupCd 加锁，防止并发重复建账
- `afterProcess`：释放所有锁
- 产品组类型为 Z（账单类）时，锁 contrNo（放款）+ uid+productGroup（开户）

**TFDSetupWithdrawIdeFilter（pos=100，幂等校验）**

文件：`cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawIdeFilter.java`

- 按 applyNo 查询已有合同，若存在则填充 uid/contrNo/billNo 到响应，返回 STOP
- 不存在则 CONTINUE，进入后续 Filter

**TFDSetupWithdrawLoadCheckFilter（pos=200，参数加载与校验）**

文件：`cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawLoadCheckFilter.java`

- 校验 contrNo 是否已存在（防重复合同）
- 加载产品组、产品、子产品参数并校验
- 校验 exBizOrderId 是否重复
- 校验放款金额上限，超限返回 STOP + WDCS_001
- 校验风险利率上限，超限返回 STOP + WDCS_002

**TFDSetupWithdrawProcBizFilter（pos=300，核心业务处理）**

文件：`cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawProcBizFilter.java`

- `setupService.saveContr(req, info)` — 创建合同（loan_acct）
- `createAccount(wd, req, info)` — 条件性开户（accountStartFlag=true 且 setupMode=L）
- `withdrawService.processSetupMode(wd, ag, coupon, info, false)` — 创建借据、分期计划、订单
- 保存 SETUP 类型的贷款事件

**TFDSetupWithdrawProcPayFilter（pos=400，支付订单与响应）**

文件：`cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawProcPayFilter.java`

- 设置订单发送时间，更新订单状态为 J（支付中）
- 组装响应：uid、contrNo、billNo、exBizOrderId

## 3. 支付回调（tfbPPSyn）

### 3.1 入口

**Controller：** `loancore/.../cn/sunline/PpsyncContoller.java`

```java
private final static String PP_SYNC = "tfbPPSyn";

@PostMapping(value = "/tfbPPSyn")
public PushResp tfbPPSyn(@RequestBody PushReq req) {
    return controllerHandler.handler(PP_SYNC, req, PushResp.class);
}
```

**XML 配置：** `cls-own/.../config/process-tfb-context.xml`，bean id = `tfbPPSyn`

### 3.2 Filter 链

```
TFBPPSynCustomerFilter.beforeProcess()        ← 分布式锁（loancore:tfbPPSyn:{loanAcctNo}）
  │
  ├─ [pos=100] TFBPPSynIdeFilter               ← 幂等校验 + 还款计划校验
  ├─ [pos=200] TFBPPSynScheduleListCheckFilter  ← 资方还款计划金额校验
  ├─ [pos=300] TFBPPSynLoadCheckFilter          ← 加载订单/借据/产品参数
  ├─ [pos=400] TFBPPSynOrderUpdateFilter        ← 更新订单状态与金额
  ├─ [pos=500] TFBPPSynLoanTransitAmt           ← 清理在途金额（还款失败时）
  └─ [pos=600] TFBPPSynProcWithdrawFilter       ← 放款成功时创建借据与分期
  │
TFBPPSynCustomerFilter.afterProcess()          ← 释放分布式锁
```

所有 Filter 在同一事务组（transactionalGroup=100）内执行。

### 3.3 各 Filter 职责

**TFBPPSynCustomerFilter（分布式锁）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynCustomerFilter.java`

- 锁前缀 `loancore:tfbPPSyn:`，锁键为 loanAcctNo
- 仅对账单类产品（ProductGroupType.Z）且响应成功时加锁
- 非账单类产品或失败响应不加锁（返回 null）

**TFBPPSynIdeFilter（pos=100，幂等校验）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynIdeFilter.java`

- 按 orderId 或 exBizOrderId 查找订单
- 订单不存在且失败响应：记录警告，返回 STOP
- 订单不存在且非失败：抛异常 "cannot find payment order"
- 订单状态非 J（支付中）：幂等返回，STOP
- 校验还款计划（scheduleList）、担保费子项、AMC 费用金额

**TFBPPSynScheduleListCheckFilter（pos=200，还款计划校验）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynScheduleListCheckFilter.java`

- 仅在成功响应时校验
- 校验 scheduleList 非空
- 校验优惠金额非负、各期金额非负
- 校验 AMC 标识一致性
- 校验 fundCostIntRate 不大于 1
- 校验失败：写入错误响应，返回 STOP

**TFBPPSynLoadCheckFilter（pos=300，数据加载）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynLoadCheckFilter.java`

- 重新加载订单
- transAmt 为空时默认取 orderAmt
- 还款订单：加载借据（ClsLoan）、校验归档状态、加载产品参数
- 放款订单：加载 LoanReg、LoanDef、合同、产品参数，设置营销金额

**TFBPPSynOrderUpdateFilter（pos=400，订单状态更新）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynOrderUpdateFilter.java`

- 设置响应时间、respCode、respMemo
- 成功：校验 billNo、设置 dealAmt、校验 transAmt <= lendingAmt、更新订单状态为 S
- 处理中：更新订单状态为 J
- 失败：更新订单状态为 F、更新金额、设置 loanReg 状态为 F
- transAmt 与原金��不一致时，同步更新 order/loanReg/loanDef 金额（支持放款金额缩减）

**TFBPPSynLoanTransitAmt（pos=500，清理在途金额）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynLoanTransitAmt.java`

- 仅处理还款订单
- 失败时清理借据上的在途 BNP（余额和本金）

**TFBPPSynProcWithdrawFilter（pos=600，放款处理）**

文件：`cls-base/.../tfb/ppsyn/TFBPPSynProcWithdrawFilter.java`

- 仅处理 WITHDRAW 类型订单
- 设置附加信息、billNo、dealTime、subLoanList
- 更新资方、资产、放款机构、利率、渠道、优惠券、银行卡等信息
- 排序并设置资方还款计划（scheduleList）
- 加载贷款费用定义、罚息利率配置
- 设置外部风控码、协同主体、��担保主体、AMC 信息
- 成功时执行 `actionHandler.excute()` 创建借据及关联记录

## 4. 核心数据模型

放款流程涉及的核心表（库：dsloankernel.loancore）：

```
借据合同 cls_loan_acct  ──1:N──>  借据 cls_loan  ──1:N──>  分期 cls_loan_term  ──N:N──>  账单 cls_loan_stmt
                                      │
                                      └──1:N──>  订单 cls_order
```

| 表 | 关键字段 | 放款阶段写入时机 |
|----|----------|------------------|
| cls_loan_acct | uid, loanAcctNo, contrNo, productGroupCd, withdrawType | SetupWithdraw ProcBiz（建合同） |
| cls_loan_reg | exBizOrderId, uid, billNo, loanPrin, productCd | SetupWithdraw ProcBiz（登记借据） |
| cls_loan | billNo, uid, withdrawAmt, lendStatus, repayMethod, loanTerm | PPSyn ProcWithdraw（成功时创建） |
| cls_loan_term | termNo, pmtDueDate, origSchdPrin/Int/GuarFee, schdAmt | PPSyn ProcWithdraw（成功时创建） |
| cls_order | orderId, exBizOrderId, orderType=WITHDRAW, orderStatus | SetupWithdraw ProcPay（J）→ PPSyn OrderUpdate（S/F） |

**借据状态流转（lendStatus）：**

```
CREATED（放款创建）→ THIRD_PAYING（放款中）→ LENDING（已放款）
                                           → LEND_FAIL（放款失败）
```

**订单状态流转（orderStatus）：**

```
U（未支付）→ J（支付中）→ S（已支付）
                        → F（支付失败）
```

## 5. 关键业务规则

| 规则 | 说明 |
|------|------|
| 金额单位 | 以分为单位的整数，decimal(19,0) |
| 利率精度 | decimal(12,8) |
| 还款方式 | AT（随借随还）、AP（等额本金）、AI（等额本息）、IF（先息后本）、OT（一次性还本付息） |
| 一次性还本付息 | 必须上送 cycleInterval（贷款周期） |
| 放款金额缩减 | PPSyn 回调的 transAmt 可小于原 withdrawAmt，系统自动同步更新 order/loanReg/loanDef |
| 产品组类型 | Z（账单类）— 按账单周期出账；D（到期类）— 按到期日还款 |
| 提款类型 | S（单次提款）、M（多次提款）、O（一次性提款） |
| 幂等机制 | SetupWithdraw 按 applyNo 幂等；PPSyn 按订单状态非 J 幂等 |

## 6. 关键文件索引

### tfdSetupWithdraw（建账放款）

| 文件 | 说明 |
|------|------|
| `loancore/.../cn/sunline/SetupWithdrawContoller.java` | Controller 入口 |
| `cls-own/.../config/process-tfd-context.xml` | Filter 链 XML 配置 |
| `cls-base/.../tfd/setupwithdraw/SetupWithdrawCustomerFilter.java` | 分布式锁 |
| `cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawIdeFilter.java` | 幂等校验 |
| `cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawLoadCheckFilter.java` | 参数加载与校验 |
| `cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawProcBizFilter.java` | 核心业务处理 |
| `cls-base/.../tfd/setupwithdraw/TFDSetupWithdrawProcPayFilter.java` | 支付订单与响应 |

### tfbPPSyn（支付回调）

| 文件 | 说明 |
|------|------|
| `loancore/.../cn/sunline/PpsyncContoller.java` | Controller 入口 |
| `cls-own/.../config/process-tfb-context.xml` | Filter 链 XML 配置 |
| `cls-base/.../tfb/ppsyn/TFBPPSynCustomerFilter.java` | 分布式锁 |
| `cls-base/.../tfb/ppsyn/TFBPPSynIdeFilter.java` | 幂等校验 |
| `cls-base/.../tfb/ppsyn/TFBPPSynScheduleListCheckFilter.java` | 还款计划校验 |
| `cls-base/.../tfb/ppsyn/TFBPPSynLoadCheckFilter.java` | 数据加载 |
| `cls-base/.../tfb/ppsyn/TFBPPSynOrderUpdateFilter.java` | 订单状态更新 |
| `cls-base/.../tfb/ppsyn/TFBPPSynLoanTransitAmt.java` | 清理在途金额 |
| `cls-base/.../tfb/ppsyn/TFBPPSynProcWithdrawFilter.java` | 放款处理 |

### 协议定义

| 文件 | 说明 |
|------|------|
| `cls-base/.../api/tfd/proto/TFDSetupWithdrawReq.java` | 建账放款请求 |
| `cls-base/.../api/tfd/proto/TFDSetupWithdrawResp.java` | 建账放款响应 |
| `cls-base/.../api/tfb/proto/TFBPPSynReq.java` | 支付回调请求 |
| `loancore-feignclient/.../PpsynClient.java` | PPSyn Feign 客户端 |
