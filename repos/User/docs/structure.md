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
User (user-parent)
├── user-common          # 公共模块：常量、枚举、工具类、BO/VO/DTO
├── user-feignclient     # Feign 客户端模块：对外暴露的接口定义
├── user                 # 主模块：核心业务实现
└── user-audit-log-starter  # 审计日志 Starter：操作日志记录组件
```

### 模块职责

| 模块 | 职责 | 依赖关系 |
|------|------|---------|
| user-common | 公共常量、枚举、工具类、业务对象（BO/VO/DTO）、错误码定义 | 无依赖 |
| user-feignclient | 对外暴露的 Feign 接口定义，供其他系统调用 | 依赖 user-common |
| user | 核心业务实现：Controller、Service、DAO、Mapper、Domain | 依赖 user-common、user-feignclient、user-audit-log-starter |
| user-audit-log-starter | 审计日志自动记录组件，基于 Spring Boot Starter | 无依赖 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](../../standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 多渠道子模块 | 单一业务包 | zhx / xd / channeluser 子包 | 多渠道隔离部署，代码复用 |
| 代理 DAO 层 | 直接 Mapper | UserDaoMobileProxy / UserRegistryDaoWithStatusConvert | 历史数据兼容（手机号后缀、状态转换） |

### user 模块包结构

```
user/src/main/java/cn/caijiajia/user
├── controller/          # 接口层（30 个 Controller）
│   └── mgr/             # 管理后台接口
├── service/             # 业务层（87 个 Service）
│   ├── doublewrite/     # 双写迁移实现
│   ├── dataMigration/   # 数据迁移处理
│   ├── push/            # 推送服务
│   ├── userBasicV2/     # V2 版本用户基础服务
│   └── mgr/             # 管理后台服务
├── dao/                 # 数据访问层（带代理）
│   ├── UserDao.java
│   ├── UserDaoMobileProxy.java        # 手机号后缀查询代理
│   ├── UserRegistryDaoWithStatusConvert.java  # 状态转换代理
│   └── UserNewLogicConvert.java       # 新逻辑转换
├── mapper/              # MyBatis Mapper 接口
├── domain/              # 实体类（50 个 Entity）
├── configuration/       # 配置类
│   ├── Configs.java     # 业务配置（@AppConf）
│   └── SwitchConfig.java # 开关配置（@SwitchConf）
├── constants/           # 常量、枚举
├── utils/               # 工具类
│   ├── doubleWriter/    # 双写工具（DoubleReaderUtils/DoubleWriterUtils）
│   └── parallel/        # 并行处理工具
├── bo/                  # 业务对象
├── form/                # 表单对象
├── aop/                 # 切面
├── producer/            # MQ 消息生产者
│   └── msg/             # 消息体定义
├── job/                 # 定时任务
├── feignDelegate/       # Feign 委托（6 个 FeignClient）
├── runner/              # 启动 Runner
├── zhx/                 # 中禾信渠道子模块（独立包结构）
│   ├── controller/
│   ├── service/
│   ├── dao/
│   ├── mapper/
│   ├── domain/
│   └── job/
├── xd/                  # 另一渠道子模块（独立包结构）
│   ├── controller/
│   ├── service/
│   ├── dao/
│   ├── mapper/
│   └── domain/
└── channeluser/         # 渠道用户子模块
    ├── controller/
    ├── service/
    ├── dao/
    ├── domain/
    └── migration/       # 数据迁移相关
```

### 分层职责

> 各层的职责定义与禁止事项见 [技术架构 - 分层架构](technical-architecture.md#1-分层架构)

---

## 核心模块说明

### user-common 模块

**职责**：公共基础设施，提供常量、枚举、工具类、业务对象定义。

**关键类**：
- `Meta.java` - 状态枚举、常量定义
- `ErrorCodes.java` / `ErrorMsgs.java` - 错误码定义

---

### user-feignclient 模块

**职责**：对外暴露的 Feign 接口定义，供其他系统调用。

**对外接口**：
- `UserFeignClient` - 用户信息查询接口

---

### user 模块

**职责**：核心业务实现，包含用户注册、登录、信息管理、微信绑定等完整业务逻辑。

**关键类**：
- `UserController.java` - 用户信息查询、更新接口
- `UserService.java` - 用户业务核心服务（4000+ 行）
- `WeixinLoginController.java` - 微信登录绑定接口
- `WeixinUserLoginService.java` - 微信登录业务逻辑
- `RecommendController.java` - 推荐位开关接口
- `UserDao.java` - 用户数据访问
- `User.java` / `UserWeixinInfo.java` - 用户实体

**特殊设计**：
- DAO 代理层：`UserDaoMobileProxy`（手机号后缀兼容）、`UserRegistryDaoWithStatusConvert`（状态转换）
- 双写工具：`DoubleReaderUtils` / `DoubleWriterUtils`（迁移至 userauth 系统的对比/双写）

---

### zhx / xd / channeluser 子模块

**职责**：多渠道用户隔离，每个渠道独立 Controller/Service/DAO/Domain，复用主模块公共代码。

**设计原因**：
- 本项目部署在三个应用中（user、zhxuser、xduser）
- 不同渠道用户数据隔离，但业务逻辑相似
- 通过包隔离而非模块隔离，减少代码重复

---

## 依赖关系图

```mermaid
graph TB
    subgraph user模块
        Controller[Controller层]
        Service[Service层]
        DAO[DAO层 + 代理]
        Mapper[Mapper层]
        Domain[Domain实体]
    end
    
    subgraph 公共模块
        Common[user-common]
        FeignClient[user-feignclient]
    end
    
    subgraph 外部系统
        Userauth[userauth - 双写目标]
        Wxgateway[wxgateway - 微信网关]
        Vcode[vcode - 验证码]
        Deviceinfo[deviceinfo - 设备信息]
        Others[其他 FeignClient]
    end
    
    Controller --> Service
    Service --> DAO
    DAO --> Mapper
    Mapper --> Domain
    
    Service --> FeignDelegate
    FeignDelegate --> Userauth
    FeignDelegate --> Wxgateway
    FeignDelegate --> Others
    
    Controller --> Common
    Service --> Common
    Domain --> Common
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](../../standards/coding.md)。以下仅列出本系统特有的组织规则。

- **渠道隔离原则**：zhx / xd / channeluser 子包独立维护，尽可能保证渠道代码与其他代码隔离
- **DAO 代理原则**：user / user_registry 表不能直接读写 Mapper，需通过两层代理（状态转换 + 下划线后缀查询转换）
- **多数据源路由**：通过 `DataSourceUtil.setDataSourceByUserId` 路由到对应数据源（huanbei / lanshan）

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格