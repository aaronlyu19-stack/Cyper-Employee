# 技术与业务约束

> **维度 2.6**：技术限制、业务规则、合规要求
>
> **本文档职责**：记录"系统的红线和限制"——性能约束、容量约束、外部依赖约束、已知技术债
>
> **不在本文档范围**：编码规范 → `coding-baseline.md`；表结构 → `data-relationships.md`；架构设计 → `technical-architecture.md`

---

## 技术约束

### 性能约束

没有。未从代码中发现明确的性能指标定义。

### 容量约束

| 资源 | 说明 |
|------|------|
| **card_trans 表** | ~2.48 亿行，单表无分库分表，需关注查询性能 |
| **verify_info 表** | ~1.07 亿行，同上 |

### 技术限制

| 限制项 | 说明 | 影响 |
|--------|------|------|
| 单库单表 | 核心表（card_trans 2.48 亿行）未做分库分表 | 随数据增长查询可能变慢 |
| 新老业务流双通道 | 新老流程并存，通过 UID 灰度切换 | 任何绑卡相关变更需同时考虑两条路径 |
| MQ 配置方式 | 使用 XML 配置，非注解方式 | 新增消费者需修改 applicationContext.xml |

---

## 业务约束

### 业务规则

| 规则 | 描述 | 约束类型 |
|------|------|---------|
| bizSerial 幂等 | 同一 bizSerial 重复提交返回已有结果，不重复处理 | 硬约束 |
| 绑卡确认防重 | 已成功的交易不可再次确认 | 硬约束 |
| 无码绑卡前置条件 | ABORT 状态 + 特定 hbCode 才允许无码绑卡确认 | 硬约束 |
| 轻重资产银行合并策略 | 轻资产取并集、重资产取交集（最多 17 家） | 硬约束 |
| 解绑卡默认卡校验 | 解绑时检查是否为默认卡 | 硬约束 |

### 数据约束

> 通用数据校验规则见 [数据库规范](standards/database.md)。以下仅列出本系统特有的数据约束。

| 字段 | 约束 | 说明 |
|------|------|------|
| card_trans.biz_serial | 全局唯一 | 数据库 UNIQUE KEY 保证 |
| card_trans.trans_serial | 全局唯一 | 数据库 UNIQUE KEY 保证 |
| card_feature.card_id + feature_key | 联合唯一 | 同一卡同一特征只有一条记录 |
| pay_trade.amount | 单位：分 | 金额字段使用 int 存储分值 |

### 时间约束

没有。未发现明确的超时自动处理逻辑。

---

## 合规要求

### 数据安全

| 要求 | 说明 |
|------|------|
| **敏感数据** | card_no（银行卡号）、certificate_no（证件号）、bank_mobile（手机号）、user_name（姓名） |
| **扩展信息** | ext_info（JSON）可能包含敏感数据 |

---

## 依赖约束

### 上游系统约束

| 上游系统 | 用途 | 说明 |
|---------|------|------|
| payment | 代扣/代付 | 核心支付通道，不可降级 |
| cardengine | 卡信息管理 | 绑卡核心依赖 |
| bankgateway | 渠道银行查询 | 银行列表查询依赖 |
| customercenter | 卡关系维护 | 按灰度配置决定是否调用 |
| contract | 协议生成 | 可配置为阻塞/非阻塞模式 |
| fundconfig | 资金方配置 | 签约渠道/扣款配置来源 |

### 下游系统约束

没有。本系统主要作为服务提供方，通过 MQ 广播事件通知下游。

---

## 环境约束

> 部门统一的环境配置、发布流程见 [环境配置](architecture/environments.md)。

没有系统特有的环境约束。

---

## 变更约束

### 接口变更

> 通用接口变更规则见 [API 规范](standards/api.md)。

| 变更类型 | 约束 |
|---------|------|
| ChannelResultController.getChannelResult | 已标记 @Deprecated，新业务禁止接入 |
| OneClickBindCardController.getBankList | 已标记 @Deprecated |

### 数据库变更

> 通用 DDL 变更规则见 [数据库规范](standards/database.md)。

| 变更类型 | 约束 |
|---------|------|
| card_trans 表 | 2.48 亿行，DDL 变更需评估锁表影响 |
| verify_info 表 | 1.07 亿行，同上 |

---

## 相关文档

- [系统概览](overview.md) - SLA 承诺
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范
