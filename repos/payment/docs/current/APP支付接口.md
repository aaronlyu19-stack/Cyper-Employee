# APP支付接口

## 接口概述

- FeignClient: `ValidationFeignClient`
- 完整类名: `cn.caijiajia.payment.feignclient.ValidationFeignClient`
- 服务名: `payment`
- 说明: 提供APP端绑卡参数获取和用户签约信息查询功能

---

## 1. 获取APP支付参数 (getAppSignParams)

### 接口定义

- FeignClient: `ValidationFeignClient`
- 方法: `BindCardParamsResp getAppSignParams(@Valid @RequestBody BindCardParamsReq bindCardParamsReq)`
- URL: `POST /card/bind/getAppSignParams`
- 代码位置: ValidationFeignClient.java:76-77

### 请求参数 (BindCardParamsReq)

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| bindType | SignCardTypeEnum | 是 | 绑卡类型，如DEBIT_ONE_CLICK |
| payChannel | PayChannelEnum | 是 | 支付渠道，如BAIDUFULLCARDPAY |
| bizSerial | String | 是 | 业务流水号 |
| uid | String | 是 | 用户UID |
| userName | String | 是 | 用户真实姓名 |
| certificateType | CertificateType | 是 | 证件类型，如ID_CARD |
| certificateNo | String | 是 | 身份证号 |
| bankMobile | String | 否 | 银行预留手机号 |
| bankCode | String | 是 | 发卡行code，如4002 |
| cardType | CardTypeEnum | 是 | 卡类型：CREDIT/DEBIT |
| pageUrl | String | 是 | 前台返回地址 |
| reqExtInfo | Map<String, Object> | 否 | 扩展域 |

### 返回值 (BindCardParamsResp)

| 字段名 | 类型 | 说明 |
|-------|------|------|
| hbCode | Integer | 标准code，如106030001表示成功 |
| message | String | 提示信息 |
| merchSerial | String | 和渠道方的交易流水号 |
| submitStatus | String | 提交状态：SUCCESS/FAIL |
| bankUrl | String | 签约渠道申请地址 |
| bankParams | String | 一键绑卡申请地址参数 |
| resExtInfo | Map<String, Object> | 响应扩展域 |

### 调用示例

```java
@Autowired
private ValidationFeignClient validationFeignClient;

public void getAppSignParams() {
    // 构建请求参数
    BindCardParamsReq request = new BindCardParamsReq();
    request.setBindType(SignCardTypeEnum.DEBIT_ONE_CLICK);
    request.setPayChannel(PayChannelEnum.BAIDUFULLCARDPAY);
    request.setBizSerial("BZ2026040112345678");
    request.setUid("123456789");
    request.setUserName("张三");
    request.setCertificateType(CertificateType.ID_CARD);
    request.setCertificateNo("310101199001011234");
    request.setBankCode("4002");
    request.setCardType(CardTypeEnum.DEBIT);
    request.setPageUrl("https://example.com/callback");
    
    // 调用接口
    BindCardParamsResp response = validationFeignClient.getAppSignParams(request);
    
    // 处理响应
    if ("SUCCESS".equals(response.getSubmitStatus())) {
        String bankUrl = response.getBankUrl();
        String bankParams = response.getBankParams();
        // 跳转到签约页面...
    }
}
```

---

## 2. 查询用户签约信息 (querySignContractInfo)

### 接口定义

- FeignClient: `ValidationFeignClient`
- 方法: `ChannelContractInfoResp querySignContractInfo(@RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq)`
- URL: `POST /querySignContractInfo`
- 代码位置: ValidationFeignClient.java:85-86

### 请求参数 (QueryChannelContractStatusReq)

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| uid | String | 是 | 用户UID |
| cardNo | String | 是 | 银行卡号 |
| cardId | String | 否 | 银行卡ID（推荐使用） |

### 返回值 (ChannelContractInfoResp)

| 字段名 | 类型 | 说明 |
|-------|------|------|
| uid | String | 用户UID |
| contractInfoList | List<ContractInfo> | 签约信息列表 |

**ContractInfo 结构：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| cardNo | String | 银行卡号 |
| thirdPartyChannel | String | 支付渠道编码 |
| thirdPartyContractChannel | String | 签约渠道编码（映射后的渠道） |
| signAt | Date | 签约时间 |
| contractNo | String | 协议号 |

### 调用示例

```java
@Autowired
private ValidationFeignClient validationFeignClient;

public void querySignContractInfo() {
    // 构建请求参数
    QueryChannelContractStatusReq request = new QueryChannelContractStatusReq();
    request.setUid("123456789");
    request.setCardNo("62001234567890");
    
    // 调用接口
    ChannelContractInfoResp response = validationFeignClient.querySignContractInfo(request);
    
    // 处理响应
    if (response.getContractInfoList() != null) {
        for (ChannelContractInfoResp.ContractInfo info : response.getContractInfoList()) {
            String channel = info.getThirdPartyChannel();
            String contractNo = info.getContractNo();
            Date signAt = info.getSignAt();
            // 业务处理...
        }
    }
}
```

---

## 3. 查询渠道签约状态 (queryChannelContractStatus)

### 接口定义

- FeignClient: `ValidationFeignClient`
- 方法: `QueryChannelContractStatusResp queryChannelContractStatus(@Valid @RequestBody QueryChannelContractStatusReq queryChannelContractStatusReq)`
- URL: `POST /queryChannelContractStatus`
- 代码位置: ValidationFeignClient.java:54-55
- **注意**：此接口只返回和hb的签约状态

### 请求参数 (QueryChannelContractStatusReq)

| 字段名 | 类型 | 必填 | 说明 |
|-------|------|------|------|
| uid | String | 是 | 用户UID |
| cardNo | String | 是 | 银行卡号 |
| cardId | String | 否 | 银行卡ID |

### 返回值 (QueryChannelContractStatusResp)

| 字段名 | 类型 | 说明 |
|-------|------|------|
| channelSignContractStatusList | List<ChannelSignContractStatus> | 渠道签约状态列表 |

**ChannelSignContractStatus 结构：**

| 字段名 | 类型 | 说明 |
|-------|------|------|
| channel | String | 渠道code |
| status | boolean | 验证状态：true-已签约，false-未签约 |

### 调用示例

```java
@Autowired
private ValidationFeignClient validationFeignClient;

public void queryChannelContractStatus() {
    // 构建请求参数
    QueryChannelContractStatusReq request = new QueryChannelContractStatusReq();
    request.setUid("123456789");
    request.setCardNo("62001234567890");
    
    // 调用接口
    QueryChannelContractStatusResp response = validationFeignClient.queryChannelContractStatus(request);
    
    // 处理响应
    if (response.getChannelSignContractStatusList() != null) {
        for (QueryChannelContractStatusResp.ChannelSignContractStatus status : response.getChannelSignContractStatusList()) {
            String channel = status.getChannel();
            boolean isSigned = status.isStatus();
            // 业务处理...
        }
    }
}
```

---

## 注意事项

1. **接口调用前准备**：
   - 确保已在pom.xml中引入payment-feignclient依赖
   - 确保FeignClient扫描路径包含`cn.caijiajia.payment.feignclient`

2. **getAppSignParams使用注意**：
   - 该接口返回的bankUrl和bankParams用于跳转到渠道方的签约页面
   - 签约结果需要通过异步通知或主动查询获取
   - 建议在调用前检查用户是否已在该渠道签约（可通过queryChannelContractStatus查询）

3. **querySignContractInfo使用注意**：
   - 推荐使用cardId而非cardNo作为查询条件
   - 该接口只返回SUCCESS状态的签约记录
   - 返回的thirdPartyContractChannel是映射后的渠道编码

4. **queryChannelContractStatus使用注意**：
   - 该接口只返回和hb的签约状态
   - 如果协议需要重新签约(needReSignFlag为true)，返回的状态为未签约
   - 使用灰度开关控制查询数据源

5. **异常处理**：
   - 所有接口都可能返回CjjClientException，建议统一捕获处理
   - 参数校验失败会返回ValidationException
   - 渠道调用超时可能返回UNKNOWN状态
