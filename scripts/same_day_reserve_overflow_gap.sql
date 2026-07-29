-- ============================================================
-- 同天放款 + 预约还款溢缴款缺口日报 SQL
-- 用途：查询当日放款且当日预约还款、存在溢缴款缺口的记录
-- 数据源：Dataphin (ods_loan)
-- ============================================================

WITH reserve_info AS (
    SELECT
        uid,
        name,
        reserve_no,
        reserve_channel,
        reserve_date,
        reserve_status,
        amount,
        repay_amount,
        created_id,
        operator
    FROM ods_loan.dsloancore_accountingoperation_offline_repay_reserve_info
    WHERE substr(reserve_date, 1, 10) >= '2025-01-01'
      AND reserve_channel IN ('OP', 'ONLINE_ROBOT')
      AND reserve_status IN ('INVALID', 'SYNC')
),

reserve_detail AS (
    SELECT
        reserve_no,
        bill_no,
        SUM(repay_amount) AS re_amount
    FROM ods_loan.dsloancore_accountingoperation_offline_repay_reserve_detail
    GROUP BY reserve_no, bill_no
),

reserve_process AS (
    SELECT
        reserve_no,
        created_id,
        path_label
    FROM ods_loan.accountingoperation_offline_repay_reserve_process
    WHERE created_id = 'system'
       OR path_label LIKE '%客户%'
    GROUP BY reserve_no, created_id, path_label
),

customer_reserve_info AS (
    SELECT
        ri.uid,
        ri.name,
        ri.reserve_no,
        ri.reserve_channel,
        ri.reserve_date,
        ri.reserve_status,
        ri.amount,
        ri.repay_amount,
        ri.created_id,
        ri.operator,
        rd.bill_no,
        rd.re_amount,
        rp.path_label
    FROM reserve_info ri
    INNER JOIN reserve_detail rd
        ON ri.reserve_no = rd.reserve_no
    INNER JOIN reserve_process rp
        ON ri.reserve_no = rp.reserve_no
),

loan_info AS (
    SELECT
        bill_no,
        withdraw_date,
        withdraw_amt
    FROM ods_loan.dsloankernel_loancore_cls_loan
    WHERE loan_status NOT IN ('S')
),

customer_same_day_reserve AS (
    SELECT
        cri.uid,
        cri.name,
        cri.reserve_no,
        cri.reserve_channel,
        cri.reserve_date,
        cri.reserve_status,
        cri.amount,
        cri.repay_amount,
        cri.created_id,
        cri.operator,
        cri.bill_no,
        cri.re_amount,
        cri.path_label,
        li.withdraw_date,
        li.withdraw_amt
    FROM customer_reserve_info cri
    INNER JOIN loan_info li
        ON cri.bill_no = li.bill_no
       AND substr(cri.reserve_date, 1, 10) = substr(li.withdraw_date, 1, 10)
       AND cri.re_amount >= li.withdraw_amt
),

overflow_payment AS (
    SELECT
        uid,
        repay_uid,
        channel,
        over_flow_amount,
        trans_amount,
        bank_serial,
        trans_date
    FROM ods_loan.accountingoperation_over_flow_payment
    WHERE channel IN (
            'SHUHE_CMB_0524',
            'SHUHE_CMB_0771',
            'SHUHE_CMB_0217',
            'SHUHE_CMB_0109'
          )
      AND over_flow_amount > 0
),

matched_overflow_detail AS (
    SELECT
        csr.reserve_no,
        csr.bill_no,
        op.over_flow_amount,
        op.trans_amount,
        op.bank_serial,
        op.trans_date
    FROM customer_same_day_reserve csr
    INNER JOIN overflow_payment op
        ON csr.uid = op.uid
       AND substr(op.trans_date, 1, 10) <= substr(csr.withdraw_date, 1, 10)

    UNION ALL

    SELECT
        csr.reserve_no,
        csr.bill_no,
        op.over_flow_amount,
        op.trans_amount,
        op.bank_serial,
        op.trans_date
    FROM customer_same_day_reserve csr
    INNER JOIN overflow_payment op
        ON csr.uid = op.repay_uid
       AND substr(op.trans_date, 1, 10) <= substr(csr.withdraw_date, 1, 10)
       AND (op.uid IS NULL OR op.uid <> csr.uid)
),

matched_overflow AS (
    SELECT
        reserve_no,
        bill_no,
        SUM(over_flow_amount) AS total_over_flow_amount,
        SUM(trans_amount)  AS total_trans_amount,
        GROUP_CONCAT(bank_serial SEPARATOR ',') AS bank_serial_list,
        GROUP_CONCAT(trans_date  SEPARATOR ',') AS trans_date_list
    FROM matched_overflow_detail
    GROUP BY reserve_no, bill_no
)

SELECT
    CASE
        WHEN csr.reserve_channel = 'OP'           THEN '预约后台'
        WHEN csr.reserve_channel = 'ONLINE_ROBOT' THEN '客服机器人'
        ELSE csr.reserve_channel
    END                AS 预约渠道,
    csr.reserve_no     AS 预约单号,
    csr.reserve_date   AS 预约时间,
    csr.reserve_status AS 预约状态,
    csr.uid            AS 入账人UID,
    csr.name           AS 入账人姓名,
    csr.repay_amount / 100  AS `还款金额(元)`,
    csr.bill_no        AS 预约订单号,
    csr.re_amount  / 100  AS 订单号还款金额,
    csr.withdraw_date  AS 放款日期,
    ROUND(csr.withdraw_amt / 100, 2) AS 放款本金,
    mo.bank_serial_list      AS 转账流水号,
    mo.trans_date_list       AS 转账日期,
    mo.total_trans_amount    / 100 AS 转账金额,
    mo.total_over_flow_amount / 100 AS 溢缴款金额,
    csr.operator       AS 操作人,
    csr.created_id     AS 创建人ID,
    csr.path_label     AS 创建人部门
FROM customer_same_day_reserve csr
INNER JOIN matched_overflow mo
    ON csr.reserve_no = mo.reserve_no
   AND csr.bill_no   = mo.bill_no
WHERE mo.total_over_flow_amount < csr.repay_amount
  AND substr(csr.reserve_date, 1, 10) = CURDATE()
