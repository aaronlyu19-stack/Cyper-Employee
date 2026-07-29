# SQL查询模板库

> **知识库版本**: v1.0
> **适用场景**: 信贷数据分析常用查询
> **最后更新**: 2026-01-17

---

## 一、用户分析查询

### 1.1 新增注册用户统计

**业务场景**: 统计每日新增注册用户数

```sql
-- 每日新增注册用户数
SELECT
    registry_dt AS 日期,
    COUNT(DISTINCT uid) AS 新增注册用户数
FROM ods_pdw_loan.cdmx_fct_register_record_df
WHERE ds = '${bizdate}'
    AND registry_dt BETWEEN '2023-12-01' AND '2023-12-31'
GROUP BY registry_dt
ORDER BY registry_dt;
```

**扩展查询**: 按渠道统计

```sql
-- 按渠道统计每日新增注册用户
SELECT
    a.ds AS 日期,
    b.media_name AS 渠道名称,
    COUNT(DISTINCT a.uid) AS 新增注册用户数
FROM ods_pdw_loan.cdmx_fct_register_record_df a
LEFT JOIN ods_pdw_loan.cdmx_dim_media_df b
    ON a.media_code = b.media_code
    AND b.ds = '${bizdate}'
WHERE a.ds = '${bizdate}'
GROUP BY a.ds, b.media_name
ORDER BY 新增注册用户数 DESC;
```

---

### 1.2 用户留存率分析

**业务场景**: 计算注册用户的次日/7日/30日留存率

```sql
-- 用户留存率分析(以注册为起点)
WITH register_users AS (
    -- 注册用户
    SELECT
        ds AS register_date,
        uid
    FROM ods_pdw_loan.cdmx_fct_register_record_df
    WHERE ds = '20231201'
),
active_users AS (
    -- 活跃用户(有登录、申请等行为)
    SELECT DISTINCT
        login_dt AS ds,
        uid
    FROM ods_pdw_loan.cdmx_fct_user_login_df
    WHERE ds = '${bizdate}'
        AND login_dt BETWEEN '2023-12-01' AND '2023-12-31'
)
SELECT
    r.register_date AS 注册日期,
    COUNT(DISTINCT r.uid) AS 注册用户数,
    COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 1) THEN a.uid END) AS 次日活跃用户数,
    COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 7) THEN a.uid END) AS 7日活跃用户数,
    COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 30) THEN a.uid END) AS 30日活跃用户数,
    ROUND(COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 1) THEN a.uid END) * 100.0 / COUNT(DISTINCT r.uid), 2) AS 次日留存率,
    ROUND(COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 7) THEN a.uid END) * 100.0 / COUNT(DISTINCT r.uid), 2) AS 7日留存率,
    ROUND(COUNT(DISTINCT CASE WHEN a.ds = date_add(to_date(r.register_date,'yyyymmdd'), 30) THEN a.uid END) * 100.0 / COUNT(DISTINCT r.uid), 2) AS 30日留存率
FROM register_users r
LEFT JOIN active_users a ON r.uid = a.uid
GROUP BY r.register_date;
```

---

### 1.3 用户生命周期状态分布

**业务场景**: 统计用户在各生命周期阶段的分布

```sql
-- 用户生命周期状态分布
WITH user_status AS (
    SELECT
        uid,
        CASE
            WHEN has_loan = 1 AND has_overdue = 1 THEN '逾期用户'
            WHEN has_loan = 1 AND has_repay = 1 THEN '还款中用户'
            WHEN has_loan = 1 THEN '放款用户'
            WHEN has_credit = 1 THEN '已授信用户'
            WHEN has_kyc = 1 THEN '已认证用户'
            WHEN has_register = 1 THEN '已注册用户'
            ELSE '其他'
        END AS user_lifecycle_status
    FROM (
        SELECT
            u.uid,
            MAX(CASE WHEN r.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_register,
            MAX(CASE WHEN k.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_kyc,
            MAX(CASE WHEN c.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_credit,
            MAX(CASE WHEN l.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_loan,
            MAX(CASE WHEN p.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_repay,
            MAX(CASE WHEN o.uid IS NOT NULL THEN 1 ELSE 0 END) AS has_overdue
        FROM ods_pdw_loan.cdmx_dim_user_df u
        LEFT JOIN ods_pdw_loan.cdmx_fct_register_record_df r ON u.uid = r.uid
        LEFT JOIN ods_pdw_loan.cdmx_fct_kyc_audit_df k ON u.uid = k.uid
        LEFT JOIN ods_pdw_loan.cdmx_fct_credit_audit_df c ON u.uid = c.uid
        LEFT JOIN ods_pdw_loan.cdmx_fct_heavy_loan_order_df l ON u.uid = l.uid
        LEFT JOIN ods_pdw_loan.cdmx_fct_repay_record_df p ON u.uid = p.uid
        LEFT JOIN ods_pdw_loan.cdmx_fct_overdue_record_df o ON u.uid = o.uid
        WHERE u.ds = '${bizdate}'
        GROUP BY u.uid
    ) t
)
SELECT
    user_lifecycle_status AS 生命周期状态,
    COUNT(DISTINCT uid) AS 用户数,
    ROUND(COUNT(DISTINCT uid) * 100.0 / SUM(COUNT(DISTINCT uid)) OVER(), 2) AS 占比
FROM user_status
GROUP BY user_lifecycle_status
ORDER BY 用户数 DESC;
```

---

## 二、信贷业务查询

### 2.1 每日放款统计

**业务场景**: 统计每日放款金额、笔数、人数

```sql
-- 每日放款统计
SELECT
    loan_dt AS 日期,
    COUNT(DISTINCT order_no) AS 放款笔数,
    COUNT(DISTINCT uid) AS 放款人数,
    SUM(loan_amount) AS 放款金额,
    ROUND(SUM(loan_amount) / COUNT(DISTINCT uid), 2) AS 人均放款金额,
    ROUND(SUM(loan_amount) / COUNT(DISTINCT order_no), 2) AS 笔均放款金额
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
WHERE ds = '${bizdate}'
    AND loan_dt BETWEEN '2023-12-01' AND '2023-12-31'
    AND loan_status = 'SUCCESS'  -- 放款成功
GROUP BY loan_dt
ORDER BY loan_dt;
```

**扩展查询**: 按资方统计

```sql
-- 按资方统计放款情况
SELECT
    a.ds AS 日期,
    b.fund_name AS 资方名称,
    COUNT(DISTINCT a.order_no) AS 放款笔数,
    COUNT(DISTINCT a.uid) AS 放款人数,
    SUM(a.loan_amount) AS 放款金额,
    ROUND(SUM(a.loan_amount) / COUNT(DISTINCT a.uid), 2) AS 人均放款金额
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df a
LEFT JOIN ods_pdw_loan.cdmx_dim_fund_df b
    ON a.fund_code = b.fund_code
    AND b.ds = '${bizdate}'
WHERE a.ds = '${bizdate}'
    AND a.loan_status = 'SUCCESS'
GROUP BY a.ds, b.fund_name
ORDER BY 放款金额 DESC;
```

---

### 2.2 首借vs复借分析

**业务场景**: 对比首借和复借用户的表现

```sql
-- 首借vs复借用户分析
SELECT
    CASE
        WHEN loan_times = 1 THEN '首借'
        WHEN loan_times >= 2 THEN '复借'
    END AS 借款类型,
    COUNT(DISTINCT order_no) AS 放款笔数,
    COUNT(DISTINCT uid) AS 放款人数,
    SUM(loan_amount) AS 放款金额,
    ROUND(AVG(loan_amount), 2) AS 平均借款金额,
    ROUND(AVG(loan_term), 2) AS 平均借款期限,
    ROUND(AVG(interest_rate), 4) AS 平均利率
FROM (
    SELECT
        a.*,
        COUNT(DISTINCT b.order_no) OVER(PARTITION BY a.uid ORDER BY a.loan_time ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS loan_times
    FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df a
    LEFT JOIN ods_pdw_loan.cdmx_fct_heavy_loan_order_df b
        ON a.uid = b.uid
        AND b.loan_time <= a.loan_time
        AND b.loan_status = 'SUCCESS'
    WHERE a.ds = '${bizdate}'
        AND a.loan_status = 'SUCCESS'
) t
GROUP BY 借款类型;
```

---

### 2.3 授信漏斗分析

**业务场景**: 分析从申请到放款的转化漏斗

```sql
-- 授信放款漏斗分析
WITH funnel_data AS (
    SELECT
        COUNT(DISTINCT CASE WHEN step = 'apply' THEN uid END) AS 申请人数,
        COUNT(DISTINCT CASE WHEN step = 'credit_pass' THEN uid END) AS 授信通过人数,
        COUNT(DISTINCT CASE WHEN step = 'loan_apply' THEN uid END) AS 借款申请人数,
        COUNT(DISTINCT CASE WHEN step = 'loan_success' THEN uid END) AS 放款成功人数
    FROM (
        SELECT uid, 'apply' AS step FROM ods_pdw_loan.cdmx_fct_credit_apply_df WHERE ds = '${bizdate}'
        UNION ALL
        SELECT uid, 'credit_pass' AS step FROM ods_pdw_loan.cdmx_fct_credit_audit_df WHERE ds = '${bizdate}' AND audit_result = 'PASS'
        UNION ALL
        SELECT uid, 'loan_apply' AS step FROM ods_pdw_loan.cdmx_fct_loan_apply_df WHERE ds = '${bizdate}'
        UNION ALL
        SELECT uid, 'loan_success' AS step FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df WHERE ds = '${bizdate}' AND loan_status = 'SUCCESS'
    ) t
)
SELECT
    '授信申请' AS 环节,
    申请人数 AS 人数,
    100.00 AS 转化率
FROM funnel_data
UNION ALL
SELECT
    '授信通过' AS 环节,
    授信通过人数 AS 人数,
    ROUND(授信通过人数 * 100.0 / 申请人数, 2) AS 转化率
FROM funnel_data
UNION ALL
SELECT
    '借款申请' AS 环节,
    借款申请人数 AS 人数,
    ROUND(借款申请人数 * 100.0 / 授信通过人数, 2) AS 转化率
FROM funnel_data
UNION ALL
SELECT
    '放款成功' AS 环节,
    放款成功人数 AS 人数,
    ROUND(放款成功人数 * 100.0 / 借款申请人数, 2) AS 转化率
FROM funnel_data;
```

---

## 三、风控分析查询

### 3.1 逾期率分析

**业务场景**: 按逾期天数分级统计逾期率

```sql
-- 逾期率分析(按M0/M1/M2/M3分级)
SELECT
    ds AS 统计日期,
    COUNT(DISTINCT order_no) AS 应还订单数,
    COUNT(DISTINCT CASE WHEN overdue_days > 0 THEN order_no END) AS 逾期订单数,
    COUNT(DISTINCT CASE WHEN overdue_days BETWEEN 1 AND 29 THEN order_no END) AS M0逾期订单数,
    COUNT(DISTINCT CASE WHEN overdue_days BETWEEN 30 AND 59 THEN order_no END) AS M1逾期订单数,
    COUNT(DISTINCT CASE WHEN overdue_days BETWEEN 60 AND 89 THEN order_no END) AS M2逾期订单数,
    COUNT(DISTINCT CASE WHEN overdue_days >= 90 THEN order_no END) AS M3逾期订单数,
    ROUND(COUNT(DISTINCT CASE WHEN overdue_days > 0 THEN order_no END) * 100.0 / COUNT(DISTINCT order_no), 2) AS 总逾期率,
    ROUND(COUNT(DISTINCT CASE WHEN overdue_days BETWEEN 1 AND 29 THEN order_no END) * 100.0 / COUNT(DISTINCT order_no), 2) AS M0逾期率,
    ROUND(COUNT(DISTINCT CASE WHEN overdue_days BETWEEN 30 AND 59 THEN order_no END) * 100.0 / COUNT(DISTINCT order_no), 2) AS M1逾期率,
    ROUND(COUNT(DISTINCT CASE WHEN overdue_days >= 90 THEN order_no END) * 100.0 / COUNT(DISTINCT order_no), 2) AS M3plus逾期率
FROM ods_pdw_loan.cdmx_fct_overdue_record_df
WHERE ds = '${bizdate}'
GROUP BY ds;
```

---

### 3.2 Vintage分析

**业务场景**: 按放款月份观察逾期表现(Vintage曲线)

```sql
-- Vintage分析(按放款月份统计各月后的逾期率)
WITH loan_cohort AS (
    -- 放款群组
    SELECT
        SUBSTR(loan_dt, 1, 7) AS loan_month,  -- 放款月份(YYYY-MM格式)
        order_no,
        uid,
        loan_amount
    FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
    WHERE ds = '${bizdate}'
        AND loan_dt BETWEEN '2023-01-01' AND '2023-12-31'
        AND loan_status = 'SUCCESS'
),
overdue_status AS (
    -- 逾期状态
    SELECT
        order_no,
        MAX(CASE WHEN overdue_days >= 30 THEN 1 ELSE 0 END) AS is_m1_overdue,
        MAX(CASE WHEN overdue_days >= 90 THEN 1 ELSE 0 END) AS is_m3_overdue
    FROM ods_pdw_loan.cdmx_fct_overdue_record_df
    WHERE ds = '${bizdate}'
    GROUP BY order_no
)
SELECT
    l.loan_month AS 放款月份,
    COUNT(DISTINCT l.order_no) AS 放款订单数,
    SUM(l.loan_amount) AS 放款金额,
    SUM(COALESCE(o.is_m1_overdue, 0)) AS M1plus逾期订单数,
    SUM(COALESCE(o.is_m3_overdue, 0)) AS M3plus逾期订单数,
    ROUND(SUM(COALESCE(o.is_m1_overdue, 0)) * 100.0 / COUNT(DISTINCT l.order_no), 2) AS M1plus逾期率,
    ROUND(SUM(COALESCE(o.is_m3_overdue, 0)) * 100.0 / COUNT(DISTINCT l.order_no), 2) AS M3plus逾期率
FROM loan_cohort l
LEFT JOIN overdue_status o ON l.order_no = o.order_no
GROUP BY l.loan_month
ORDER BY l.loan_month;
```

---

### 3.3 首逾率分析

**业务场景**: 统计首期还款的逾期率(首逾是重要风控指标)

```sql
-- 首逾率分析
WITH first_repay AS (
    SELECT
        order_no,
        uid,
        MIN(repay_date) AS first_repay_date,
        MIN(due_date) AS first_due_date
    FROM ods_pdw_loan.cdmx_fct_repay_schedule_df
    WHERE ds = '${bizdate}'
        AND period_no = 1  -- 第一期
    GROUP BY order_no, uid
),
first_overdue AS (
    SELECT
        order_no,
        CASE WHEN first_repay_date > first_due_date THEN 1 ELSE 0 END AS is_first_overdue
    FROM first_repay
)
SELECT
    SUBSTR(l.loan_dt, 1, 7) AS 放款月份,
    COUNT(DISTINCT l.order_no) AS 放款订单数,
    SUM(COALESCE(fo.is_first_overdue, 0)) AS 首期逾期订单数,
    ROUND(SUM(COALESCE(fo.is_first_overdue, 0)) * 100.0 / COUNT(DISTINCT l.order_no), 2) AS 首逾率
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df l
LEFT JOIN first_overdue fo ON l.order_no = fo.order_no
WHERE l.ds = '${bizdate}'
    AND l.loan_dt BETWEEN '2023-01-01' AND '2023-12-31'
    AND l.loan_status = 'SUCCESS'
GROUP BY SUBSTR(l.loan_dt, 1, 7)
ORDER BY SUBSTR(l.loan_dt, 1, 7);
```

---

## 四、营销效果查询

### 4.1 渠道ROI分析

**业务场景**: 计算各渠道的投资回报率

```sql
-- 渠道ROI分析
WITH channel_cost AS (
    -- 渠道成本
    SELECT
        media_code,
        SUM(cost) AS total_cost
    FROM ods_pdw_loan.cdmx_fct_ad_cost_df
    WHERE ds = '${bizdate}'
    GROUP BY media_code
),
channel_revenue AS (
    -- 渠道收入(简化为放款金额*利率)
    SELECT
        r.media_code,
        SUM(l.loan_amount * l.interest_rate / 100) AS total_revenue,
        COUNT(DISTINCT r.uid) AS convert_users
    FROM ods_pdw_loan.cdmx_fct_register_record_df r
    INNER JOIN ods_pdw_loan.cdmx_fct_heavy_loan_order_df l
        ON r.uid = l.uid
        AND l.loan_status = 'SUCCESS'
    WHERE r.ds = '${bizdate}'
    GROUP BY r.media_code
)
SELECT
    m.media_name AS 渠道名称,
    COALESCE(c.total_cost, 0) AS 投放成本,
    COALESCE(r.total_revenue, 0) AS 预估收入,
    COALESCE(r.convert_users, 0) AS 转化用户数,
    ROUND(COALESCE(c.total_cost, 0) / COALESCE(r.convert_users, 1), 2) AS CAC,
    ROUND((COALESCE(r.total_revenue, 0) - COALESCE(c.total_cost, 0)) / COALESCE(c.total_cost, 1) * 100, 2) AS ROI
FROM ods_pdw_loan.cdmx_dim_media_df m
LEFT JOIN channel_cost c ON m.media_code = c.media_code
LEFT JOIN channel_revenue r ON m.media_code = r.media_code
WHERE m.ds = '${bizdate}'
    AND (c.total_cost > 0 OR r.total_revenue > 0)
ORDER BY ROI DESC;
```

---

### 4.2 广告转化漏斗

**业务场景**: 从曝光到放款的完整转化路径

```sql
-- 广告转化漏斗
WITH funnel AS (
    SELECT
        '曝光' AS 环节,
        1 AS 顺序,
        COUNT(DISTINCT user_id) AS 人数
    FROM ods_pdw_loan.cdmx_fct_ad_exposure_df
    WHERE ds = '${bizdate}'

    UNION ALL

    SELECT
        '点击' AS 环节,
        2 AS 顺序,
        COUNT(DISTINCT user_id) AS 人数
    FROM ods_pdw_loan.cdmx_fct_ad_click_df
    WHERE ds = '${bizdate}'

    UNION ALL

    SELECT
        '注册' AS 环节,
        3 AS 顺序,
        COUNT(DISTINCT uid) AS 人数
    FROM ods_pdw_loan.cdmx_fct_register_record_df
    WHERE ds = '${bizdate}'

    UNION ALL

    SELECT
        '授信通过' AS 环节,
        4 AS 顺序,
        COUNT(DISTINCT uid) AS 人数
    FROM ods_pdw_loan.cdmx_fct_credit_audit_df
    WHERE ds = '${bizdate}'
        AND audit_result = 'PASS'

    UNION ALL

    SELECT
        '放款成功' AS 环节,
        5 AS 顺序,
        COUNT(DISTINCT uid) AS 人数
    FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
    WHERE ds = '${bizdate}'
        AND loan_status = 'SUCCESS'
)
SELECT
    环节,
    人数,
    ROUND(人数 * 100.0 / FIRST_VALUE(人数) OVER(ORDER BY 顺序), 2) AS 整体转化率,
    ROUND(人数 * 100.0 / LAG(人数) OVER(ORDER BY 顺序), 2) AS 环节转化率
FROM funnel
ORDER BY 顺序;
```

---

## 五、财务分析查询

### 5.1 应收账款统计

**业务场景**: 统计各状态的应收账款金额

```sql
-- 应收账款统计
SELECT
    CASE
        WHEN overdue_days = 0 THEN '正常'
        WHEN overdue_days BETWEEN 1 AND 29 THEN 'M0逾期'
        WHEN overdue_days BETWEEN 30 AND 59 THEN 'M1逾期'
        WHEN overdue_days BETWEEN 60 AND 89 THEN 'M2逾期'
        WHEN overdue_days >= 90 THEN 'M3+逾期'
    END AS 账款状态,
    COUNT(DISTINCT order_no) AS 订单数,
    SUM(remain_principal) AS 剩余本金,
    SUM(remain_interest) AS 剩余利息,
    SUM(remain_principal + remain_interest) AS 应收总额
FROM ods_pdw_loan.cdmx_fct_loan_remain_df
WHERE ds = '${bizdate}'
GROUP BY
    CASE
        WHEN overdue_days = 0 THEN '正常'
        WHEN overdue_days BETWEEN 1 AND 29 THEN 'M0逾期'
        WHEN overdue_days BETWEEN 30 AND 59 THEN 'M1逾期'
        WHEN overdue_days BETWEEN 60 AND 89 THEN 'M2逾期'
        WHEN overdue_days >= 90 THEN 'M3+逾期'
    END
ORDER BY
    CASE
        WHEN 账款状态 = '正常' THEN 1
        WHEN 账款状态 = 'M0逾期' THEN 2
        WHEN 账款状态 = 'M1逾期' THEN 3
        WHEN 账款状态 = 'M2逾期' THEN 4
        WHEN 账款状态 = 'M3+逾期' THEN 5
    END;
```

---

### 5.2 利息收入统计

**业务场景**: 统计每日利息收入情况

```sql
-- 利息收入统计
SELECT
    repay_dt AS 日期,
    COUNT(DISTINCT order_no) AS 还款订单数,
    SUM(repay_principal) AS 还款本金,
    SUM(repay_interest) AS 还款利息,
    SUM(repay_penalty) AS 罚息,
    SUM(repay_interest + repay_penalty) AS 总利息收入,
    ROUND(SUM(repay_interest + repay_penalty) * 100.0 / SUM(repay_principal), 2) AS 综合收益率
FROM ods_pdw_loan.cdmx_fct_repay_record_df
WHERE ds = '${bizdate}'
    AND repay_dt BETWEEN '2023-12-01' AND '2023-12-31'
GROUP BY repay_dt
ORDER BY repay_dt;
```

---

## 六、时间序列查询

### 6.1 月度趋势分析

**业务场景**: 按月统计核心指标趋势

```sql
-- 月度核心指标趋势
WITH monthly_metrics AS (
    SELECT
        SUBSTR(biz_dt, 1, 7) AS month,
        COUNT(DISTINCT CASE WHEN table_name = 'register' THEN uid END) AS 注册用户数,
        COUNT(DISTINCT CASE WHEN table_name = 'loan' THEN uid END) AS 放款用户数,
        SUM(CASE WHEN table_name = 'loan' THEN loan_amount ELSE 0 END) AS 放款金额,
        SUM(CASE WHEN table_name = 'repay' THEN repay_amount ELSE 0 END) AS 还款金额
    FROM (
        SELECT registry_dt AS biz_dt, uid, 'register' AS table_name, 0 AS loan_amount, 0 AS repay_amount
        FROM ods_pdw_loan.cdmx_fct_register_record_df
        WHERE ds = '${bizdate}'
            AND registry_dt BETWEEN '2023-01-01' AND '2023-12-31'

        UNION ALL

        SELECT loan_dt AS biz_dt, uid, 'loan' AS table_name, loan_amount, 0 AS repay_amount
        FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
        WHERE ds = '${bizdate}'
            AND loan_dt BETWEEN '2023-01-01' AND '2023-12-31'
            AND loan_status = 'SUCCESS'

        UNION ALL

        SELECT repay_dt AS biz_dt, uid, 'repay' AS table_name, 0 AS loan_amount, repay_principal + repay_interest AS repay_amount
        FROM ods_pdw_loan.cdmx_fct_repay_record_df
        WHERE ds = '${bizdate}'
            AND repay_dt BETWEEN '2023-01-01' AND '2023-12-31'
    ) t
    GROUP BY SUBSTR(biz_dt, 1, 7)
)
SELECT
    month AS 月份,
    注册用户数,
    放款用户数,
    放款金额,
    还款金额,
    ROUND(放款用户数 * 100.0 / 注册用户数, 2) AS 注册到放款转化率,
    ROUND(还款金额 * 100.0 / 放款金额, 2) AS 回款率
FROM monthly_metrics
ORDER BY month;
```

---

## 七、性能优化示例

### 7.1 大表JOIN优化

**问题场景**: 两张大表JOIN导致性能问题

**优化前**(慢):
```sql
-- 不推荐:直接JOIN两张大表
SELECT
    a.uid,
    a.order_no,
    b.user_name
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df a
LEFT JOIN ods_pdw_loan.cdmx_dim_user_df b
    ON a.uid = b.uid;  -- 缺少分区过滤
```

**优化后**(快):
```sql
-- 推荐:先过滤再JOIN,明确分区
SELECT
    a.uid,
    a.order_no,
    b.user_name
FROM (
    SELECT uid, order_no
    FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
    WHERE ds = '${bizdate}'  -- 先过滤分区
        AND loan_status = 'SUCCESS'
) a
LEFT JOIN (
    SELECT uid, user_name
    FROM ods_pdw_loan.cdmx_dim_user_df
    WHERE ds = '${bizdate}'  -- 先过滤分区
) b ON a.uid = b.uid;
```

---

### 7.2 避免数据倾斜

**问题场景**: 某个key的数据量特别大导致倾斜

**优化方法**:
```sql
-- 使用DISTRIBUTE BY打散数据
SELECT
    uid,
    COUNT(DISTINCT order_no) AS order_count
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
WHERE ds = '${bizdate}'
DISTRIBUTE BY CAST(RAND() * 100 AS BIGINT)  -- 随机打散
GROUP BY uid;
```

---

## 八、常用SQL函数示例

### 8.1 日期函数

```sql
-- 日期函数示例
SELECT
    '${bizdate}' AS 业务日期变量,  -- T-1日期(YYYYMMDD格式)
    to_date('${bizdate}', 'yyyymmdd') AS T1日期,  -- T-1日期(DATE类型)
    date_add(to_date('${bizdate}', 'yyyymmdd'), 1) AS T日期,  -- T日期
    date_add(to_date('${bizdate}', 'yyyymmdd'), -7) AS T7日期,  -- T-7日期
    last_day(to_date('${bizdate}', 'yyyymmdd')) AS 当月月末,
    add_months(last_day(to_date('${bizdate}', 'yyyymmdd')), -1) AS 上月月末,
    to_char(to_date('${bizdate}', 'yyyymmdd'), 'yyyymmdd') AS 日期转分区,
    SUBSTR('${bizdate}', 1, 6) AS 年月,
    datediff(to_date('20231215', 'yyyymmdd'), to_date('20231201', 'yyyymmdd'), 'dd') AS 日期差
;
```

---

### 8.2 窗口函数

```sql
-- 窗口函数示例:计算用户的累计借款次数
SELECT
    uid,
    order_no,
    loan_time,
    loan_amount,
    ROW_NUMBER() OVER(PARTITION BY uid ORDER BY loan_time) AS 借款序号,  -- 行号
    COUNT(order_no) OVER(PARTITION BY uid ORDER BY loan_time ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS 累计借款次数,
    SUM(loan_amount) OVER(PARTITION BY uid ORDER BY loan_time ROWS BETWEEN UNBOUNDED PRECEDING AND CURRENT ROW) AS 累计借款金额,
    LAG(loan_time, 1) OVER(PARTITION BY uid ORDER BY loan_time) AS 上次借款时间,
    LEAD(loan_time, 1) OVER(PARTITION BY uid ORDER BY loan_time) AS 下次借款时间
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
WHERE ds = '${bizdate}'
    AND loan_status = 'SUCCESS';
```

---

### 8.3 NULL值处理

```sql
-- NULL值处理示例
SELECT
    uid,
    COALESCE(phone, '未填写') AS 手机号,  -- 返回第一个非NULL值
    NVL(email, '未填写') AS 邮箱,  -- NULL替换
    COALESCE(age, 0) + COALESCE(work_years, 0) AS 年龄工龄之和,  -- 避免NULL计算
    CASE
        WHEN phone IS NULL THEN '手机号缺失'
        WHEN phone = '' THEN '手机号为空'
        ELSE '手机号正常'
    END AS 手机号状态
FROM ods_pdw_loan.cdmx_dim_user_df
WHERE ds = '${bizdate}';
```

---

## 九、最佳实践建议

### 9.1 SQL编写规范

1. **必须卡分区**: 所有查询都要加 `WHERE ds = '${bizdate}'`
2. **禁用SELECT ***: 明确列出需要的字段
3. **避免JOIN后再过滤**: 先过滤再JOIN
4. **处理NULL值**: 使用COALESCE/NVL避免NULL计算问题
5. **使用WITH子句**: 复杂查询用CTE提升可读性
6. **注释关键逻辑**: 添加注释说明业务含义

### 9.2 性能优化要点

1. **分区裁剪**: 充分利用分区字段过滤
2. **小表驱动大表**: LEFT JOIN时小表在左
3. **避免数据倾斜**: 使用DISTRIBUTE BY打散
4. **合理使用索引**: 关联字段建立索引
5. **减少扫描量**: 只SELECT需要的字段和分区

### 9.3 数据质量检查

```sql
-- 数据质量检查模板
SELECT
    '数据完整性' AS 检查项,
    COUNT(*) AS 总记录数,
    COUNT(DISTINCT uid) AS 唯一用户数,
    SUM(CASE WHEN uid IS NULL THEN 1 ELSE 0 END) AS uid空值数,
    SUM(CASE WHEN order_no IS NULL THEN 1 ELSE 0 END) AS order_no空值数,
    SUM(CASE WHEN loan_amount <= 0 THEN 1 ELSE 0 END) AS 金额异常数,
    ROUND(SUM(CASE WHEN loan_amount <= 0 THEN 1 ELSE 0 END) * 100.0 / COUNT(*), 2) AS 异常数据占比
FROM ods_pdw_loan.cdmx_fct_heavy_loan_order_df
WHERE ds = '${bizdate}';
```

---

## 十、快速参考

### 常用表关联关系

```
用户维度(cdmx_dim_user_df)
    └─ uid ─┬─ 注册记录(cdmx_fct_register_record_df)
            ├─ 认证记录(cdmx_fct_kyc_audit_df)
            ├─ 授信记录(cdmx_fct_credit_audit_df)
            ├─ 放款记录(cdmx_fct_heavy_loan_order_df)
            │   └─ order_no ─┬─ 还款记录(cdmx_fct_repay_record_df)
            │                 ├─ 逾期记录(cdmx_fct_overdue_record_df)
            │                 └─ 结清记录(cdmx_fct_settle_record_df)
            └─ 催收记录(cdmx_fct_collection_record_df)
```

### 常用分区变量

- `${bizdate}`: T-1日期(YYYYMMDD格式),例如20231201
- `to_date('${bizdate}', 'yyyymmdd')`: T-1日期(DATE类型)
- `date_add(to_date('${bizdate}', 'yyyymmdd'), 1)`: T日期

---

**文档维护**: 如需添加新的查询模板或发现SQL错误,请联系知识库管理员更新。

**使用建议**:
- 根据实际表结构调整字段名
- 注意表的分区字段和数据更新频率
- 复杂查询先在小数据集测试
- 关注SQL执行计划和性能
