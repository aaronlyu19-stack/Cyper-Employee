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
loancore/                          # 仓库根目录
├── cls-base/                      # DDD 核心领域层（借据、期供基础模型）
├── cls-param/                     # DDD 参数领域层（产品、枚举、参数定义）
├── cls-own/                       # DDD 资方领域层（资金归属、批量处理）
├── loancore/                      # 旧核心服务（O 系统，service name: loancore）
├── loancoreapi/                   # 新核心服务（标准化接口，service name: xdloancore）
├── loancoreopr/                   # 运营管理服务（service name: loancoreopr）
├── loancorejob/                   # 批量任务服务
├── loancore-common/               # 公共类型（枚举、常量、DTO）
├── loancore-component/            # 业务组件层（Service、Processor、Config）
├── loancore-dal/                  # 数据访问层（DAO、Entity、PO）
├── loancore-function/             # 函数库（算费、枚举工具）
├── loancore-config/               # 产品/参数配置服务
├── loancore-parameter/            # 参数状态管理
├── loancore-parameter-client/     # 参数服务客户端
├── loancore-springbatch/          # Spring Batch 基础设施
├── loancore-loancorebatch/        # 日切、对账等批量 Job 定义
├── loancore-feignclient/          # loancore 服务 FeignClient（供外部调用）
├── loancoreapi-feignclient/       # xdloancore 服务 FeignClient（供外部调用）
├── loancoreopr-feignclient/       # loancoreopr 服务 FeignClient（供外部调用）
└── loancoreapi-test/              # 测试模块
```

### 模块职责

| 模块 | 职责 | 层级 |
|------|------|------|
| **cls-base** | 借据/期供核心领域模型、DDD 基础设施（Repository、Entity） | 领域层 |
| **cls-param** | 产品参数定义、100+ 枚举类型、业务规则参数 | 领域层 |
| **cls-own** | 资方归属逻辑、批量处理框架、数据迁移 | 领域层 |
| **loancore-common** | 公共枚举（LoanStatus、TermStatus 等）、DTO、常量 | 公共层 |
| **loancore-dal** | JPA Entity + MyBatis PO 双模式数据访问 | 数据访问层 |
| **loancore-component** | 业务 Service、处理器策略、配置 Bean | 业务逻辑层 |
| **loancore-function** | 费用计算函数、工具类 | 工具层 |
| **loancore-config** | 产品配置、贷款配置服务 | 配置层 |
| **loancore** | 旧核心服务入口（Controller → cls-base DDD 调用） | 应用层 |
| **loancoreapi** | 新核心服务入口（Controller → loancore-component） | 应用层 |
| **loancoreopr** | 运营后台接口（五级分类、账单日、参数审批） | 应用层 |
| **loancorejob** | 批量任务调度入口 | 应用层 |
| **loancore-loancorebatch** | Spring Batch Job 定义（日切、对账） | 批量层 |
| **loancore-feignclient** | loancore 服务 Feign 接口定义 | 接口契约 |
| **loancoreapi-feignclient** | xdloancore 服务 Feign 接口定义 | 接口契约 |

---

## 包结构

### 标准分层

> 部门标准模块划分和包结构见 [标准工程结构](standards/project-structure.md)。以下仅列出本系统与标准的**差异**。

| 差异点 | 标准 | 本系统 | 原因 |
|--------|------|--------|------|
| 领域层 | 无独立领域模块 | cls-base/cls-param/cls-own 独立 Maven 模块 | 旧 DDD 架构遗留，领域模型需跨服务共享 |
| Controller 包 | `*.controller` 子包 | 旧服务平铺在 `cn.sunline` 根包 | 旧架构遗留，新服务已规范 |
| 数据访问 | 单一 ORM | JPA + MyBatis 双模式并存 | JPA 用于 DDD 模型，MyBatis 用于复杂查询 |
| Feign 模块 | 1 个 feignclient | 3 个 feignclient 模块 | 3 个可部署服务各自暴露 Feign 接口 |

### loancore（旧服务）

```
cn.sunline
├── WithdrawContoller              # 控制器（平铺，无 controller 子包）
├── RepayController
├── AccountController
├── ...（30+ Controller）
└── cls.base                       # DDD 领域
    ├── facility                   # 应用服务
    ├── infrastructure             # 基础设施（Repository 实现）
    └── definition                 # 领域定义（接口、值对象）
```

### loancoreapi（新服务）

```
cn.caijiajia.loancore
├── controller                     # 控制层
│   ├── AccountController
│   ├── LendController
│   ├── RepayController
│   ├── LoanController
│   └── ...
└── job                            # 任务调度
```

### loancore-component（业务逻辑层）

```
cn.caijiajia.loancore.component
├── config                         # 配置类（ProductConfig, ProcessorConfiguration）
├── processor                      # 业务处理器
├── service                        # 业务服务
├── mapper                         # 对象映射（MapStruct）
└── ...
```

### loancore-dal（数据访问层）

```
cn.caijiajia.loancore.dal
├── dao
│   ├── impl
│   │   ├── standard               # JPA 实现
│   │   │   ├── entity             # JPA Entity（@Entity + @Table）
│   │   │   └── repository         # JPA Repository
│   │   └── zhx                    # MyBatis 实现
│   │       ├── mapper             # MyBatis Mapper
│   │       └── po                 # MyBatis PO
│   └── ...
└── domain                         # 领域对象
```

### loancore-common（公共层）

```
cn.caijiajia.loancore.common
├── type                           # 枚举类型（LoanStatus, TermStatus, OrderStatus...）
├── req                            # 请求 DTO
├── resp                           # 响应 DTO
├── constant                       # 常量
└── util                           # 工具类
```

---

## 新旧架构并存

loancore 存在新旧两套架构并行运行：

| 维度 | 旧架构（loancore） | 新架构（loancoreapi） |
|------|-------------------|---------------------|
| **服务名** | loancore | xdloancore |
| **基础包** | cn.sunline | cn.caijiajia.loancore |
| **Controller 组织** | 平铺在根包下 | controller 子包 |
| **领域模型** | cls-base DDD（JPA） | loancore-component + loancore-dal |
| **数据访问** | JPA Repository | JPA + MyBatis 双模式 |
| **命名风格** | 三字母前缀（Tfd/Tfc/Tnq/Tnm） | RESTful 风格（/lend/income） |

**三字母前缀含义**：
- `Tfd` — Transaction Financial Debit（借方交易/放款）
- `Tfc` — Transaction Financial Credit（贷方交易/还款）
- `Tnq` — Transaction Non-financial Query（查询）
- `Tnm` — Transaction Non-financial Modify（修改）
- `Tfm` — Transaction Financial Modify（财务修改）
- `Tfb` — Transaction Financial Batch/Callback（回调）

---

## 依赖关系图

```mermaid
graph TB
    subgraph 应用服务层
        LC[loancore<br/>旧核心服务]
        LA[loancoreapi<br/>新核心服务]
        LO[loancoreopr<br/>运营服务]
        LJ[loancorejob<br/>批量服务]
    end

    subgraph 业务逻辑层
        COMP[loancore-component<br/>业务组件]
        FUNC[loancore-function<br/>函数库]
        CFG[loancore-config<br/>配置服务]
    end

    subgraph DDD 领域层
        BASE[cls-base<br/>核心领域]
        PARAM[cls-param<br/>参数领域]
        OWN[cls-own<br/>资方领域]
    end

    subgraph 基础设施层
        DAL[loancore-dal<br/>数据访问]
        COMMON[loancore-common<br/>公共类型]
        BATCH[loancore-loancorebatch<br/>批量 Job]
        SB[loancore-springbatch<br/>Batch 基础设施]
    end

    subgraph 接口契约
        FC1[loancore-feignclient]
        FC2[loancoreapi-feignclient]
        FC3[loancoreopr-feignclient]
    end

    LC --> BASE
    LC --> PARAM
    LA --> COMP
    LA --> DAL
    LO --> COMP
    LJ --> BATCH
    COMP --> DAL
    COMP --> FUNC
    COMP --> CFG
    COMP --> COMMON
    BATCH --> SB
    BATCH --> DAL
    BASE --> PARAM
    OWN --> BASE
    DAL --> COMMON
```

---

## 代码组织原则

> 通用编码原则见 [编码规范](standards/coding.md)。以下仅列出本系统特有的组织规则。

- **新功能一律在新架构（loancoreapi + loancore-component）中开发**，旧 loancore 服务仅做维护
- **同一张表的 JPA Entity 和 MyBatis PO 必须同步维护**，新增/修改字段时两侧都要更新
- **DAO 接口（IXxxDao）统一在 loancore-dal 定义**，上层通过接口访问，不直接依赖 Repository 或 Mapper
- **Processor 注册必须在 ProcessorConfiguration 中完成**，否则不会被策略 Map 发现

---

## 相关文档

- [系统概览](overview.md) - 系统定位、核心能力
- [技术架构](technical-architecture.md) - 分层设计、技术选型
- [编码基线](coding-baseline.md) - 命名规范、代码风格
