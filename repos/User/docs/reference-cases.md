# 参考案例

> **维度 2.8**：典型实现、最佳实践
>
> **本文档职责**：描述"怎么参考实现"——选取本系统最具特色的实现案例，标注关键点
>
> **不在本文档范围**：通用编码模式 → `../../standards/coding.md`；功能文档 → `docs/current/`

---

## 案例一：双写迁移机制

### 背景

用户系统正在迁移至 userauth 系统，需要实现平滑过渡，保证新老逻辑数据一致。

### 关键代码

**查询双读**（WeixinUserLoginService.java）：

```java
// user/src/main/java/cn/caijiajia/user/service/WeixinUserLoginService.java

public UserVo getHbUserInfo(String unionId) {
    return DoubleReaderUtils.doubleReaderReturnObject(
        () -> 老逻辑_查本库(unionId),           // 开关=0 执行
        () -> weixinUserLoginThirdPartyService.getHbUserInfo(unionId),  // 开关=1 执行
        switchConfig.getUserThirdUserAppBindLoginCheck()  // 路由开关
    );
}
```

**写操作双写**（WeixinUserLoginService.java）：

```java
// user/src/main/java/cn/caijiajia/user/service/WeixinUserLoginService.java

public void bindInRegister(String uid, String unionId, WeixinRegisterReq req) {
    DoubleWriterUtils.doubleWriterNoReturn(
        () -> 老逻辑_写本库(uid, unionId, req),  // 开关=0 执行
        () -> weixinUserLoginThirdPartyService.bindInRegister(uid, unionId, req),  // 开关=1 执行
        switchConfig.getUserThirdUserAppBindLoginDoubleWriter()  // 路由开关
    );
}
```

### 开关值含义

| 开关值 | 查询行为 | 写操作行为 |
|--------|---------|-----------|
| 0 | 老逻辑（查本库） | 只写老表 |
| 2 | 空跑对比（查本库 + 查新库，对比结果） | 双写（写本库 + 写新库） |
| 1 | 新逻辑（查 userauth） | 只写新表 |

### 关键点

1. **空跑优先**：切换到新逻辑前，必须先空跑对比，确认新老逻辑结果一致
2. **渐进切换**：0 → 2 → 1，不能直接跳到 1
3. **异常处理**：空跑时新老逻辑异常都记录，不影响主流程

---

## 案例二：多数据源路由

### 背景

本项目部署在三个应用中（user、zhxuser、xduser），需要根据用户 uid 路由到对应数据源。

### 关键代码

**数据源设置**（UserController.java）：

```java
// user/src/main/java/cn/caijiajia/user/controller/UserController.java

@GetMapping("/getUserInfo")
public UserVo getUserInfo(@RequestParam String uid) {
    DataSourceUtil.setDataSourceByUserId(uid);  // 根据 uid 路由数据源
    return userService.getUserInfo(uid);
}
```

### 数据源配置

```properties
# application.properties

# huanbei 数据源（默认）
caijiajia.db.databases[0].dataSource.beanName=dataSourceHuanbei
caijiajia.db.databases[0].routing.key=huanbei
caijiajia.db.databases[0].routing.default=true

# lanshan 数据源
caijiajia.db.databases[1].dataSource.beanName=dataSourceLanshan
caijiajia.db.databases[1].routing.key=lanshan
caijiajia.db.databases[1].routing.default=false
```

### 关键点

1. **路由时机**：查询/操作用户数据前，必须先设置数据源
2. **默认数据源**：未设置时使用 huanbei 数据源
3. **uid 路由**：根据 uid 前缀或哈希值路由到对应数据源

---

## 案例三：手机号后缀清洗

### 背景

历史注销或更换手机号的用户，手机号可能带 `_1`、`_2` 等后缀，需要清洗后返回给调用方。

### 关键代码

**清洗工具**（MobileUtil.java）：

```java
// user/src/main/java/cn/caijiajia/user/utils/MobileUtil.java

public static String mobileRemoveSuffix(String mobile) {
    if (mobile == null) return null;
    // 移除 _1、_2、_3 等后缀
    return mobile.replaceAll("_\\d+$", "");
}
```

**使用场景**（UserService.java）：

```java
// user/src/main/java/cn/caijiajia/user/service/UserService.java

public UserVo getUserInfo(String uid) {
    User user = userDao.findOneByUid(uid);
    if (user == null) {
        throw new CjjClientException(ErrorCodes.ERR_USER_NOT_EXISTS, ErrorMsgs.ERR_USER_NOT_EXISTS);
    }
    UserVo userVo = dozerMapper.map(user, UserVo.class);
    // 清洗手机号后缀
    userVo.setMobile(MobileUtil.mobileRemoveSuffix(user.getMobile()));
    return userVo;
}
```

### 关键点

1. **清洗时机**：查询返回前，必须清洗手机号
2. **历史数据**：仅历史数据有后缀，新数据无后缀
3. **不影响存储**：清洗仅在返回层，数据库数据不修改

---

## 案例四：DAO 代理层

### 背景

user / user_registry 表历史数据有特殊处理需求（状态转换、手机号后缀），不能直接读写 Mapper。

### 代理层结构

```
UserDao（实际 DAO）
  ↑
UserDaoMobileProxy（手机号后缀查询代理）
  ↑
UserService（调用代理）
```

### 关键代码

**状态转换代理**（UserRegistryDaoWithStatusConvert.java）：

```java
// user/src/main/java/cn/caijiajia/user/dao/UserRegistryDaoWithStatusConvert.java

public UserRegistry findOneByUid(String uid) {
    UserRegistry registry = userRegistryDao.findOneByUid(uid);
    if (registry != null) {
        // 状态转换：空字符串 → NORMAL
        if (registry.getStatus() == null || registry.getStatus().isEmpty()) {
            registry.setStatus(Meta.Status.NORMAL);
        }
    }
    return registry;
}
```

### 关键点

1. **两层代理**：状态转换代理 + 手机号后缀查询代理
2. **不能直接读写 Mapper**：必须通过代理层
3. **历史兼容**：代理层处理历史数据，新数据无需转换

---

## 功能文档参考

以下功能已在 `docs/current/` 中详细记录，可直接引用：

| 功能 | 功能文档 | 说明 |
|------|---------|------|
| 微信登录绑定 | [微信登录](current/微信登录.md) | 微信 unionId 查询、绑定、注册、解绑完整流程 |
| 用户信息查询 | [用户信息查询](current/用户信息查询.md) | uid 查询用户基本信息流程 |
| 推荐位开关 | [推荐位开关](current/推荐位开关.md) | 用户个性化推荐位开关管理 |

---

## 常见问题

### Q1：双写切换顺序？

**答案**：0（老逻辑）→ 2（空跑对比）→ 1（新逻辑）。必须先空跑确认结果一致，再切换新逻辑。

### Q2：忘记设置数据源会怎样？

**答案**：使用默认数据源 huanbei，可能导致查询到错误数据源的数据。

### Q3：手机号有后缀是否需要修改数据库？

**答案**：不需要。仅在查询返回层清洗，数据库数据保持不变。

---

## 相关文档

- [微信登录](current/微信登录.md) - 微信绑定详细流程
- [技术架构](technical-architecture.md) - 双写迁移架构设计
- [编码基线](coding-baseline.md) - 双写工具使用规范