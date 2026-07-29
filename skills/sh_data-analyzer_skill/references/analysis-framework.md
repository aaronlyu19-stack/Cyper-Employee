# 数据分析框架 - 根因分析五步法

本文档提供详细的根因分析方法论，帮助进行系统化的多维度数据分析。

## 目录

1. [时间维度分析](#时间维度分析)
2. [业务维度分析](#业务维度分析)
3. [漏斗维度分析](#漏斗维度分析)
4. [关联指标分析](#关联指标分析)
5. [综合结论](#综合结论)

---

## 时间维度分析

时间维度分析帮助识别数据变化的时间模式和趋势。

### 环比分析

**定义**：与前一个时间周期对比

#### 日环比
```sql
-- 示例：日环比订单量
SELECT
    date,
    order_count,
    LAG(order_count, 1) OVER (ORDER BY date) as prev_day_count,
    (order_count - LAG(order_count, 1) OVER (ORDER BY date)) * 100.0
        / LAG(order_count, 1) OVER (ORDER BY date) as day_over_day_pct
FROM daily_orders
ORDER BY date DESC
```

**关键问题**：
- 哪一天开始出现明显变化？
- 是突然变化还是渐进变化？
- 周末和工作日的模式是否不同？

#### 周环比
```sql
-- 示例：周环比销售额
SELECT
    week,
    sales_amount,
    LAG(sales_amount, 1) OVER (ORDER BY week) as prev_week_amount,
    (sales_amount - LAG(sales_amount, 1) OVER (ORDER BY week)) * 100.0
        / LAG(sales_amount, 1) OVER (ORDER BY week) as week_over_week_pct
FROM weekly_sales
ORDER BY week DESC
```

#### 月环比
```sql
-- 示例：月环比用户数
SELECT
    month,
    user_count,
    LAG(user_count, 1) OVER (ORDER BY month) as prev_month_count,
    (user_count - LAG(user_count, 1) OVER (ORDER BY month)) * 100.0
        / LAG(user_count, 1) OVER (ORDER BY month) as month_over_month_pct
FROM monthly_users
ORDER BY month DESC
```

### 同比分析

**定义**：与去年同期对比

```sql
-- 示例：同比订单量
SELECT
    current_year.month,
    current_year.order_count as current_count,
    last_year.order_count as last_year_count,
    (current_year.order_count - last_year.order_count) * 100.0
        / last_year.order_count as year_over_year_pct
FROM monthly_orders current_year
LEFT JOIN monthly_orders last_year
    ON current_year.month = last_year.month + INTERVAL 1 YEAR
ORDER BY current_year.month DESC
```

**关键问题**：
- 是否存在季节性因素？
- 同比增长/下降是否符合预期？
- 与行业趋势是否一致？

---

## 业务维度分析

业务维度分析帮助定位问题发生在哪个业务单元。

### 渠道维度

```sql
-- 示例：按渠道对比
SELECT
    channel,
    SUM(CASE WHEN month = '2025-11' THEN amount ELSE 0 END) as nov_amount,
    SUM(CASE WHEN month = '2025-12' THEN amount ELSE 0 END) as dec_amount,
    (SUM(CASE WHEN month = '2025-12' THEN amount ELSE 0 END) -
     SUM(CASE WHEN month = '2025-11' THEN amount ELSE 0 END)) * 100.0 /
     SUM(CASE WHEN month = '2025-11' THEN amount ELSE 0 END) as change_pct
FROM sales
WHERE month IN ('2025-11', '2025-12')
GROUP BY channel
ORDER BY nov_amount DESC
```

**关键问题**：
- 哪个渠道贡献了最多的变化？
- 是否有渠道表现异常？
- 新渠道和老渠道的表现差异？

### 产品维度

```sql
-- 示例：按产品对比
SELECT
    product_id,
    product_name,
    COUNT(DISTINCT CASE WHEN month = '2025-11' THEN user_id END) as nov_users,
    COUNT(DISTINCT CASE WHEN month = '2025-12' THEN user_id END) as dec_users,
    (COUNT(DISTINCT CASE WHEN month = '2025-12' THEN user_id END) -
     COUNT(DISTINCT CASE WHEN month = '2025-11' THEN user_id END)) * 100.0 /
     COUNT(DISTINCT CASE WHEN month = '2025-11' THEN user_id END) as change_pct
FROM product_usage
WHERE month IN ('2025-11', '2025-12')
GROUP BY product_id, product_name
ORDER BY nov_users DESC
```

**关键问题**：
- 核心产品是否受影响？
- 是否有产品结构性变化？
- 新产品和老产品的表现？

### 地域维度

```sql
-- 示例：按地域对比
SELECT
    region,
    province,
    SUM(CASE WHEN date >= '2025-12-01' AND date <= '2025-12-31' THEN revenue ELSE 0 END) as dec_revenue,
    SUM(CASE WHEN date >= '2025-11-01' AND date <= '2025-11-30' THEN revenue ELSE 0 END) as nov_revenue,
    (SUM(CASE WHEN date >= '2025-12-01' THEN revenue ELSE 0 END) -
     SUM(CASE WHEN date >= '2025-11-01' AND date <= '2025-11-30' THEN revenue ELSE 0 END)) * 100.0 /
     SUM(CASE WHEN date >= '2025-11-01' AND date <= '2025-11-30' THEN revenue ELSE 0 END) as change_pct
FROM regional_sales
GROUP BY region, province
ORDER BY nov_revenue DESC
```

### 用户分层维度

```sql
-- 示例：按用户等级对比
SELECT
    user_level,
    COUNT(DISTINCT user_id) as user_count,
    SUM(transaction_amount) as total_amount,
    AVG(transaction_amount) as avg_amount
FROM user_transactions
WHERE date >= '2025-12-01'
GROUP BY user_level
ORDER BY total_amount DESC
```

**关键问题**：
- 高价值用户是否流失？
- 新用户和老用户的行为差异？
- 用户分层结构是否变化？

---

## 漏斗维度分析

漏斗分析帮助识别转化路径中的瓶颈环节。

### 转化漏斗模型

典型的业务漏斗：
```
曝光 → 点击 → 注册 → 激活 → 转化 → 留存
```

### 漏斗分析 SQL

```sql
-- 示例：完整转化漏斗
WITH funnel AS (
    SELECT
        date,
        COUNT(DISTINCT CASE WHEN event = 'exposure' THEN user_id END) as exposure_count,
        COUNT(DISTINCT CASE WHEN event = 'click' THEN user_id END) as click_count,
        COUNT(DISTINCT CASE WHEN event = 'register' THEN user_id END) as register_count,
        COUNT(DISTINCT CASE WHEN event = 'activate' THEN user_id END) as activate_count,
        COUNT(DISTINCT CASE WHEN event = 'convert' THEN user_id END) as convert_count
    FROM user_events
    WHERE date >= '2025-12-01'
    GROUP BY date
)
SELECT
    date,
    exposure_count,
    click_count,
    click_count * 100.0 / exposure_count as exposure_to_click_rate,
    register_count,
    register_count * 100.0 / click_count as click_to_register_rate,
    activate_count,
    activate_count * 100.0 / register_count as register_to_activate_rate,
    convert_count,
    convert_count * 100.0 / activate_count as activate_to_convert_rate
FROM funnel
ORDER BY date
```

### 环节对比

```sql
-- 示例：对比两个月的漏斗转化率
SELECT
    '2025-11' as month,
    SUM(CASE WHEN event = 'exposure' THEN 1 ELSE 0 END) as exposure,
    SUM(CASE WHEN event = 'click' THEN 1 ELSE 0 END) * 100.0 /
        SUM(CASE WHEN event = 'exposure' THEN 1 ELSE 0 END) as click_rate,
    SUM(CASE WHEN event = 'register' THEN 1 ELSE 0 END) * 100.0 /
        SUM(CASE WHEN event = 'click' THEN 1 ELSE 0 END) as register_rate
FROM user_events
WHERE date >= '2025-11-01' AND date <= '2025-11-30'

UNION ALL

SELECT
    '2025-12' as month,
    SUM(CASE WHEN event = 'exposure' THEN 1 ELSE 0 END) as exposure,
    SUM(CASE WHEN event = 'click' THEN 1 ELSE 0 END) * 100.0 /
        SUM(CASE WHEN event = 'exposure' THEN 1 ELSE 0 END) as click_rate,
    SUM(CASE WHEN event = 'register' THEN 1 ELSE 0 END) * 100.0 /
        SUM(CASE WHEN event = 'click' THEN 1 ELSE 0 END) as register_rate
FROM user_events
WHERE date >= '2025-12-01' AND date <= '2025-12-31'
```

**关键问题**：
- 哪个环节转化率下降最明显？
- 是流量问题还是转化效率问题？
- 不同渠道的漏斗表现是否有差异？

---

## 关联指标分析

关联指标分析帮助识别指标之间的因果关系和联动效应。

### 上游指标

如果下游指标（如订单量）下降，检查上游指标：
- 流量指标：UV、PV、曝光量
- 用户指标：注册用户数、活跃用户数
- 营销指标：广告投放量、营销预算

```sql
-- 示例：检查上游流量指标
SELECT
    date,
    uv_count,
    pv_count,
    pv_count * 1.0 / uv_count as avg_pv_per_uv,
    register_count,
    register_count * 100.0 / uv_count as register_rate
FROM daily_traffic
WHERE date >= '2025-11-01'
ORDER BY date
```

### 下游指标

如果上游指标（如注册量）下降，检查下游影响：
- 转化指标：订单量、成交额
- 收入指标：GMV、营收
- 留存指标：次日留存、7日留存

```sql
-- 示例：检查下游转化指标
SELECT
    cohort_date as register_date,
    COUNT(DISTINCT user_id) as register_users,
    COUNT(DISTINCT CASE WHEN first_order_date <= cohort_date + INTERVAL 7 DAY
        THEN user_id END) as converted_users_7d,
    COUNT(DISTINCT CASE WHEN first_order_date <= cohort_date + INTERVAL 7 DAY
        THEN user_id END) * 100.0 / COUNT(DISTINCT user_id) as conversion_rate_7d
FROM user_cohort
WHERE cohort_date >= '2025-11-01'
GROUP BY cohort_date
ORDER BY cohort_date
```

### 关联度计算

```sql
-- 示例：计算两个指标的相关性
WITH metrics AS (
    SELECT
        date,
        ad_spend,
        order_count
    FROM daily_metrics
    WHERE date >= '2025-10-01'
)
SELECT
    CORR(ad_spend, order_count) as correlation_coefficient
FROM metrics
```

**关键问题**：
- 哪些上游指标同时出现异常？
- 下游指标是否有连锁反应？
- 指标之间的传导路径是什么？

---

## 综合结论

### 结论框架

完成以上四个维度的分析后，按以下框架总结：

#### 1. 主要根因（1-2个核心原因）

**格式**：
```markdown
**根因 1**: [根因描述] ⭐⭐⭐
- 数据支撑：[具体数据]
- 影响程度：[量化影响]
- 推测原因：[业务层面的原因]
```

**示例**：
```markdown
**根因 1**: 授信策略收紧导致通过率下降 ⭐⭐⭐
- 数据支撑：授信通过率从 68% 降至 54%，下降 14 个百分点
- 影响程度：直接导致放款金额下降 20%
- 推测原因：12 月中旬可能有风控模型或规则调整
```

#### 2. 次要因素（2-3个辅助因素）

**格式**：
```markdown
- **因素 1**: [简短描述] - [数据支撑]
- **因素 2**: [简短描述] - [数据支撑]
```

**示例**：
```markdown
- **季节性因素**: 12 月是传统淡季，用户借款意愿略有下降（-2%）
- **渠道质量**: 渠道 A 流量质量下降，授信通过率从 65% 降至 48%
```

### 根因判断标准

**主要根因必须满足**：
1. 有明确的数据支撑
2. 影响程度 > 50%（贡献了一半以上的变化）
3. 时间上的因果关系清晰
4. 业务逻辑合理

**次要因素通常是**：
1. 影响程度 < 50%
2. 辅助性或间接影响
3. 环境因素或外部因素

### 结论呈现要点

✅ **要做的**：
- 用数据量化每个根因的影响
- 说明因果关系和传导路径
- 区分主要根因和次要因素
- 给出业务层面的解释

❌ **不要做的**：
- 模糊的结论（如"可能是多方面原因"）
- 没有数据支撑的猜测
- 罗列现象而不找根因
- 把所有原因等同对待

---

## 分析检查清单

完成分析前，确认已完成：

- [ ] 时间维度分析（至少包含环比或同比）
- [ ] 业务维度分析（至少分析 2 个维度）
- [ ] 漏斗维度分析（如适用）
- [ ] 关联指标分析（检查上下游指标）
- [ ] 明确区分主要根因和次要因素
- [ ] 所有结论都有数据支撑
- [ ] 量化了每个根因的影响程度
