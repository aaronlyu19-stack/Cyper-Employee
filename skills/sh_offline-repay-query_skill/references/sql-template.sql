-- 还款记录查询 SQL 模板（全量）
-- 变量:
--   {order_list} : 订单号列表，如 'CH202509031382758','CH202605191032900'
--   {fund_filter}: 资方过滤，如 "AND t1.bank IN ('ZCTRUST')"，不限制时为空

SELECT
    t1.stage_order_no                                 AS 订单号,
    t1.stage_plan_no                                  AS 分期号,
    t1.deduct_serial                                  AS 扣款单号,
    t1.deduct_channel                                 AS 扣款渠道,
    t1.deduct_info                                    AS 扣款信息,
    t1.rsv2                                           AS rsv2,
    t1.rsv3                                           AS rsv3,
    t1.trade_at                                       AS 交易时间,
    t2.merch_id                                       AS 三方商户号,
    t2.merch_serial                                   AS 三方支付流水号,
    t2.merch_date                                     AS 交易日期,
    t2.amount / 100                                   AS 商户号扣款金额,
    SUM(CASE WHEN t1.balance_component = 'PRINCIPAL' THEN t1.amount ELSE 0 END) / 100   AS 还款本金金额,
    SUM(CASE WHEN t1.balance_component = 'FEE' THEN t1.amount ELSE 0 END) / 100         AS 还款利息金额,
    SUM(CASE WHEN t1.balance_component = 'INTEREST' THEN t1.amount ELSE 0 END) / 100    AS 还款罚息金额,
    SUM(CASE WHEN t1.balance_component = 'WARRANTY_FEE' THEN t1.amount ELSE 0 END) / 100     AS 还款担保费金额,
    SUM(CASE WHEN t1.balance_component = 'WARRANTY_FEE_IN' THEN t1.amount ELSE 0 END) / 100  AS 还款保1金额,
    SUM(CASE WHEN t1.balance_component = 'WARRANTY_FEE_OUT' THEN t1.amount ELSE 0 END) / 100 AS 还款保2金额,
    SUM(CASE WHEN t1.balance_component = 'LATE_FEE' THEN t1.amount ELSE 0 END) / 100              AS 还款滞纳金金额,
    SUM(CASE WHEN t1.balance_component = 'EARLY_PAY_OFF_FEE' THEN t1.amount ELSE 0 END) / 100     AS 还款提前结清手续费金额,
    SUM(CASE WHEN t1.balance_component = 'AMC_FEE' THEN t1.amount ELSE 0 END) / 100               AS 还款AMC费金额,
    SUM(t1.amount) / 100                               AS 入账总金额,
    t2.bank_name                                       AS 还款银行名称,
    t2.card_no_sha256                                  AS 加密后银行卡卡号
FROM
    ods_pdw_loan.ods_pdw_loan_dsaccountingcoreali_accounting_accounting_trade_di t1
LEFT JOIN
    ods_pdw_loan.ods_pdw_loan_dspaymentali_payment_trans_log_df t2
    ON t1.deduct_serial = t2.biz_serial
    AND t2.ds = '${bizdate}'
    AND t2.result IN ('SUCCESS')
WHERE
    t1.ds >= '20210101'
    AND t1.balance_component NOT IN ('AMOUNT')
    AND t1.trade_code IN ('9010')
    {fund_filter}
    AND t1.stage_order_no IN ({order_list})
GROUP BY
    t1.stage_order_no,
    t1.stage_plan_no,
    t1.deduct_serial,
    t1.deduct_channel,
    t1.deduct_info,
    t1.rsv2,
    t1.rsv3,
    t1.trade_at,
    t2.merch_id,
    t2.merch_serial,
    t2.merch_date,
    t2.amount,
    t2.bank_name,
    t2.card_no_sha256
