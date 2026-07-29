-- =======================================================
-- 兜底扣资方扣款失败 - 原始原因查询
-- 用途: 看 DOCKING 通道扣款失败的所有原始报错 message
-- =======================================================

-- ① 按天聚合: 每天每种失败原因的条数
SELECT ds
     , message
     , COUNT(1) AS cnt
FROM ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
WHERE ds >= '20260601'
  AND pay_channel = 'DOCKING'
  AND deduct_status = 'RECORD_FAILED'
  AND message IS NOT NULL
  AND message != ''
GROUP BY ds, message
ORDER BY ds DESC, cnt DESC
LIMIT 1000;


-- ② 去重枚举: 都有哪些失败 message（近一个月）
SELECT message
     , COUNT(1) AS cnt
FROM ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
WHERE ds = '20260624'   -- 取最新一天
  AND pay_channel = 'DOCKING'
  AND deduct_status = 'RECORD_FAILED'
  AND message IS NOT NULL
  AND message != ''
GROUP BY message
ORDER BY cnt DESC
LIMIT 300;


-- ③ 对比: 哪些 message 没被模板匹配命中
-- （即 t5 CASE WHEN 没分类到，透传原始 message 的）
SELECT message, COUNT(1) AS cnt
FROM ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
WHERE ds = '20260624'
  AND pay_channel = 'DOCKING'
  AND deduct_status = 'RECORD_FAILED'
  AND message IS NOT NULL
  AND message != ''
  -- 以下排除已被 SQL CASE WHEN 匹配的
  AND message NOT LIKE '%不存在可同步的签约协议%'
  AND message NOT LIKE '%不是默认还款卡%'
  AND message NOT LIKE '%不是放款卡%'
  AND message NOT LIKE '%建议使用卡%'
  AND message NOT LIKE '%建议使用放款卡%'
  AND message NOT LIKE '%非银行默认还款卡%'
  AND message NOT LIKE '%未做过协议支付%'
  AND message NOT LIKE '%【ordrno】%'
  AND message NOT LIKE '%签约类型不能为空%'
GROUP BY message
ORDER BY cnt DESC
LIMIT 300;


-- ④ 看映射表的覆盖率
-- 哪些 message 在映射表中找不到 reason_total
WITH raw_msgs AS (
    SELECT message, COUNT(1) AS cnt
    FROM ods_pdw_loan.ods_pdw_loan_dsrepayali_repayengine_deduct_bill_df
    WHERE ds = '20260624'
      AND pay_channel = 'DOCKING'
      AND deduct_status = 'RECORD_FAILED'
      AND message IS NOT NULL
      AND message != ''
    GROUP BY message
)
SELECT r.message
     , r.cnt
     , m.reason_total
FROM raw_msgs r
LEFT JOIN pdm_acctops.pdm_acctops_up_doudi_deduct_failed_reason_mapping_df m
    ON r.message = m.reason_detail
ORDER BY r.cnt DESC
LIMIT 300;


-- ⑤ 映射表已有分类
SELECT reason_total
     , reason_detail
FROM pdm_acctops.pdm_acctops_up_doudi_deduct_failed_reason_mapping_df
ORDER BY reason_total, reason_detail;
