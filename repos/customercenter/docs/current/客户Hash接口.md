# 客户Hash接口

## 接口概述

- FeignClient: `CustomerFeignClient`（非独立 FeignClient，定义在通用客户 FeignClient 中）
- SDK Proxy: `CustomerHashFeignClientProxy`
- 服务名: `${feign.customercenter.name:customercenter}`

## 根据哈希查询客户

- 方法: `getUserHashByMd5(md5, type)`
- URL: `GET /customer/hashes`
- 说明: 根据哈希类型和哈希值精确匹配客户记录

### 请求参数

- `md5` (String, 必填): 哈希值（MD5 或 SHA256）
- `type` (String, 必填): 哈希类型（mobile/certificateNo/mobile_certificateNo/certificateNo_mobile/name_mobile/name_certificateNo/mobile_certificateNo_name/certificateNo_sha256/mobile_sha256）

### 返回值

- `data` (List\<CustomerHashDto\>): 匹配的客户列表（可能多条）
  - `uid` (String): 客户 ID
  - `certificateNo` (String): 证件号
  - `certificateNoMd5` (String): 证件号 MD5
  - `mobile` (String): 手机号
  - `mobileMd5` (String): 手机号 MD5
  - `name` (String): 姓名
  - `mobileCertificateNoMd5` (String): 手机号+证件号 MD5
  - `certificateNoMobileMd5` (String): 证件号+手机号 MD5
  - `nameMobileMd5` (String): 姓名+手机号 MD5
  - `nameCertificateNoMd5` (String): 姓名+证件号 MD5
  - `mobileCertificateNoNameMd5` (String): 三字段组合 MD5
  - `certificateNoSha256` (String): 证件号 SHA256
  - `mobileSha256` (String): 手机号 SHA256

## 调用示例

```java
// 方式一: 直接使用 FeignClient
@Resource
private CustomerFeignClient customerFeignClient;

ResponseData<List<CustomerHashDto>> result = customerFeignClient.getUserHashByMd5(
    "e10adc3949ba59abbe56e057f20f883e", "mobile");

// 方式二: 使用 SDK Proxy（推荐，含额外校验逻辑）
@Resource
private CustomerHashFeignClientProxy hashProxy;

List<UserHashResp> hashResult = hashProxy.getUserHashByMd5(
    "e10adc3949ba59abbe56e057f20f883e", "mobile", "uid001");
```
