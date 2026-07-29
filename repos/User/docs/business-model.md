# 业务模型

> **维度 2.4**：领域模型、状态机、业务规则
>
> **本文档职责**：描述"业务怎么流转"——核心实体、状态变迁、业务规则表、业务流程全景
>
> **不在本文档范围**：数据库表结构 → `data-relationships.md`；API 接口 → `docs/current/` 功能文档

---

## 核心领域模型

### 领域模型 ER 图

```mermaid
erDiagram
    User ||--o| UserWeixinInfo : "微信绑定"
    User ||--o| UserExtendInfo : "扩展信息"
    User ||--o| Session : "会话"
    User ||--o| UserRegistry : "注册记录"
    User ||--o| UserAuthorizedDevice : "授权设备"
    User ||--o{ ThirdPartyPlatformUser : "三方平台绑定"
    User ||--o{ UserBindThirdPartyPlatformUser : "三方绑定关系"
    
    User {
        string uid PK
        string mobile "手机号"
        string nickname "昵称"
        string avatar "头像"
        Meta.Status status "状态"
        Date createdAt "注册时间"
        Date firstLoginAt "首次登录时间"
    }
    
    UserWeixinInfo {
        int id PK
        string uid FK
        string openId "微信 openId"
        string unionId "微信 unionId"
        boolean bindStatus "绑定状态"
        Date bindAt "绑定时间"
    }
    
    UserExtendInfo {
        string uid PK
        string recommendSwitch "推荐位开关 ON/OFF"
    }
    
    Session {
        string uid FK
        string sessionId "会话 ID"
        Date expireAt "过期时间"
    }
    
    UserRegistry {
        string uid FK
        string mobile "手机号"
        Meta.Status status "状态"
    }
    
    ThirdPartyPlatformUser {
        int id PK
        string platformType "平台类型"
        string platformUserId "平台用户 ID"
        string uid FK
    }
```

---

## 核心实体

### User（用户主表）

**实体定义**：`user/src/main/java/cn/caijiajia/user/domain/User.java`

**属性**：

| 属性 | 类型 | 说明 | 业务规则 |
|------|------|------|---------|
| uid | String | 用户唯一标识 | 系统生成，全局唯一 |
| mobile | String | 手机号 | 历史数据可能带 `_1`、`_2` 后缀，需清洗 |
| nickname | String | 昵称 | 可选，用户自定义 |
| avatar | String | 头像 URL | 可选 |
| status | Meta.Status | 用户状态 | 空字符串为正常（历史数据） |
| firstLoginAt | Date | 首次登录时间 | 注册后首次登录时记录 |
| brPaySetFlag | Integer | 便民支付设置标记 | 待补充 |
| email | String | 邮箱 | 可选 |

**生命周期**：
```
注册 → 正常使用 → 注销/锁定
```

---

### UserWeixinInfo（微信绑定信息）

**实体定义**：`user/src/main/java/cn/caijiajia/user/domain/UserWeixinInfo.java`

**属性**：

| 属性 | 类型 | 说明 | 业务规则 |
|------|------|------|---------|
| id | Integer | 主键 | 自增 |
| uid | String | 用户 UID | 外键 |
| openId | String | 微信 openId | 微信平台分配 |
| unionId | String | 微信 unionId | 微信平台分配，跨应用唯一 |
| userInfo | String | 注册时微信用户信息 | JSON 格式 |
| bindStatus | Boolean | 绑定状态 | true=已绑定，false=已解绑 |
| bindAt | Date | 绑定时间 | 绑定成功时记录 |

**生命周期**：
```
微信注册 → 绑定成功（bindStatus=true） → 解绑（bindStatus=false） → 重新激活
```

---

### Session（会话）

**实体定义**：`user/src/main/java/cn/caijiajia/user/domain/Session.java`

**属性**：

| 属性 | 类型 | 说明 |
|------|------|------|
| uid | String | 用户 UID |
| sessionId | String | 会话 ID |
| expireAt | Date | 过期时间 |

---

### UserExtendInfo（用户扩展信息）

**实体定义**：`user/src/main/java/cn/caijiajia/user/domain/UserExtendInfo.java`

**属性**：

| 属性 | 类型 | 说明 | 业务规则 |
|------|------|------|---------|
| uid | String | 用户 UID | 外键 |
| recommendSwitch | String | 推荐位开关 | `ON` / `OFF` |

---

## 状态机

### 用户状态（Meta.Status）

**状态定义**：

| 状态值 | 说明 | 备注 |
|--------|------|------|
| 空字符串 "" | 正常 | 历史数据 |
| NORMAL | 正常 | 新数据 |
| LOCKED | 锁定 | 异常状态 |
| DELETED | 已注销 | 用户主动注销 |

**状态流转图**：

```mermaid
stateDiagram-v2
    [*] --> NORMAL: 用户注册
    NORMAL --> LOCKED: 异常锁定
    LOCKED --> NORMAL: 解锁
    NORMAL --> DELETED: 用户注销
    DELETED --> [*]
```

**历史数据兼容**：
- user / user_register 表中状态空字符串为正常状态（历史数据）
- 新数据逻辑已使用 `NORMAL` 状态
- 通过 `UserRegistryDaoWithStatusConvert` 代理进行状态转换

---

### 微信绑定状态（bindStatus）

**状态流转图**：

```mermaid
stateDiagram-v2
    [*] --> 已绑定: 微信注册/绑定成功
    已绑定 --> 已解绑: 解绑操作
    已解绑 --> 已绑定: 重新激活
```

---

## 业务规则

### 手机号规则

| 规则 | 说明 |
|------|------|
| 手机号后缀清洗 | 历史注销或更换手机号的用户，手机号可能带 `_1`、`_2` 等后缀，查询返回前通过 `MobileUtil.mobileRemoveSuffix` 清洗 |
| 手机号唯一性 | 同一手机号不能重复注册（新数据） |

### 微信绑定规则

| 规则 | 说明 |
|------|------|
| 绑定唯一性 | 同一 uid + unionId 只能有一条 bindStatus=true 的记录 |
| 重复注册拦截 | 若 uid+unionId 绑定记录已存在且 bindStatus=true，抛出 ERR_WEIXIN_REGISTER 异常 |
| 解绑操作 | 将该 uid 下所有 user_weixin_info 记录的 bindStatus 设为 false |

### 会话校验规则

| 规则 | 说明 |
|------|------|
| 会话有效性 | 解绑等操作需校验会话，调用 UserService.verifySession |
| ThreadLocal 获取 | uid 和 sessionId 从 ParameterThreadLocal 获取 |

---

## 业务流程

> 以下为系统级业务流程全景，详细接口流程见功能文档 `docs/current/`。

### 用户注册流程

```mermaid
flowchart TD
    A([用户注册请求]) --> B[参数校验]
    B --> C[查询手机号是否已存在]
    C --> D{用户是否存在?}
    D -->|不存在| E[生成 uid]
    D -->|已存在| F[返回已注册用户]
    E --> G[创建 user 记录]
    G --> H[创建 user_registry 记录]
    H --> I[发布注册事件 RegisterEvent]
    I --> J([响应: UserVo])
    F --> J
```

### 微信登录绑定流程

详见 [微信登录](current/微信登录.md)

```mermaid
flowchart TD
    A([微信注册请求]) --> B[参数校验 mobile/openId/unionId]
    B --> C[查询手机号对应用户]
    C --> D{用户是否存在?}
    D -->|不存在| E[注册新用户]
    D -->|已存在| F[使用已有 uid]
    E --> G[绑定微信]
    F --> G
    G --> H[DoubleWriterUtils 双写]
    H --> I{检查绑定记录}
    I -->|不存在| J[INSERT user_weixin_info]
    I -->|存在且 bindStatus=true| ERR[抛出 ERR_WEIXIN_REGISTER]
    I -->|存在且 bindStatus=false| K[UPDATE 重新激活]
    J --> L[清洗手机号后缀]
    K --> L
    L --> M([响应: UserVo])
```

### 用户信息查询流程

详见 [用户信息查询](current/用户信息查询.md)

```mermaid
flowchart TD
    A([GET /user/getUserInfo?uid=xxx]) --> B[DataSourceUtil.setDataSourceByUserId 路由数据源]
    B --> C[UserService.getUserInfo]
    C --> D[userDao.findOneByUid]
    D --> E[(user 表查询)]
    E --> F{用户是否存在?}
    F -->|不存在| ERR[抛出 ERR_USER_NOT_EXISTS]
    F -->|存在| G[dozerMapper.map to UserVo]
    G --> H[StatusAvailableUtil.userStatusIsAvailable 设置 userAvailable]
    H --> I[MobileUtil.mobileRemoveSuffix 清洗手机号后缀]
    I --> J([响应: UserVo])
```

---

## 领域事件

### RegisterEvent（用户注册事件）

**事件定义**：`user/src/main/java/cn/caijiajia/user/event/RegisterEvent.java`

**发布时机**：用户注册成功后

**消费者**：下游系统订阅，用于初始化用户相关数据

---

### 修改手机号消息

**消息消费**：通过 `MsgQueueConsumer` 消费修改手机号消息

**开关控制**：`SwitchConfig.receiveChangeMobileMsg`（默认值 0）

---

## 相关文档

- [数据关系](data-relationships.md) - 表结构、数据字典
- [微信登录](current/微信登录.md) - 微信绑定详细流程
- [用户信息查询](current/用户信息查询.md) - 用户查询详细流程
- [推荐位开关](current/推荐位开关.md) - 推荐位开关详细流程