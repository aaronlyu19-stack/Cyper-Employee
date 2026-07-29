# 技术与业务约束

> **维度 2.6**：技术限制、业务规则、合规要求
>
> **本文档职责**：记录"系统的红线和限制"——性能约束、容量约束、状态机约束、外部依赖约束、已知技术债
>
> **不在本文档范围**：编码规范 → `coding-baseline.md`；表结构 → `data-relationships.md`；架构设计 → `technical-architecture.md`

---

## 技术约束

### 性能约束

| 指标 | 约束值 | 监控方式 | 超标处理 |
|------|--------|---------|---------|
| **数据库慢查询** | 单次 < 1000ms | 慢 SQL 日志（阈值 1000ms） | 优化索引或 SQL |
| **缓存超时** | 默认 300s（channelfront_cache_timeout_seconds） | Redis 监控 | 调整 TTL 配置 |

### 容量约束

没有

### 技术限制

| 限制项 | 说明 | 影响 |
|--------|------|------|
| **双 ORM 共存** | JPA（新架构）与 MyBatis（旧架构）并存，5 张核心表有双重映射 | 需注意数据访问一致性 |
| **4 服务部署** | channelcore（旧架构）、xdchannelcore（小贷渠道）、channelcore-api（新架构网关）、zhxchannelcore（中禾信渠道）四个服务共享同一数据库 | 数据库并发更高 |
| **BizFlow 串行执行** | 流程编排固定为串行模式（`bizflow.exec.mode=serial`） | 流程节点无法并行执行 |
| **JSON 字符串字段** | credit_apply_info、lend_info、repay_info 等字段以 JSON 字符串存储 | 无法索引 JSON 内部字段 |

---

## 业务约束

### 业务规则

| 规则 | 描述 | 约束类型 | 配置来源 |
|------|------|---------|---------|
| **授信重复申请** | 已通过授信（ACCEPTED + ACTIVE）的用户不可重复申请 | 硬约束 | 代码逻辑 |
| **授信拒绝冷却期** | 拒绝后存在冷却期，期间不可再次申��� | 硬约束 | nextApplyTimeAfterReject 配置 |
| **借款金额范围** | 借款金额必须在 minLoanAmount ~ maxLoanAmount 范围内 | 硬约束 | channelcore_business_type_limit_config |
| **借款期数限制** | 借款期数必须在 supportStageList 与风控支持期数的交集内 | 硬约束 | 渠道配置 |
| **借款进行中限制** | 用户无进行中借款时才可发起新借款 | 硬约束 | 代码逻辑 |
| **还款订单状态** | 关联的借款订单必须处于 LENDING 状态才可还款 | 硬约束 | 代码逻辑 |
| **还款幂等** | 同一笔借款的还款需按 repaySerial 幂等 | 硬约束 | 分布式锁 |
| **绑卡两阶段** | 绑卡需经历申请 → 验证码确认两阶段 | 硬约束 | BizFlow 编排 |
| **结清证明前提** | 关联借款订单必须已结清（PAY_OFF），且资金方不在黑名单 | 硬约束 | 代码逻辑 |
| **综合利率上限** | 外部综合利率不超过 23.99%，超过则阻断借款 | 硬约束 | xdchannelcore_external_comprehensive_rate_limit（默认 23.99） |

### 并发控制约束

| 场景 | 锁 Key 模式 | 锁策略 |
|------|-----------|--------|
| 授信申请 | `CC:UA:applySubmit:{id}` | 阻塞锁 |
| 借款提交 | `CC:BF:lendSubmit:{thirdOrderNo}{channel}` | 阻塞锁 |
| 还款提交 | `CC:BF:repaySubmit:{key}{channel}` | 阻塞锁 |
| 绑卡 | `CC:UA:bindCard:{bankCard}{channel}` | 阻塞锁 |
| 准入撞库 | `CC:UA:access:{md5}{channel}` | tryLock（等待 3s，持有 120s） |
| 通用场景 | `CHANNEL_FRONT:{bizScene}:{applyNo}` | LockUtil 统一封装 |

### 数据约束

> 通用数据校验规则（手机号、身份证、银行卡格式等）见 [数据库规范](standards/database.md)。以下仅列出本系统特有的数据约束。

| 字段 | 约束 | 说明 |
|------|------|------|
| ChannelRequest.channel | @NotBlank | 渠道标识必填 |
| ChannelRequest.data | @NotBlank | 业务参数必填（加密 JSON） |
| 金额字段 | 以分为单位存储为 Integer | amount、repay_amount、lend_amount 等 |
| 联系人姓名 | 最大 60 字符 | hbapplycollector_contact_name_length_config 配置 |

### 时间约束

没有

---

## 合规要求

### 数据安全

| 要求 | 实现方式 | 说明 |
|------|---------|------|
| **渠道报文加解密** | SecurityService → EncryptDecryptService | 支持 RSA+AES、MD5+AES 等，按渠道配置（encrypt_decrypt_config 表） |
| **敏感数据 MD5 脱敏** | 手机号 MD5、身份证 MD5、姓名+身份证 MD5 | 撞库/准入场景使用 MD5 值进行匹配，不传明文 |
| **手机号脱敏展示** | StringUtil.desensitizationMobile() | 合同展示页面手机号脱敏 |
| **通讯录敏感词过滤** | hbapplycollector_addressBook_sensitive 配置 | 过滤通讯录中的敏感词 |
| **渠道签名验签** | RsaSignService / Md5SignService | 按渠道配置签名方式，防篡改 |

### 审计要求

| 审计项 | 记录表 | 说明 |
|--------|-------|------|
| 用户操作 | user_operation_record | 用户关键操作记录 |
| 银行卡操作 | card_operation_record | 绑卡/解绑操作记录 |
| 风控账户操作 | risk_account_operation_record | 风控状态变更记录 |
| HTTP 调用明细 | sy_httpin_invok_detail_log | 入站 HTTP 请求明细日志 |
| 授信申请日志 | bus_user_apply_log / credit_apply_record | 授信全流程日志 |

### 监管要求

| 要求 | 说明 | 实现 |
|------|------|------|
| **实名认证** | 授信流程中 OCR 识别+实名认证 | id_card_ocr_record 记录 OCR 结果，credit_apply_record.real_name_status 跟踪状态 |
| **综合利率合规** | 综合费率不超过上限 | xdchannelcore_external_comprehensive_rate_limit 配置（默认 23.99%） |

---

## 依赖约束

### 上游系统约束

| 上游系统 | 调用方式 | 说明 |
|---------|---------|------|
| applycenter | Feign | 授信申请提交，异步回调结果 |
| lendengine | Feign | 借款提交/试算，异步回调结果 |
| repayengine | Feign | 还款试算/提交，异步回调结果 |
| riskaccountengine | Feign | 额度查询/风控账户状态 |
| paymentengine / payment | Feign | 支付/银行卡相关 |
| card / cardengine | Feign | 银行卡绑定/查询 |
| fundcore | Feign | 结清证明申请 |
| esign | Feign | 电子签章/合同 |

> Feign 超时未在代码中显式配置，依赖框架默认值或基础设施层配置。

### 下游系统约束

| 下游系统 | 约束 | 说明 |
|---------|------|------|
| 渠道方（16+ 渠道） | 各渠道加解密方式不同 | encrypt_decrypt_config 表按渠道配置 |
| 渠道方（16+ 渠道） | 各渠道回调地址/格式不同 | interface_config 表按渠道配置 |

---

## 环境约束

> 部门统一的环境配置、发布流程见 [环境配置](architecture/environments.md)。以下仅列出本系统特有的环境约束。

| 环境 | 约束 | 说明 |
|------|------|------|
| 4 服务部署 | channelcore、xdchannelcore、channelcore-api、zhxchannelcore 需分别部署 | 共享同一数据库 |

---

## 变更约束

### 接口变更

> 通用接口变更规则见 [API 规范](standards/api.md)。以���仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 说明 |
|---------|------|------|
| 渠道 API 变更 | 需同步更新渠道方 | 涉及 encrypt_decrypt_config、params_map_config、interface_config 等配置表 |
| 新增渠道接入 | 需在 channelcore-difference 下新增子模块 | 包含 Controller、Service 和配置 |
| BizFlow 节点变更 | 需更新 channel_biz_flow_key_mapping 配置 | 影响业务流程编排 |

### 数据库变更

> 通用 DDL 变更规则见 [数据库规范](standards/database.md)。以下仅列出本系统特有的变更约束。

| 变更类型 | 约束 | 说明 |
|---------|------|------|
| 双 ORM 表变更 | JPA Entity 和 MyBatis Model 需同步修改 | 涉及 5 张双重映射表 |

---

## 动态配置项（@AppConf）

系统通过 @AppConf 注解管理 80+ 动态配置开关，核心配置类：

| 配置类 | 关键配置项 | 说明 |
|--------|----------|------|
| service/Configs | channelcore_onoff_map | 渠道开关映射 |
| service/Configs | channelcore_switch_map | 功能开关映射 |
| service/Configs | channelcore_bindcard_sign_num | 绑卡签约次数限制 |
| service/Configs | channelcore_business_type_limit_config | 业务类型金额限制配置 |
| service/Configs | channelcore_common_gray_config | 灰度发布配置 |
| service/Configs | channelcore_api_degradation_config | 服务降级配置 |
| components/Configs | xdchannelcore_external_comprehensive_rate_limit | 综合利率上限（默认 23.99） |
| components/CommonConfigs | channelfront_cache_timeout_seconds | 缓存超时（默认 300s） |
| ChannelApiConfigs | channel_config | 渠道路由配置 |
| ChannelApiConfigs | channel_security_config | 渠道安全配置 |
| ChannelApiConfigs | channel_migrate_interface_gray | 渠道迁移灰度配置 |

---

## 相关文档

- [系统概览](overview.md) - SLA 承诺
- [技术架构](technical-architecture.md) - 技术选型
- [编码基线](coding-baseline.md) - 代码规范