# 兜底扣策略输出 PAYMENT — 归因改造方案

> 基于策略 `JC-202405140002` v75 与 SQL `pdm_acctops_doudi_deduction_reason_detail_df` 对照分析。
> 目标：让 SQL 归因覆盖策略所有输出 `deductChannel=PAYMENT` 的场景，避免遗漏和归类模糊。

---

## 一、策略输出 PAYMENT 全场景 vs SQL 覆盖现状

### 完整清单（策略侧 16 个场景 × SQL 侧覆盖）

| # | 策略路径 | 策略 message | 触发条件 | SQL 当前归属 | 问题 |
|---|---------|-------------|---------|-------------|------|
| P1 | WECHAT_PAY → 微信扣款渠道 | 微信还款 | payType=WECHAT_PAY | **丢失** | pay_channel 枚举全死码 |
| P2 | ALIPAY_SDK/API → 支付宝扣款 | 支付宝还款 | payType=ALIPAY_SDK/API | ✅ 支付宝还款 | 正常 |
| P3 | 线下系列 → 线下扣款渠道 | — | payType=AO_OFFLINE_PAY 等 | ✅ 对公线下还款 | 正常 |
| P4 | 兜底扣-对资结清 | 对资已结清 | isAssetPayOff=true | 兜底扣未分类原因 | **合并漏标** |
| P5 | 兜底扣-非全额还款 | 部分还款 | isAllAmountRepay=false | ✅ 部分还款 | 正常 |
| P6 | 兜底扣-逾期超宽限期 | 逾期天数超过宽限期 | isOverdaytime=true | ✅ 未达到切扣天数 | 名称待优化 |
| P7 | 兜底扣-黑暗期还款 | 黑暗期还款 | isInDarkTime=true | ✅ 黑暗期 | 正常 |
| P8 | 兜底扣-对客调减 | 对客有调减 | isDownByPlan=true | ✅ 账务调整 | 正常 |
| P9 | 兜底扣-人工扣款 | 人工扣款 | repayWay=MANUAL_DEDUCT | ✅ 人工扣款 | 正常 |
| P10 | 兜底扣-订单数≥50 | 包含订单数≥50 | includeOrderNum≥50 | 兜底扣未分类原因 | **合并漏标** |
| P11 | 兜底扣-项目已结束 | 项目已结束 | projectEnd=true | 兜底扣未分类原因 | **合并漏标** |
| P12 | 兜底扣-含溢缴款优惠券 | 含溢缴款优惠券等 | isIncludeOverPay=true | 兜底扣未分类原因 | **合并漏标** |
| P13 | 兜底扣-扣款标识PAYMENT | 扣款标识为兜底扣 | deductFlag=PAYMENT | 兜底扣未分类原因 | **合并漏标** |
| P14 | 兜底扣-HOLD | 订单标识为HOLD | fundTag=HOLD | 兜底扣未分类原因 | **合并漏标** |
| P15 | 兜底扣-卡未签约 | 扣款卡未与资金方签约 | cardFund=true | 兜底扣未分类原因 | **合并漏标** |
| P16 | 代收转代付 | 代收转代付 | deductWay=PAYMENT | **丢失** | t3 WHERE 被排除 |
| P17 | 打包还款(WECHAT) | 微信打包还款 | isPackRepay+WECHAT_PAY | **丢失** | 同 P1 |
| P18 | 打包还款(ALIPAY) | 支付宝打包还款 | isPackRepay+ALIPAY | ✅ 支付宝还款（归入 P2） | 可接受 |
| P19 | 甜橙金融 | 代收转代付 | assetId=甜橙 + 非通用流程 | ⚠️ 取决于 INPUT.deductWay | 不确定 |

**汇总**：
- ✅ 正常归因：P2, P3, P5, P7, P8, P9（6 个）
- ❌ 完全丢失：P1, P16, P17（3 个）
- ⚠️ 合并漏标（打平为"兜底扣未分类原因"）：P4, P10, P11, P12, P13, P14, P15（7 个，但实际上是同一个 t5 补丁标签兜住了）

---

## 二、SQL 改动方案

### CASE WHEN 优先级总览

```
优先级从高到低：
  ① isAssetPayOff                      → 对资结清后还款    （最高优先）
  ② payType/pay_channel 入口层          → 微信/支付宝/线下
  ③ biz_serial IS NULL                 → 未关联策略交易
  ④ principalRepayChannel=PAYMENT + 阻塞条件（按策略出口顺序：isAllAmountRepay→isOverdue→isInDarkTime→repayWay→isDownByPlan→includeOrderNum→isProjectEnd→isIncludeOverPay→deductFlag→fundTag→cardFund）
  ⑤ principalRepayChannel=PAYMENT + 路由层 → 资方指定代收转代付
  ⑥ 以上全部未命中                     → reason=NULL（t5 补丁兜底）
```

> ① 放在最高优先级的理由：即使策略中 isAssetPayOff 和 payType 源自互斥的分支不会同时出现，但从归因语义上"资方账单已清零"是比任何通道或阻塞条件更根本的原因。表达业务判断。

---

### 改动点 1：t3/d 子查询 — 新增 JSON 字段提取

在策略日志 LEFT JOIN（子查询 d）的 SELECT 中新增以下字段：

```sql
-- 现有字段（保留）
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isInDarkTime')       AS isInDarkTime
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isOverdueLimitTime')  AS isOverdueLimitTime
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isAllAmountRepay')    AS isAllAmountRepay
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.repayWay')            AS repayWay
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INNER.isOverdaytime')       AS isOverdueLimitDays
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isDownByPlanComponents')    AS isDownByPlanComponents
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isDownByPlanAllComponents') AS isDownByPlanAllComponents
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.orderNo')             AS orderNo

-- ===== 新增字段 =====
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isAssetPayOff')       AS isAssetPayOff
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.includeOrderNum')     AS includeOrderNum
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.projectEnd')          AS isProjectEnd
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.isIncludeOverPay')    AS isIncludeOverPay
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.deductFlag')          AS deductFlag
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.fundTag')             AS fundTag
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INNER.cardFund')            AS isCardFund
, get_json_object(SUBSTR(documents, 2, LENGTH(documents) - 2), '$.INPUT.payType')             AS payType
```

> ⚠️ 同时需要在 t3/t4/t5/t6 各级 SELECT 中逐级透传这 8 个新字段。

---

### 改动点 2：t3 WHERE — 扩大 assetRepayChannel 枚举，纳入 deductWay=PAYMENT

```sql
-- 原：
and assetRepayChannel in ('DOCKING','BOTH_SIDE_DEDUCT','DOCKING_SPLIT_ACCOUNT')

-- 改为：
and assetRepayChannel in ('DOCKING','BOTH_SIDE_DEDUCT','DOCKING_SPLIT_ACCOUNT','PAYMENT','THREE_SPLIT_ACCOUNT','FOUR_SPLIT_ACCOUNT')
```

**说明**：
- `'PAYMENT'` — 让 input.deductWay=PAYMENT（代收转代付）进入统计范围（P16）
- `'THREE_SPLIT_ACCOUNT'` / `'FOUR_SPLIT_ACCOUNT'` — 三方/四方分账也在策略中有对应分支，之前遗漏一并修正

---

### 改动点 3：t3 WHERE — 清理 WeChat 死码

```sql
-- 删除永不匹配的 WeChat 枚举：
-- 'WEIXINPAY', 'WeChatPay_1495024112', 'WECHATPAY', 'WeChat', 'WeChatPay', 'WeChatPay_1502046901'

-- 保留确实存在的：
pay_channel in ('ALIPAY','OFFLINE_REPAY')
```

**微信还款的替代识别方式**（择一）：
- **方案 A**（推荐）：用新增字段 `payType='WECHAT_PAY'` 在 t4 CASE WHEN 中识别
- **方案 B**：策略输出 `OUTPUT.message='微信还款'` 作为识别依据，需额外提取该字段

> 本文档采用方案 A，与策略入口路由逻辑一致。

---

### 改动点 4：t4 CASE WHEN — 补全 7 个阻塞条件 + 优化名称

> **优先级说明**：对资结清后还款（P4）放在最高优先级。虽然策略层面 DEBIT_CARD 和支付宝/微信/线下走的是互斥分支永远不会同时出现，但从归因语义上，"对资已结清"是最根本原因——资方侧账单已经清零，其他一切都不重要。最高优先级体现这个业务判断。

```sql
-- ====== 替换原有 CASE WHEN ======
, case
    -- === 一、最高优先级：对资结清（阻塞#1，高于任何其他分类） ===
    when isAssetPayOff = 'true'                                   then '对资结清后还款'          -- [新增 P4，最高优先]

    -- === 二、线上用户主动还款（通过 payType 识别，替代死码 pay_channel） ===
    when payType = 'WECHAT_PAY'                                    then '微信还款'
    when pay_channel in ('ALIPAY')                                  then '支付宝还款'
    when pay_channel in ('OFFLINE_REPAY')                           then '对公线下还款'

    -- === 三、策略关联失败 ===
    when biz_serial is null                                         then '未关联策略交易'

    -- === 四、阻塞条件分类（principalRepayChannel=PAYMENT 说明命中了某个阻塞条件） ===
    when principalRepayChannel='PAYMENT' and isAllAmountRepay='false'
                                                                    then '部分还款'                -- [P5 保留]
    when principalRepayChannel='PAYMENT' and isOverdueLimitDays='true'
                                                                    then '超宽限期还款'             -- [P6 名称优化]
    when principalRepayChannel='PAYMENT' and isInDarkTime='true'
                                                                    then '黑暗期'                  -- [P7 保留]
    when principalRepayChannel='PAYMENT' and repayWay='MANUAL_DEDUCT'
                                                                    then '人工扣款'                -- [P9 保留]
    when principalRepayChannel='PAYMENT'
     and (isDownByPlanComponents='true' or isDownByPlanAllComponents='true')
                                                                    then '账务调整'                -- [P8 保留]
    when principalRepayChannel='PAYMENT' and CAST(includeOrderNum AS INT) >= 50
                                                                    then '打包还款'                -- [新增 P10]
    when principalRepayChannel='PAYMENT' and isProjectEnd='true'
                                                                    then '项目已结束'              -- [新增 P11]
    when principalRepayChannel='PAYMENT' and isIncludeOverPay='true'
                                                                    then '包含溢缴款优惠券'         -- [新增 P12]
    when principalRepayChannel='PAYMENT' and deductFlag='PAYMENT'
                                                                    then '扣款标识为Payment'       -- [新增 P13]
    when principalRepayChannel='PAYMENT' and fundTag='HOLD'
                                                                    then 'HOLD单中还款'            -- [新增 P14]
    when principalRepayChannel='PAYMENT' and isCardFund='true'
                                                                    then '扣款卡未与资金方签约'      -- [新增 P15]

    -- === 五、路由层：deductWay=PAYMENT（阻塞全过，策略主动选数禾通道） ===
    when principalRepayChannel='PAYMENT'
     and assetRepayChannel in ('PAYMENT','THREE_SPLIT_ACCOUNT','FOUR_SPLIT_ACCOUNT')
                                                                    then '资方指定代收转代付'       -- [新增 P16，名称优化]

  end as reason
```

**关键变化**：
1. **最高优先级 — 对资结清后还款（P4）**：放在 CASE WHEN 第一行，不依赖 `principalRepayChannel='PAYMENT'`，直接用 `isAssetPayOff='true'` 识别。语义上"资方已结清"是比通道选择和阻塞条件更根本的原因，优先级最高。
2. **微信识别修复**：`pay_channel in (6个WeChat死码)` → `payType = 'WECHAT_PAY'`
3. **新增 7 个阻塞条件**：P4/P10/P11/P12/P13/P14/P15，从"兜底扣未分类原因"拆出独立标签
4. **7 处名称优化**：超宽限期还款、打包还款、扣款标识为Payment、HOLD单中还款、扣款卡未与资金方签约、资方指定代收转代付
5. **阻塞条件内部优先级**：二至五层顺序与策略 `node_sdtwwgmw` 独占规则一致（P5→P6→P7→P9→P8→P10→P11→P12→P13→P14→P15）

---

### 改动点 5：建表 DDL — 新增 8 个字段

```sql
ALTER TABLE ${pdm_acctops}.pdm_acctops_doudi_deduction_reason_detail_df
    ADD COLUMNS (
      isAssetPayOff STRING COMMENT '是否对资结清'
    , includeOrderNum STRING COMMENT '包含订单数量'
    , isProjectEnd STRING COMMENT '项目是否已结束'
    , isIncludeOverPay STRING COMMENT '是否包含溢缴款及优惠券支付方式'
    , deductFlag STRING COMMENT '扣款标识'
    , fundTag STRING COMMENT '订单HOLD标识'
    , isCardFund STRING COMMENT '扣款卡是否未与资金方签约'
    , payType STRING COMMENT '支付方式'
    );
```

> ⚠️ 若该表已无在建任务锁定，建议直接重建 CREATE TABLE。若已上线运行，需用 ALTER TABLE ADD COLUMNS。

---

### 改动点 6：t5 reason1 补丁 — 保留但作用域缩小

```sql
-- 原补丁（保留，但仅剩极少数未分类场景才会走到这里）
, case when principalRepayChannel='PAYMENT'
        and assetRepayChannel in ('DOCKING','BOTH_SIDE_DEDUCT','DOCKING_SPLIT_ACCOUNT')
        and reason is null
       then '兜底扣未分类原因'
       else reason
  end as reason1
```

改造后，该补丁仅覆盖"阻塞条件字段在 JSON 中全部为 null 或异常"的极端情况，不再承担 7 个阻塞条件的兜底角色。

---

## 三、名称变更对照

| 变更前 SQL reason_final | 变更后 SQL reason_final | 对应策略 message |
|------------------------|------------------------|-----------------|
| （缺失） | 微信还款 | 微信还款 |
| （缺失） | 资方指定代收转代付 | 代收转代付 |
| （兜底扣未分类原因） | 对资结清后还款 | 对资已结清 |
| （兜底扣未分类原因） | 打包还款 | 包含订单数≥50 |
| （兜底扣未分类原因） | 项目已结束 | 项目已结束 |
| （兜底扣未分类原因） | 包含溢缴款优惠券 | 含溢缴款优惠券等 |
| （兜底扣未分类原因） | 扣款标识为Payment | 扣款标识为兜底扣 |
| （兜底扣未分类原因） | HOLD单中还款 | 订单标识为HOLD |
| （兜底扣未分类原因） | 扣款卡未与资金方签约 | 扣款卡未与资金方签约 |
| 未达到切扣天数 | **超宽限期还款** | 逾期天数超过宽限期 |

---

### 改动点 7：t6/t5 — 资方扣款失败原因统一前缀

所有涉及 DOCKING 扣款失败记录归因的 `reason_final`，统一加前缀 `资方扣款失败返回：`，便于下游一眼区分"策略阻塞导致平台代扣"和"资方侧尝试扣款但失败"两类场景。

**范围**：`rep_mod='OFFLINE' AND principalRepayChannel<>'PAYMENT' AND repayment_bill_no_1 IS NOT NULL`

#### 方案 A：在 reason_final 上拼接（推荐）

在 t6 最终 SELECT 中修改对应分支：

```sql
-- 原逻辑（情况 ⑧）：
when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
 and repayment_bill_no_1 is not null
   then reason_total

-- 改为：
when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
 and repayment_bill_no_1 is not null
   then CONCAT('资方扣款失败返回：', COALESCE(reason_total, ''))
```

INSERT 语句最后的"待分类"修正也同步加前缀：

```sql
-- 原：
case when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
      and reason_final is null and reason_detail is not null
     then '待分类'
     else reason_final
end as reason_final

-- 改为：
case when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
      and reason_final is null and reason_detail is not null
     then '资方扣款失败返回：待分类'
     else reason_final
end as reason_final
```

#### 方案 B：在 reason_detail 上拼接（备选）

如果更倾向于保持 `reason_final` 纯粹用于分组统计，可以把前缀放在 `reason_detail` 里：

```sql
-- t6 中 reason_detail 赋值改为：
case when rep_mod='OFFLINE' and principalRepayChannel<>'PAYMENT'
      and repayment_bill_no_1 is not null
     then CONCAT('资方扣款失败返回：', message1)
     else null
end as reason_detail
```

> **推荐方案 A**，因为 `reason_final` 是下游报表直接使用的归因字段，前缀放在这里最直观。

---

## 四、改动影响评估

| 维度 | 说明 |
|------|------|
| **历史数据兼容** | 需回刷，新增字段对应历史分区取值为 NULL |
| **UNION ALL 历史分区** | INSERT 中 UNION ALL `ds='20260531'` 需同步加字段（用 NULL 填充） |
| **下游依赖** | 若下游报表按 `reason_final` 分组，名称变更需同步通知 |
| **建表字段顺序** | 新增字段建议加在现有 `reason_detail` 字段前，避免 UNION ALL 字段错位 |
| **微信还款数据量** | 改造后会有一批微信还款记录首次进入表，整体行数会多一截，提前知会下游 |

---

## 五、未覆盖项（已知限制）

| 场景 | 原因 | 备注 |
|------|------|------|
| ONLINE 模式 reason_final 全为 NULL | 原始 SQL 设计 ONLINE=null | **不需要改造**。ONLINE 是用户主动还款，不需要分析兜底扣原因 |
| 打包还款（多订单 isPackRepay=true） | 目前未区分单/多订单 | 可在 t4 中新增 `isPackRepay` 字段区分 |
| 甜橙金融 | 无条件输出 PAYMENT，当前 SQL 不确定 | 确认 asset/order 特征后补入 CASE WHEN |
