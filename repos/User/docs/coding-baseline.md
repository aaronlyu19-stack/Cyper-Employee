# 编码基线

> **维度 2.7**：本系统个性化编码规范
>
> **本文档职责**：描述"本系统怎么写代码"——与部门标准的差异、公共组件使用、特有工具类
>
> **不在本文档范围**：部门通用编码规范 → `../../standards/coding.md`

---

## 与部门标准的差异

本系统遵循部门通用编码规范 `../../standards/coding.md`，以下仅列出本系统的特殊约定。

---

## 公共组件使用

### user-common 模块

**常量与枚举**：
- `Meta.java` - 状态枚举（Status）、其他常量定义
- `ErrorCodes.java` - 错误码常量
- `ErrorMsgs.java` - 错误消息常量
- `UserConstants.java` - 用户相关常量

**业务对象**：
- `UserVo.java` - 用户信息返回对象
- `UserRegistryReq.java` - 注册请求对象

### user-audit-log-starter 模块

**用途**：自动记录关键操作日志

**使用方式**：引入 starter 后，配置需要记录的操作

### 自研组件

| 组件 | 用途 | 配置方式 |
|------|------|---------|
| confplus-starter | 业务配置 | @AppConf 注解 |
| switch-starter | 开关配置 | @SwitchConf 注解，@SwitchElement 字段 |
| distributed-lock-redis-starter | 分布式锁 | DistributedLock 类 |
| sequence-starter | 分布式 ID | 注入使用 |

---

## 特有工具类

### MobileUtil（手机号工具）

**位置**：`user/src/main/java/cn/caijiajia/user/utils/MobileUtil.java`

**功能**：
- `mobileRemoveSuffix(mobile)` - 移除手机号历史后缀（_1、_2 等）

**使用场景**：查询用户信息返回前，必须调用此方法清洗手机号

---

### DataSourceUtil（数据源工具）

**功能**：
- `setDataSourceByUserId(uid)` - 根据 uid 设置数据源

**使用场景**：查询/操作用户数据前，必须调用此方法路由数据源

---

### DoubleReaderUtils / DoubleWriterUtils（双写工具）

**位置**：`user/src/main/java/cn/caijiajia/user/utils/doubleWriter/`

**功能**：
- `DoubleReaderUtils.doubleReader*` - 查询逻辑双读对比
- `DoubleWriterUtils.doubleWriter*` - 写操作双写

**使用场景**：迁移至 userauth 系统的查询和写操作

**模式**：
```java
// 查询双读
DoubleReaderUtils.doubleReaderReturnObject(
    () -> 老逻辑(),
    () -> 新逻辑(),
    开关值
);

// 写操作双写
DoubleWriterUtils.doubleWriterNoReturn(
    () -> 老逻辑(),
    () -> 新逻辑(),
    开关值
);
```

> 完整双写实现见 [参考案例](reference-cases.md)

---

### StatusAvailableUtil（状态可用工具）

**功能**：
- `userStatusIsAvailable(status)` - 判断用户状态是否可用

**使用场景**：UserVo 中派生 userAvailable 字段

---

## DAO 代理使用规范

### UserDaoMobileProxy（手机号后缀代理）

**位置**：`user/src/main/java/cn/caijiajia/user/dao/UserDaoMobileProxy.java`

**功能**：查询时自动处理手机号后缀

**使用方式**：不直接使用 UserDao，而是通过代理

---

### UserRegistryDaoWithStatusConvert（状态转换代理）

**位置**：`user/src/main/java/cn/caijiajia/user/dao/UserRegistryDaoWithStatusConvert.java`

**功能**：状态转换（空字符串 → NORMAL）

**使用方式**：不直接使用 UserRegistryDao，而是通过代理

---

## 渠道隔离规范

### zhx / xd / channeluser 子包

**规范**：
- 渠道特定代码放在对应子包中（zhx / xd / channeluser）
- 公共代码放在主包中
- 渠道代码与其他代码保持隔离

---

## 相关文档

- [编码规范](../../standards/coding.md) - 部门通用编码规范
- [技术架构](technical-architecture.md) - 双写迁移架构
- [参考案例](reference-cases.md) - 双写工具使用示例