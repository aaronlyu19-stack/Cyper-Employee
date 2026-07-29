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
| **系统名称** | 用户服务 / User |
| **负责团队** | 经营研发组 - 用户中心 |
| **技术负责人** | 见 `architecture/systems.md` |
| **代码仓库** | `JiShuBaoZhang/FuWuZuJian/User`（http://gitlab.caijj.net/JiShuBaoZhang/FuWuZuJian/User） |
| **部署环境** | 见 `architecture/environments.md` |

---

## 系统定位

**一句话描述**：用户主数据服务，管理用户账号、设备信息、会话状态，为信贷交易、账务、经营等下游系统提供用户身份认证和信息查询能力。

**核心职责**：
- 用户注册、登录、注销全生命周期管理
- 微信/小程序/公众号联合登录绑定
- 用户信息查询与更新（手机号、昵称、头像等）
- 会话管理与校验
- 用户扩展信息管理（推荐位开关等）

**不负责的范围**（边界）：
- 用户认证安全策略（由 `userauth` 系统负责）
- 设备信息采集与风控（由 `deviceinfo` 系统负责）
- 会员权益管理（由 `vipship` 系统负责）

---

## 核心能力

> 对外提供的服务接口清单见 [功能文档索引](README.md)

### 对外提供的服务

| 服务类别 | 主要接口 | 说明 |
|---------|---------|------|
| 用户信息查询 | `/user/getUserInfo` | 根据 uid 查询用户基本信息 |
| 微信登录绑定 | `/user/weixin/*` | 微信 unionId 查询、绑定、注册、解绑 |
| 推荐位开关 | `/user/recommend/switch` | 获取/设置用户个性化推荐位开关 |
| 用户注册 | `/user/register` | 手机号注册新用户 |

### 依赖的上游系统

| 上游系统 | 用途 | 调用方式 |
|---------|------|---------|
| userauth | 用户认证安全服务（双写迁移目标） | Feign |
| wxgateway | 微信网关服务 | Feign |
| vcode | 验证码服务 | Feign |
| deviceinfo | 设备信息服务 | Feign |
| card | 用户卡片服务 | Feign |
| passplus | 密码服务 | Feign |
| personas | 用户画像服务 | Feign |
| customercenter | 客户中心 | Feign |
| esign | 电子签章服务 | Feign |
| flowplus | 流程服务 | Feign |
| channelcoreconfig | 渠道配置服务 | Feign |
| riskbizcore | 风控业务核心 | Feign |

> 上游系统的超时约束、降级策略见 [约束 - 上游系统约束](constraints.md#上游系统约束)

---

## 技术栈

> 详细技术选型、版本、选型理由见 [技术架构](technical-architecture.md)

**一句话概述**：Java 17 / Spring Boot / MyBatis / MySQL / Redis / RabbitMQ

---

## 数据规模

| 指标 | 数值 |
|------|------|
| **日均请求量** | 待补充 |
| **核心表数据量** | user 表：待补充 |
| **存储容量** | 待补充 |
| **峰值 QPS** | 待补充 |

---

## 多服务部署

本仓库代码部署在三个独立应用中，通过多数据源路由实现数据隔离：

| 服务名 | 数据源 | 职责 |
|--------|--------|------|
| user | huanbei（默认） | 环倍用户服务，核心用户数据 |
| zhxuser | 待确认 | 中禾信用户服务 |
| xduser | 待确认 | 另一渠道用户服务 |

> 多数据源路由通过 `DataSourceUtil.setDataSourceByUserId` 实现，详见 [技术架构 - 数据访问](technical-architecture.md#数据访问)

---

## 相关文档

- [系统结构](structure.md) - 模块划分、包结构
- [技术架构](technical-architecture.md) - 分层设计、技术选型详情
- [业务模型](business-model.md) - 领域模型、状态机
- [编码基线](coding-baseline.md) - 代码规范、测试策略