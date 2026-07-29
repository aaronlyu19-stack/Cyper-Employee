# 系统结构

> **维度 2.2**：模块划分、包结构、代码组织
>
> **本文档职责**：描述"代码在哪"——模块目录、包层级、依赖关系
>
> **不在本文档范围**：架构模式和调用链 → `technical-architecture.md`；编码规范 → `coding-baseline.md`

---

## 模块划分

### 整体架构

```
customercenter-parent
├── customercenter-bootstrap      # 项目启动包（主应用入口）
├── customercenter-api            # 多主体项目启动包
├── customercenter                # 核心业务模块（客户 + 银行卡）
├── customercenter-operation      # 运营管理模块
├── customercenter-base           # 基础模块（公共工具 + OpenAPI）
├── customercenter-common         # 公共 DTO/VO/常量/枚举
├── customercenter-feignclient    # Feign 客户端接口 + SDK
├── customercenter-template-sdk   # 模板 SDK
└── customercenter-migration      # 数据迁移模块（已注释，不参与构建）
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| customercenter-bootstrap | 主应用入口，启动配置，ComponentScan | customercenter, customercenter-operation, customercenter-base |
| customercenter-api | 多主体（小贷/中禾信）启动入口 | customercenter, customercenter-operation, customercenter-base |
| customercenter | 客户管理 + 银行卡管理核心业务 | customercenter-base, customercenter-common |
| customercenter-operation | 运营管理（注销、模板、视图、审计） | customercenter-base, customercenter-common, customercenter |
| customercenter-base | 公共工具类、OpenAPI 服务、分片算法 | customercenter-common |
| customercenter-common | DTO/VO/枚举/常量/校验器（纯定义，无业务逻辑） | 无内部依赖 |
| customercenter-feignclient | 对外 Feign 接口定义 + SDK 代理 | customercenter-common |
| customercenter-template-sdk | 模板能力 SDK | customercenter-common |
| customercenter-migration | 历史数据迁移（已停用） | customercenter-base |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 数据访问层命名 | `dao/` | `repository/` + `mapper/` | Repository 封装 Mapper，Service 禁止直接调用 Mapper |
| 实体类命名 | `entity/` | `po/` | 历史约定，PO（Persistent Object）命名 |
| 业务对象 | `dto/` | `bo/` | 使用 BO（Business Object）区分 Service 层内部对象 |
| 从库读取 | 无 | `slavemapper/` + `slaverepository/` | 读写分离，从库独立 Mapper 包 |
| 号码服务分片 | 无 | `customer/contact/mapper/` | ShardingSphere 分片表独立 Mapper，使用独立事务管理器 |

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#架构模式)

---

## 核心模块说明

### customercenter（核心业务模块）

**职责**：客户全生命周期管理 + 银行卡管理

**包结构**：

```
cn.caijiajia.customercenter
├── customer/                     # 客户业务域
│   ├── controller/               # REST 接口（7 个 Controller）
│   ├── service/                  # 业务逻辑
│   ├── repository/               # 数据访问（封装 Mapper）
│   ├── mapper/                   # MyBatis Mapper（主库）
│   ├── slavemapper/              # MyBatis Mapper（从库）
│   ├── slaverepository/          # 从库 Repository
│   ├── po/                       # 持久化对象
│   ├── producer/                 # RabbitMQ 消息生产者
│   ├── verify/                   # 校验链
│   │   └── items/                # 校验项实现
│   ├── enums/                    # 业务枚举
│   ├── configuration/            # 模块配置（@AppConf）
│   ├── feignclient/              # 外部 Feign 调用
│   ├── contact/                  # 号码服务（ShardingSphere 分片）
│   │   └── mapper/               # 分片表 Mapper
│   ├── datafix/                  # 数据修复
│   │   └── check/                # 数据校验
│   └── util/                     # 工具类
├── card/                         # 银行卡业务域
│   ├── controller/               # REST 接口（3 个 Controller）
│   ├── service/                  # 业务逻辑
│   ├── repository/               # 数据访问
│   ├── mapper/                   # MyBatis Mapper
│   ├── po/                       # 持久化对象
│   ├── bo/                       # 业务对象
│   ├── producer/                 # 消息生产者
│   ├── consumer/                 # 消息消费者
│   └── configuration/            # 模块配置
└── common/                       # 模块内公共
    ├── bizflow/                  # BizFlow 流程集成
    ├── apimonitor/               # API 监控
    ├── dataphin/                 # Dataphin 数据集成
    └── oss/                      # OSS 对象存储
```

**关键类**：
- `CustomerController` — 客户核心接口（18 个端点）
- `CardController` — 银行卡管理接口（13 个端点）
- `CustomerServiceImpl` — 客户核心业务逻辑
- `CustomerSnapshotService` — 分布式锁 + 变更快照
- `CustomerProducer` — 客户变更 MQ 消息发送
- `UidPreciseShardingAlgorithm` — 号码服务分片算法

---

### customercenter-operation（运营管理模块）

**职责**：运营后台功能（注销、模板管理、信息视图、审计日志）

**包结构**：

```
cn.caijiajia.customercenter.operation
├── controller/                   # REST 接口（6 个 Controller）
├── service/                      # 业务逻辑
│   ├── close/                    # 注销执行逻辑
│   ├── closecheck/               # 注销校验服务（8 个校验器）
│   └── maskRule/                 # 脱敏规则
├── repository/                   # 数据访问
├── mapper/                       # MyBatis Mapper
├── po/                           # 持久化对象
├── bo/                           # 业务对象
│   └── close/                    # 注销相关 BO
├── enums/                        # 枚举
├── constant/                     # 常量
├── configuration/                # 模块配置
├── job/                          # 定时任务
└── consumer/                     # 消息消费者
```

**关键类**：
- `CustomerOperationController` — 注销校验 + 执行
- `CustomerCloseService` — 注销核心逻辑（CompletableFuture 并发校验）
- `ViewDetailController` — 运营视图（九要素展示）
- `CustomerTemplateController` — 模板配置管理

---

### customercenter-base（基础模块）

**职责**：公共工具、OpenAPI 服务、全局异常处理、分片算法

**包结构**：

```
cn.caijiajia.customercenter.base
├── util/                         # 工具类（ResponseUtil、IdCardUtil 等）
├── service/                      # OpenAPI 服务
├── controlleradvice/             # 全局异常处理
├── configuration/                # 通用配置
├── algorithm/                    # 分片算法
├── annotations/                  # 自定义注解
├── aspect/                       # AOP 切面
├── constants/                    # 常量
├── mapper/                       # 基础表 Mapper
├── repository/                   # 基础表 Repository
└── po/                           # 基础表 PO（SystemConfig、CustomerTemplate）
```

---

### customercenter-common（公共定义模块）

**职责**：跨模块共享的 DTO/VO/枚举/常量/校验器

**包结构**：

```
cn.caijiajia
├── customercenter/base/          # 客户相关公共定义
│   ├── vo/                       # 值对象
│   ├── msg/                      # 消息体定义
│   └── enums/                    # 枚举（SceneEnum、CustomerInfoType 等）
├── card/common/                  # 银行卡相关公共定义
│   └── constant/                 # 常量
└── customeroperation/common/     # 运营相关公共定义
    ├── req/                      # 请求 DTO
    ├── resp/                     # 响应 DTO
    │   ├── view/                 # 视图响应
    │   └── base/                 # 基础响应
    ├── vo/                       # 值对象
    ├── enums/                    # 枚举
    └── validator/                # 校验器
```

---

### customercenter-feignclient（Feign 客户端）

**职责**：对外暴露的 Feign 接口定义 + SDK 代理

**包结构**：

```
cn.caijiajia.customercenter
├── feignclient/                  # Feign 接口定义（12 个 FeignClient）
└── sdk/                          # SDK 代理（封装 Feign 调用）
    ├── config/                   # SDK 配置
    └── logmonitor/               # 日志监控
```

**对外接口**：
- `CustomerFeignClient` — 客户信息查询/创建/更新（14 个方法）
- `CustomerCardFeignClient` — 银行卡操作
- `CustomerContactFeignClient` — 联系人管理
- `CustomerContactCollectionFeignClient` — 号码服务
- `CustomerOperationFeignClient` — 注销操作
- `CustomerOpenApiFeignClient` — 开放 API
- `CustomerParseAddressInfoFeignClient` — 地址解析
- `DistrictCodeFeignClient` — 行政区划
- `CustomerSupplementFeignClient` — 补件
- `CustomerPropertyFeignClient` — 资产信息
- `CustomerViewFeignClient` — 运营视图
- `AppnameFeignClient` — 应用名查询

---

## 依赖关系图

```mermaid
graph TB
    bootstrap[customercenter-bootstrap] --> core[customercenter]
    bootstrap --> operation[customercenter-operation]
    bootstrap --> base[customercenter-base]
    
    api[customercenter-api] --> core
    api --> operation
    api --> base
    
    core --> base
    core --> common[customercenter-common]
    
    operation --> base
    operation --> common
    operation --> core
    
    base --> common
    
    feignclient[customercenter-feignclient] --> common
    sdk[customercenter-template-sdk] --> common
    
    style bootstrap fill:#e1f5fe
    style api fill:#e1f5fe
    style core fill:#fff3e0
    style operation fill:#fff3e0
    style base fill:#e8f5e9
    style common fill:#f3e5f5
    style feignclient fill:#fce4ec
    style sdk fill:#fce4ec
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **Service 层禁止直接使用 Mapper**，必须通过 Repository 封装数据访问
- **客户域和银行卡域在同一模块内按包隔离**（`customer/` 和 `card/`），各自拥有完整的 controller → service → repository → mapper 分层
- **号码服务使用独立的 ShardingSphere 数据源**，Mapper 放在 `customer/contact/mapper/` 包下，使用独立的事务管理器
- **从库查询使用独立的 slavemapper + slaverepository 包**，与主库 Mapper 物理隔离

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格
