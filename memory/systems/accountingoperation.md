# accountingoperation - 账务操作系统

## 基本信息

- **仓库地址：** `git@gitlab.caijj.net:yanfayibu/server-loancore/accountingoperation.git`
- **工作区路径：** `repos/accountingoperation/`
- **模块：** accountingoperation（主模块）、accountingoperation-common、accountingoperation-feignclient、accountingoperation-rpc

## 定位

账务操作系统，负责调账工单的全生命周期管理：试算 → 规则匹配 → 工单创建 → BPM 审批 → 结果回写。是调账流程的"大脑"——做所有业务决策和状态管理。

## 核心模块

| 模块 | 路径 | 说明 |
|------|------|------|
| Controller | `controller/` | HTTP 入口（AccountAdjustController、CustomerAccountAdjustController 等） |
| BizFlow | `bizflow/accountadjust/` | 线下预约还款调账流程链（ApplyProcess → CheckProcess → ResultProcess） |
| Service | `service/accountadjust/` | 核心业务逻辑（AccountAdjustService 3200+ 行） |
| Service V1 | `service/accountadjust/AccountAdjustV1Service.java` | V1 试算桥接层，TNQ 数据 → feecalculator 参数组装 |
| Repository | `service/accountadjust/*Repository.java` | 数据访问（工单、交易日志） |
| Integration | `integration/` | 外部服务代理（TNQ、feecalculator、BPM、资金配置中心等） |

## 关键外部依赖

| 系统 | 代理类 | 用途 |
|------|--------|------|
| TNQ | `TnqBillClientProxy` | 账单查询（订单、分期、BNP 未还金额/已调金额） |
| feecalculator | `AdjustOrderFeignClientProxy` | 调账试算计算 |
| Flowplus(BPM) | `flowplusRpcService` | BPM 审批流发起 |
| 资金配置中心 | `accountAdjustService.filterCapitalRuleByCustomer()` | 查银行/资产包禁调规则 |
| 贷后系统 | `reductionProx` | 获取减免前置数据（调整范围、推荐比例） |
| 人员系统 | `innerssoVoFeignClientProxy` | 查操作人部门 |

## 调账三种入口

| 入口 | Controller | 场景 |
|------|-----------|------|
| 订单维度 | `AccountAdjustController` | 单订单调账（大部分已废弃，转向 V1） |
| 客户维度 | `CustomerAccountAdjustController` | UID 下多订单调账（客服/Ares/RD 调用） |
| 线下预约还款 | `OfflineRepayReserveController` + BizFlow | 预约还款伴随调账 |

## 数据库表

- `account_adjust_work_order` — 调账工单（状态、金额、BPM 实例 ID、操作人、逾期天数）
- `account_adjust_trans_log` — 调账交易日志（每期每成分方向、调整前后金额）
- 工单状态流转：`APPROVING → SUCCESS / FAILED / REJECTED / EXCEPTION`

## 调账规则体系

### 规则匹配条件
- 操作人部门编码
- 客户最大逾期天数
- 调账原因组编码

### 规则内容
按逾期阶段分组的成分百分比规则：
```json
{
  "exceedStatus": "M1",
  "rules": [
    { "component": "LATE_FEE", "percent": 100 },
    { "component": "INTEREST", "percent": 100 },
    { "component": "FEE", "percent": 80 }
  ]
}
```

### 资金方规则（额外限制）
- `accountingoperatioin_not_allow_adjust_banks` — 禁调银行列表
- `accountingoperatioin_not_fee_allow_adjust_banks` — 禁调手续费银行（如 NOAH）
- `accountingoperatioin_not_fee_allow_adjust_before_compensate_banks` — 代偿前禁调手续费银行

## TNQ BNP 与 feecalculator ComponentsEnum 映射

| TNQ BnpTypeEnum | feecalculator ComponentsEnum | 说明 |
|-----------------|------------------------------|------|
| `INTEREST` | `FEE` | ⚠️ 名字不同：TNQ 叫"利息"，feecalculator 叫"手续费" |
| `PENALTY` | `INTEREST` | ⚠️ 名字不同：TNQ 叫"罚金"，feecalculator 叫"罚息" |
| `LATE_FEE` | `LATE_FEE` | 一致：滞纳金/违约金 |
| `GUARANTEE_FEE` | `WARRANTY_FEE` | 保费/担保费 |
| `ADV_SETTLE_FEE` | `EARLY_SETTLE_FEE` | 提前结清手续费 |
| `AMC_FEE` | `AMC_FEE` | 资产管理咨询费 |
| `PRINCIPAL` | `PRINCIPAL` | 本金 |

### SubBNP 子成分（仅 GUARANTEE_FEE）
- `GUARANTEE_FEE_IN` — 切点内保费
- `GUARANTEE_FEE_OUT` — 切点外保费

## 最高可减金额计算

```
对每个分期每个成分：
  componentMax = ceil(unpaidAmt × rulePercent / 100)

订单最高可减 = Σ 所有分期所有成分 componentMax

最终实际最高可减 = min(订单最高可减, 贷后调整范围金额, 经办剩余额度) × 推荐比例
```

## 配置开关

| 配置键 | 用途 |
|--------|------|
| `accountingoperatioin_account_adjust_config` | 调账工单配置 |
| `accountingoperatioin_not_allow_adjust_banks` | 禁调银行 |
| `accountingoperatioin_not_fee_allow_adjust_banks` | 禁调手续费银行 |
| `accountingoperatioin_not_fee_allow_adjust_before_compensate_banks` | 代偿前禁调手续费银行 |
| `check_adjust_amount_config` | 金额校验灰度开关 |
| `ao_free_repay_adjust_white_list` | 灵活还款调账白名单 |
| `rebate_adjust_white_list` | 调账返现白名单 |
