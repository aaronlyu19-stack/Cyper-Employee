# Payment 支付系统 - 系统现状文档索引

## 📚 文档导航

### 1. 系统现状总览
📄 [payment_system_current_status.md](payment_system_current_status.md)

**内容概要**：
- 业务架构分析
- 数据模型分析
- 核心术语列表（40+ 术语）
- 技术架构分析
- 系统现状评估
- 优化建议

---

### 2. 业务架构图
📄 [mermaid/business_architecture.mmd](mermaid/business_architecture.mmd)

**内容概要**：
- Mermaid 业务架构图（纯图表文件）
- 外部系统依赖（7个系统）
- Payment 核心功能（5层架构）
- 支付渠道（4个渠道）
- 基础设施（5项）

---

### 3. 数据模型图
📄 [mermaid/data_model.mmd](mermaid/data_model.mmd)

**内容概要**：
- Mermaid ER 图（纯图表文件）
- 核心数据表（14张表）
- 表关系说明

**核心数据表**：
- 交易表：trans_log, trans_log_xd
- 账户表：account_info, account_trans
- 签约表：sign_contract, withhold_record
- 退款表：refund_log
- 配置表：pay_channel_config, biz_code_config, merchant_config
- CBS表：cbs_cnaps_info
- 还款表：credit_card_repay
- 同步表：fetch_config, sync_log

---

## 🎯 快速查找

### 按主题查找

#### 业务功能
- [支付流程](payment_system_current_status.md#231-支付模块)
- [账户管理](payment_system_current_status.md#232-账户管理模块)
- [退款流程](payment_system_current_status.md#233-退款模块)
- [签约代扣](payment_system_current_status.md#234-签约代扣模块)
- [信用卡还款](payment_system_current_status.md#235-信用卡还款模块)
- [CBS同步](payment_system_current_status.md#236-cbs联行号同步模块)

#### 技术架构
- [模块结构](payment_system_current_status.md#51-模块结构)
- [技术栈](payment_system_current_status.md#52-技术栈)
- [设计模式](payment_system_current_status.md#53-设计模式应用)
- [代码规范](payment_system_current_status.md#54-代码规范遵循)

#### 数据模型
- [交易表](mermaid/data_model.md#1-交易核心表)
- [账户表](mermaid/data_model.md#2-账户相关表)
- [签约表](mermaid/data_model.md#3-签约代扣表)
- [配置表](mermaid/data_model.md#5-配置表)

#### 术语查询
- [核心术语列表](payment_system_current_status.md#4-核心术语列表)

---

## 📊 文档统计

| 项目 | 数量 |
|------|------|
| 核心功能模块 | 7个 |
| 外部系统依赖 | 7个 |
| 支付渠道 | 4个 |
| Maven模块 | 10个 |
| 核心数据表 | 14张 |
| 核心术语 | 40+ 个 |
| 技术栈 | 12项 |
| 设计模式 | 5种 |

---

## 🔄 文档更新记录

| 版本 | 日期 | 更新内容 | 维护人 |
|------|------|---------|--------|
| v1.0 | 2026-02-03 | 初始版本，完成系统现状分析 | Payment Team |

---

## 📝 文档说明

### 文档目的
为 Payment 支付系统提供全面的现状分析文档，包括业务架构、数据模型、核心术语等，为系统优化、维护和新功能开发提供参考。

### 文档规范
- 遵循公司设计规范（design_rules.md）
- 遵循公司代码规范（code_rules.md）
- 业务架构图使用 Mermaid，核心功能背景色 #EED8B8，外部依赖背景色 #A6CCE9
- 数据模型图使用 Mermaid ER 图
- 核心术语使用 Markdown 表格

### 维护说明
- 系统架构变更时需同步更新文档
- 新增功能模块需补充到业务架构图
- 新增数据表需补充到数据模型图
- 新增术语需补充到核心术语列表

---

**文档版本**: v1.0
**创建日期**: 2026-02-03
**维护团队**: Payment Team
