# 系统概览

> **维度 2.1**：系统基本信息、职责边界、核心能力
>
> **本文档职责**：回答"系统是什么、做什么、边界在哪"，提供数据规模快照
>
> **不在本文档范围**：技术选型详情 → `technical-architecture.md`；模块/包结构 → `structure.md`

---

## 基本信息

| 项目 | 内容 |
|------|------|
| **系统名称** | 客户中心 / customercenter |
| **负责团队** | 信贷交易组 |
| **技术负责人** | 林选伟 |
| **代码仓库** | [customercenter](http://gitlab.caijj.net/yanfayibu/server-trade/customercenter) |
| **部署环境** | 见 [环境配置](../../architecture/environments.md) |

---

## 系统定位

**一句话描述**：信贷域客户主数据中心，管理客户（个人/企业）的全生命周期信息及银行卡数据，为授信、借贷、还款等业务提供统一的客户与银行卡服务。

**核心职责**：
- 客户信息管理：两阶段创建（预创建 + 实名创建）、信息更新、状态管理、注销
- 银行卡管理：绑卡/解绑、默认卡设置、卡BIN识别、实名卡认证、资方绑定关系
- 客户联系信息管理：联系人、手机号、地址、号码服务（通讯录采集）
- 客户辅助功能：年龄计算、敏感词检测、身份证校验、地址解析、行政区划、补件、客户属性
- 运营管理：客户注销（多系统校验）、模板配置（BPM 审批）、信息视图（脱敏）、敏感日志、黑名单
- 数据维护任务：号码服务修复、实名卡刷新、变更日志修复、影像刷新、数据一致性校验

**不负责的范围**（边界）：
- 不负责用户注册登录（由用户中心负责，客户信息在实名认证后才产生）
- 不负责风控决策和授信审批（仅提供客户数据支撑）
- 不负责交易和借还款流程（由交易引擎、借贷引擎等系统负责）
- 不负责影像存储和 OCR 识别（由 imagedata 系统负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| idaas | 身份认证服务（认证流程组件） | Feign |
| account | 账户服务 | Feign |
| vipship | 会员服务 | Feign |
| lendengine | 借贷引擎（贷中状态查询） | Feign |
| riskbizcore | 风控业务核心 | Feign |
| tradeorder | 交易订单服务 | Feign |
| user | 用户服务 | Feign |
| personas | 用户画像服务 | Feign |
| imagedata | 影像数据服务 | Feign |
| onemeta | 元数据服务 | Feign |
| divisioncode | 行政区划编码服务 | Feign |
| lbsdata | LBS 地理位置数据服务 | Feign |
| hivedata | 数仓数据服务 | Feign |
| accountbalance | 账户余额服务 | Feign |
| hbloandeal | 借贷交易服务 | Feign |
| listhub | 名单中心 | Feign |
| fundwall | 资方管理服务 | Feign |
| applycenter | 进件中心 | Feign |
| productportal | 产品门户 | Feign |
| loancoreapi | 借贷核心 API | Feign |
| loancore | 借贷核心 | Feign |
| accountingoperation | 记账运营 | Feign |
| infoconverter | 信息转换服务 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 17 / Spring Boot / MyBatis / MySQL（ShardingSphere 分片，号码服务 16 张分表） / Redis（缓存 + 分布式锁） / RabbitMQ + Kafka / MapStruct + ModelMapper

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **customer_contact_info（联系人表）** | ~2.89 亿行 |
| **card_change_log（卡操作记录）** | ~2.85 亿行 |
| **customer_mobile_info（手机号表）** | ~2.52 亿行 |
| **customer_address_info（地址表）** | ~2.46 亿行 |
| **customer_change_log（变更记录）** | ~1.90 亿行 |
| **customer_address_parse_info（地址解析）** | ~1.85 亿行 |
| **customer_no_mapping（uid/customerNo 映射）** | ~1.56 亿行 |
| **customer_channel_info（渠道信息）** | ~1.18 亿行 |
| **customer_education_info（教育信息）** | ~1.16 亿行 |
| **card_sign_contract_log（协议签署记录）** | ~1.16 亿行 |
| **customer_main_info（客户主表）** | ~1.05 亿行 |
| **card（银行卡主表）** | ~1.03 亿行 |
| **customer_hash（客户 Hash 表）** | ~9137 万行 |
| **customer_change_detail（变更明细）** | ~8163 万行 |
| **card_channel（卡渠道关系）** | ~7634 万行 |
| **customer_err_tag_record（异常标签）** | ~6306 万行 |
| **customer_contact_collection（号码服务分片表）** | ~6.56 亿行（16 张分表） |
| **customer_work_info（工作信息）** | ~3725 万行 |

---

## 多服务部署

| 服务名 | 模块 | 职责 |
|--------|------|------|
| customercenter | customercenter-bootstrap | 主服务，处理客户、银行卡、联系人等核心业务 |
| customercenter-api | customercenter-api | 多主体 API 服务，独立启动包 |

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略
