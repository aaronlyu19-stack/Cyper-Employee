# 卡bin接口

## 接口一：卡 BIN 查询

### 接口概述

- FeignClient: `CustomerCardFeignClient`
- 方法: `ResponseData<CardBinVo> getCardBinByCardNo(@RequestParam("cardNo") String cardNo, @RequestParam(required = false, value = "cardType") String cardType, @RequestParam(required = false, value = "validateLength") Boolean validateLength)`
- URL: `GET /customercenter/cardbin`
- 说明: 根据银行卡号匹配最精确的卡 BIN 信息（最长前缀匹配）

### 请求参数

- `cardNo` (String, 必填): 银行卡号
- `cardType` (String, 可选): 卡类型，CREDIT 或 DEBIT
- `validateLength` (Boolean, 可选): 是否校验卡号总长度，默认 true

### 返回值

- `cardBin` (String): 卡 BIN 号（银行卡号前缀）
- `length` (Integer): 完整卡号期望长度
- `cardName` (String): 卡产品名称
- `cardType` (String): 卡类型（CREDIT/DEBIT）
- `bankName` (String): 发卡行名称
- `unipayBankCode` (String): 银联银行编码
- `baofuBankCode` (String): 宝付银行编码
- `supernetBankCode` (String): 超网银行编码
- `supernetBankNo` (String): 超网银行号

### 调用示例

```java
@Autowired
private CustomerCardFeignClient customerCardFeignClient;

// 基本查询
ResponseData<CardBinVo> resp = customerCardFeignClient.getCardBinByCardNo("6222023605477761778", null, null);

// 指定卡类型和长度校验
ResponseData<CardBinVo> resp2 = customerCardFeignClient.getCardBinByCardNo("6222023605477761778", "DEBIT", true);
```

### FeignClient 定义

```java
@FeignClient(value = "${feign.customercenter.name:customercenter}", path = "/customercenter")
public interface CustomerCardFeignClient {

    @HttpLogControlConfig(sampleRate = 1)
    @GetMapping(value = "/cardbin")
    ResponseData<CardBinVo> getCardBinByCardNo(
            @RequestParam("cardNo") String cardNo,
            @RequestParam(required = false, value = "cardType") String cardType,
            @RequestParam(required = false, value = "validateLength") Boolean validateLength);
}
```

### SDK 代理调用

通过 `CustomerCardFeignClientProxy` 提供的适配方法调用：

```java
@Autowired
private CustomerCardFeignClientProxy proxy;

// 使用枚举类型参数
CardBinVo cardBinVo = proxy.getCardBin("6222023605477761778", CardType.DEBIT, true);
```

> 代理层会自动处理 CardType 枚举与 String 的转换。

---

## 接口二：卡 BIN 分页查询

### 接口概述

- FeignClient: `CustomerCardFeignClient`
- 方法: `ResponseData<List<CardBinVo>> getCardBinPage(@RequestParam("pageIndex") int pageIndex, @RequestParam("limitSize") int limitSize)`
- URL: `GET /customercenter/cardbin/page`
- 说明: 分页查询所有有效的卡 BIN 记录

### 请求参数

- `pageIndex` (int, 必填): 页码，从 1 开始
- `limitSize` (int, 必填): 每页条数

### 返回值

返回 `List<CardBinVo>`，每条记录字段同接口一。

### 调用示例

```java
@Autowired
private CustomerCardFeignClient customerCardFeignClient;

ResponseData<List<CardBinVo>> resp = customerCardFeignClient.getCardBinPage(1, 20);
```

### FeignClient 定义

```java
@FeignClient(value = "${feign.customercenter.name:customercenter}", path = "/customercenter")
public interface CustomerCardFeignClient {

    @GetMapping(value = "/cardbin/page")
    ResponseData<List<CardBinVo>> getCardBinPage(
            @RequestParam("pageIndex") int pageIndex,
            @RequestParam("limitSize") int limitSize);
}
```
