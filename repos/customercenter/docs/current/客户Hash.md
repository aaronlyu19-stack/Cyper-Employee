# 客户Hash

## 功能说明

客户 Hash 服务提供根据 MD5/SHA256 哈希值反查客户信息的能力，支持 9 种哈希类型。用于外部系统通过脱敏后的哈希值（手机号、证件号、组合哈希）匹配客户记录，常用于反欺诈撞库场景。

## 入口接口

| HTTP Method | Path | Controller 方法 | 说明 |
|-------------|------|----------------|------|
| GET | `/customer/hashes` | `CustomerHashController.getUserHashByMd5` | 根据 hash 类型 + md5 查询匹配数据 |

## 请求参数

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| `md5` | String | 是 | 哈希值 |
| `type` | String | 是 | 哈希类型 |

支持的哈希类型:

| type 值 | 枚举 | 匹配字段 |
|---------|------|---------|
| `mobile` | MOBILE_MD5 | mobile_md5 |
| `certificateNo` | CERTIFICATE_NO_MD5 | certificate_no_md5 |
| `mobile_certificateNo` | MOBILE_CERTIFICATE_NO_MD5 | mobile_certificate_no_md5 |
| `certificateNo_mobile` | CERTIFICATE_NO_MOBILE_MD5 | certificate_no_mobile_md5 |
| `name_mobile` | NAME_MOBILE_MD5 | name_mobile_md5 |
| `name_certificateNo` | NAME_CERTIFICATE_NO_MD5 | name_certificate_no_md5 |
| `mobile_certificateNo_name` | MOBILE_CERTIFICATE_NO_NAME_MD5 | mobile_certificate_no_name_md5 |
| `certificateNo_sha256` | CERTIFICATE_NO_SHA256 | certificate_no_sha256 |
| `mobile_sha256` | MOBILE_SHA256 | mobile_sha256 |

## 核心流程

```mermaid
flowchart TD
    A[GET /customer/hashes] --> B[HashTypeEnum.valueOfByType 匹配类型]
    B --> C{类型匹配?}
    C -->|否| D[抛出 1001 撞库类型不匹配]
    C -->|是| E[根据 hashType 构建查询条件]
    E --> F[查 customer_hash 表精确匹配对应字段]
    F --> G[ModelMapper 转 CustomerHashDto 返回]
```

## 配置开关与生产分支

本接口无 @AppConf 配置分支。

## 数据模型

### customer_hash

| 字段 | 类型 | 说明 |
|------|------|------|
| `uid` | String | 客户 ID |
| `name` | String | 姓名 |
| `mobile` | String | 手机号 |
| `certificate_no` | String | 证件号 |
| `certificate_no_md5` | String | 证件号 MD5 |
| `mobile_md5` | String | 手机号 MD5 |
| `mobile_certificate_no_md5` | String | 手机号+证件号 组合 MD5 |
| `certificate_no_mobile_md5` | String | 证件号+手机号 组合 MD5 |
| `name_mobile_md5` | String | 姓名+手机号 组合 MD5 |
| `name_certificate_no_md5` | String | 姓名+证件号 组合 MD5 |
| `mobile_certificate_no_name_md5` | String | 三字段组合 MD5 |
| `certificate_no_sha256` | String | 证件号 SHA256 |
| `mobile_sha256` | String | 手机号 SHA256 |

## 关键代码位置

| 文件 | 说明 |
|------|------|
| `customercenter/customer/controller/CustomerHashController.java` | REST 入口 |
| `customercenter/customer/service/impl/CustomerHashServiceImpl.java` | 核心查询逻辑 |
| `customercenter/customer/repository/CustomerHashRepo.java` | 数据访问 |
