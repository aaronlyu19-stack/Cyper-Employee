# 卡bin

## 功能说明

本文档涵盖 customercenter 系统中卡 BIN 相关的两个查询接口：

1. **卡 BIN 查询** - 根据银行卡号前缀匹配卡 BIN 信息（银行名、卡类型等）
2. **卡 BIN 分页查询** - 分页获取所有有效的卡 BIN 记录

## 接口一：卡 BIN 查询

### 入口接口

- **HTTP Method**: GET
- **URL**: `/customercenter/cardbin`
- **Controller**: `CardBinController.getCardBinByCardNo()`
- **日志采样**: `@HttpLogControlConfig(sampleRate = 1)` 全量采样

### 请求参数

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| cardNo | String | 是 | 银行卡号（至少需要满足配置的最短长度） |
| cardType | String | 否 | 卡类型（CREDIT/DEBIT） |
| validateLength | Boolean | 否 | 是否校验卡号长度，默认 true |

### 核心流程

```mermaid
flowchart TD
    A[接收 cardNo, cardType, validateLength] --> B{cardNo.length < cardBinLengthLimit?}
    B -->|是| C[返回 ERR_CARD_NO_INVALID\n1000013 不支持此银行卡]
    B -->|否| D[调用 getCardBin]
    D --> E[validateLength 为 null 时\n默认设为 true]
    E --> F[gerPossibleBins\n截取 cardNo 长度 2~min len,10 的子串]
    F --> G[cardBinRepo.getCardBin\npossibleBins + cardType + validateLength]
    G --> H{查询结果为空?}
    H -->|是| I[返回 ERR_CARD_NO_INVALID]
    H -->|否| J[选取 cardBin 最长的记录\n最精确匹配]
    J --> K[ModelMapper 转换为 CardBinVo]
    K --> L[返回 success CardBinVo]
```

### 返回参数

| 字段 | 类型 | 说明 |
|------|------|------|
| cardBin | String | 卡 BIN 号（银行卡号��缀） |
| length | Integer | 完整卡号期望长度 |
| cardName | String | 卡产品名称 |
| cardType | String | 卡类型（CREDIT/DEBIT） |
| bankName | String | 发卡行名称 |
| unipayBankCode | String | 银联银行编码 |
| baofuBankCode | String | 宝付银行编码 |
| supernetBankCode | String | 超网银行编码 |
| supernetBankNo | String | 超网银行号 |

### 关键校验规则

- 卡号长度小于 `cardBinLengthLimit`（默认 10）时直接返回错误
- 匹配策略为最长前缀匹配：生成长度 2 到 min(cardNo.length, 10) 的所有可能 BIN 子串，查询后取 cardBin 最长的记录
- `validateLength=true` 时，还会校验 cardNo 总长度与 card_bin 表中的 length 字段是否一致
- 仅查询 `valid=1` 的有效记录

---

## 接口二：卡 BIN 分页查询

### 入口接口

- **HTTP Method**: GET
- **URL**: `/customercenter/cardbin/page`
- **Controller**: `CardBinController.getCardBinPage()`

### 请求参数

| 字段 | 类型 | 必填 | 说明 |
|------|------|------|------|
| pageIndex | int | 是 | 页码（从 1 开始） |
| limitSize | int | 是 | 每页条数 |

### 核心流程

```mermaid
flowchart TD
    A[接收 pageIndex, limitSize] --> B["计算 startIndex = (pageIndex - 1) * limitSize"]
    B --> C[cardBinRepo.getCardBinPage\nstartIndex, limitSize]
    C --> D[遍历结果 ModelMapper 转换]
    D --> E[返回 List of CardBinVo]
```

### 返回参数

返回 `List<CardBinVo>`，每条记录字段同接口一。

### 关键逻辑

- 仅查询 `valid=1` 的有效记录
- 分页通过数据库 LIMIT/OFFSET 实现

---

## 配置开关与生产分支

本接口流程中以下分支由 `@AppConf` 动态配置控制，不同配置值会走不同的代码路径。

### 简单配置项

| 配置键 | 配置类 | 字段 | 类型 | 默认值 | 生产当前值 | 影响逻辑 |
|--------|--------|------|------|--------|-----------|---------|
| customercenter_card_bin_length_limit | CardConfigs | cardBinLengthLimit | Integer | 10 | 需人工确认（configservice 未查到） | 卡号最短长度校验阈值，低于此长度直接返回不支持 |
| customercenter_card_online_msg_deal | CardConfigs | cardOnlineMsgDealSwitch | Integer | 0 | **1**（已开启） | 控制 MQ 消费者是否处理 paymentengine 同步的卡 BIN 消息 |

> 生产值查询时间: 2026-04-02，来源: MCP sh_configservice

---

## 外部依赖

| 依赖系统 | 调用方式 | 接口 | 说明 |
|---------|---------|------|------|
| paymentengine | MQ 消息消费 | CardBinConsumer.receiveCardBinInfo() | 接收卡 BIN 数据同步消息，写入 card_bin 表 |

## 数据模型

| 表/实体 | 说明 |
|---------|------|
| card_bin | 卡 BIN 信息表，包含银行卡号前缀、发卡行、卡类型、各渠道银行编码等 |

## 关键代码位置

| 文件 | 行号 | 说明 |
|------|------|------|
| customercenter/src/main/java/cn/caijiajia/customercenter/card/controller/CardBinController.java | 58-62 | getCardBinByCardNo 入口 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/controller/CardBinController.java | 39-41 | getCardBinPage 入口 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/service/CardBinService.java | 74-95 | getCardBinByCardNo 业务逻辑 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/service/CardBinService.java | 99-121 | getCardBin 核心 BIN 匹配逻辑 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/service/CardBinService.java | 48-56 | getCardBinPage 分页逻辑 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/repository/CardBinRepo.java | - | 数据库查询（Condition 动态构建） |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/configuration/CardConfigs.java | 19-20 | cardBinLengthLimit 配置定义 |
| customercenter/src/main/java/cn/caijiajia/customercenter/card/consumer/CardBinConsumer.java | - | MQ 消费者：paymentengine 卡 BIN 数据同步 |
