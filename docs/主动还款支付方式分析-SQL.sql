-- ============================================================
-- 生产环境 SQL: 每日主动还款成功金额 - 按支付方式拆分
-- 适用数据库: repayengine (Dataphin ODS 层或直连)
-- ============================================================

-- 查询1: 每日主动还款成功汇总
SELECT 
  DATE(create_at) as settle_date,
  COUNT(1) as repay_cnt,
  ROUND(SUM(repay_success_amount) / 100, 2) as total_amt_yuan
FROM repay_apply 
WHERE repay_way = 'MANUAL_REPAY' 
  AND repay_status IN ('SUCCESS', 'PART_SUCCESS')
  AND create_at >= '2026-05-01' 
  AND create_at < '2026-05-22'
GROUP BY DATE(create_at)
ORDER BY settle_date;


-- 查询2: 每日主动还款成功 - 按支付方式拆分（含占比）
SELECT 
  settle_date,
  SUM(CASE WHEN pay_channel='支付宝' THEN amt_yuan ELSE 0 END) as alipay_amt,
  CONCAT(ROUND(SUM(CASE WHEN pay_channel='支付宝' THEN amt_yuan ELSE 0 END) / SUM(amt_yuan) * 100, 1), '%') as alipay_pct,
  SUM(CASE WHEN pay_channel='银行卡' THEN amt_yuan ELSE 0 END) as card_amt,
  CONCAT(ROUND(SUM(CASE WHEN pay_channel='银行卡' THEN amt_yuan ELSE 0 END) / SUM(amt_yuan) * 100, 1), '%') as card_pct,
  SUM(CASE WHEN pay_channel='微信' THEN amt_yuan ELSE 0 END) as wechat_amt,
  CONCAT(ROUND(SUM(CASE WHEN pay_channel='微信' THEN amt_yuan ELSE 0 END) / SUM(amt_yuan) * 100, 1), '%') as wechat_pct,
  SUM(CASE WHEN pay_channel='其他' THEN amt_yuan ELSE 0 END) as other_amt,
  ROUND(SUM(amt_yuan), 2) as daily_total
FROM (
  SELECT 
    DATE(a.create_at) as settle_date,
    CASE 
      WHEN p.pay_type IN ('ALIPAY_SDK', 'ALIPAY_API') THEN '支付宝'
      WHEN p.pay_type = 'DEBIT_CARD' THEN '银行卡'
      WHEN p.pay_type = 'WECHAT_PAY' THEN '微信'
      ELSE '其他'
    END as pay_channel,
    SUM(p.pay_amount) / 100 as amt_yuan
  FROM repay_apply a
  JOIN repay_apply_pay_item p ON a.repay_apply_no = p.repay_apply_no
  WHERE a.repay_way = 'MANUAL_REPAY' 
    AND a.repay_status IN ('SUCCESS', 'PART_SUCCESS')
    AND a.create_at >= '2026-05-01' 
    AND a.create_at < '2026-05-22'
  GROUP BY DATE(a.create_at), pay_channel
) t
GROUP BY settle_date
ORDER BY settle_date;


-- ============================================================
-- Dataphin 数仓层 SQL（cdmx_fct_repay_apply_df 表，映射为中文字段）
-- 注意：cdmx 表只有 repay_apply 数据，不含 pay_item
-- 需要 JOIN ODS 层的 pay_item 表
-- ============================================================

-- Dataphin 版本需要两层 JOIN:
-- repay_apply_df (还款主表, 中文映射) + ODS pay_item (支付明细, 原始编码)
