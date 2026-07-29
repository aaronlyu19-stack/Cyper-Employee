# 数据关系

> **维度 2.5**：表结构、数据字典
>
> **本文档职责**：描述"数据怎么存储"——数据库概览、核心数据表、表关系图、数据字典
>
> **不在本文档范围**：领域模型 → `business-model.md`；数据约束 → `constraints.md`

---

## 数据库概览

| 项目 | 内容 |
|------|------|
| **数据库名** | users / users_lanshan |
| **字符集** | utf8 |
| **数据源** | huanbei（默认）/ lanshan |
| **路由策略** | 通过 uid 路由到对应数据源 |

---

## 核心数据表

| 表名 | 说明 | 数据量 |
|------|------|--------|
| user | 用户主表 | 待补充 |
| user_registry | 用户注册记录表 | 待补充 |
| user_weixin_info | 微信绑定关系表 | 待补充 |
| user_extend_info | 用户扩展信息表 | 待补充 |
| session / session_temp | 会话表 | 待补充 |
| third_party_platform_user | 三方平台用户表 | 待补充 |
| user_bind_third_party_platform_user | 用户三方绑定关系表 | 待补充 |
| third_party_platform_user_follow | 三方平台用户关注表 | 待补充 |
| user_authorized_device | 用户授权设备表 | 待补充 |
| user_login_record | 用户登录记录表 | 待补充 |
| user_first_login_record | 用户首次登录记录表 | 待补充 |
| user_change_log | 用户变更日志表 | 待补充 |
| user_closed_list_history | 用户注销历史表 | 待补充 |
| user_deleted_backup | 用户删除备份表 | 待补充 |
| user_pending_message | 用户待处理消息表 | 待补充 |
| third_ids_record | 三方 ID 记录表 | 待补充 |
| app | 应用配置表 | 待补充 |
| app_channel | 应用渠道配置表 | 待补充 |
| push_message | 推送消息表 | 待补充 |
| push_user_config | 推送用户配置表 | 待补充 |

---

## 表关系图

```mermaid
erDiagram
    user ||--o| user_registry : "1:1 注册记录"
    user ||--o{ user_weixin_info : "1:N 微信绑定"
    user ||--o| user_extend_info : "1:1 扩展信息"
    user ||--o{ session : "1:N 会话"
    user ||--o{ user_authorized_device : "1:N 授权设备"
    user ||--o{ user_login_record : "1:N 登录记录"
    user ||--o{ user_first_login_record : "1:1 首次登录"
    user ||--o{ user_change_log : "1:N 变更日志"
    user ||--o{ third_ids_record : "1:N 三方 ID"
    user ||--o{ user_bind_third_party_platform_user : "1:N 三方绑定"
    
    user_weixin_info ||--o| user : "uid 外键"
    third_party_platform_user ||--o| user : "uid 外键"
    
    app ||--o{ app_channel : "1:N 渠道配置"
```

---

## 数据字典

### user 表（用户主表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| uid | varchar | 用户唯一标识 | PK |
| mobile | varchar | 手机号（历史数据可能有后缀） | UK |
| nickname | varchar | 昵称 | |
| gender | varchar | 性别 | |
| province | varchar | 省份 | |
| city | varchar | 城市 | |
| avatar | varchar | 头像 URL | |
| signature | varchar | 签名 | |
| status | varchar | 状态（空字符串=正常） | |
| first_login_at | timestamp | 首次登录时间 | |
| br_pay_set_flag | int | 便民支付设置标记 | |
| email | varchar | 铵箱 | |
| recommend_switch | varchar | 推荐位开关 | |
| from_app_name | varchar | 来源应用 | |
| referer | varchar | 来源 | |
| first_cjj_id | varchar | 首次 cjj ID | |
| created_at | timestamp | 创建时间 | |
| updated_at | timestamp | 更新时间 | |

**特殊说明**：
- 历史注销或更换手机号的记录，手机号可能带 `_1`、`_2` 等后缀
- 查询返回前需通过 `MobileUtil.mobileRemoveSuffix` 清洗
- status 空字符串为正常状态（历史数据）
- 不能直接读写 Mapper，需通过两层代理

---

### user_weixin_info 表（微信绑定关系表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| id | int | 主键 | PK, AUTO_INCREMENT |
| uid | varchar | 用户 UID | IDX |
| open_id | varchar | 微信 openId | |
| union_id | varchar | 微信 unionId | IDX |
| user_info | text | 注册时微信用户信息（JSON） | |
| bind_status | tinyint | 绑定状态（true/false） | |
| bind_at | timestamp | 绑定时间 | |
| created_at | timestamp | 创建时间 | |
| updated_at | timestamp | 更新时间 | |

---

### user_extend_info 表（用户扩展信息表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| uid | varchar | 用户 UID | PK |
| recommend_switch | varchar | 推荐位开关（ON/OFF） | |

---

### user_registry 表（用户注册记录表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| uid | varchar | 用户 UID | PK |
| mobile | varchar | 手机号 | |
| status | varchar | 状态（空字符串=正常） | |

**特殊说明**：
- status 空字符串为正常状态（历史数据）
- 不能直接读写 Mapper，需通过状态转换代理

---

### third_party_platform_user 表（三方平台用户表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| id | int | 主键 | PK |
| platform_type | varchar | 平台类型 | |
| platform_user_id | varchar | 平台用户 ID | |
| uid | varchar | 用户 UID | IDX |
| app_type | varchar | 应用类型 | |

---

### session 表（会话表）

| 字段 | 类型 | 说明 | 索引 |
|------|------|------|------|
| uid | varchar | 用户 UID | |
| session_id | varchar | 会话 ID | |
| expire_at | timestamp | 过期时间 | |

---

## 分库分表策略

没有。

---

## 数据生命周期

| 表 | 生命周期策略 | 清理机制 |
|------|-------------|---------|
| session | 会话过期后清理 | CleanUserLoginRecordJob 定时清理 |
| user_login_record | 保留一定时间后清理 | CleanUserLoginRecordJob 定时清理 |
| user_pending_message | 处理完成后清理 | CleanUserPendingMessageJob 定时清理 |
| user_closed_list_history | 注销用户历史记录，长期保留 | 无清理 |

---

## 相关文档

- [业务模型](business-model.md) - 领域模型、状态机
- [约束](constraints.md) - 数据约束、分库分表规则