# CBS联行号查询网关脚本

## 参照资料
1. **参考网关脚本**：
   - `script/CbsPayQueryTransactionDetailRequest.groovy` - 交易明细查询请求脚本
   - `script/CbsPayQueryTransactionDetailResponse.groovy` - 交易明细查询响应脚本

2. **参考业务代码**：
   - `CbsSyncRequest` - CBS联行号同步请求对象
   - `CbsSyncResponse` - CBS联行号同步响应对象

## 已完成任务

### 1. CbsPayQueryCnapRequest.groovy ✅
**文件位置**: `script/CbsPayQueryCnapRequest.groovy`

**主要功能**:
- 继承 `CbsPayCommonRequest` 基类
- 解析业务请求参数 `lastId` 和 `limit`
- 参数校验和默认值处理：
  - `lastId`: 默认0（首次查询）
  - `limit`: 默认1000，最小0，最大10000
- 构建符合银行接口规范的请求体

**核心代码**:
```groovy
@Override
protected JSONObject buildRequestBody(GateWayMessageRequest req, MessageCommonContext context) {
    JSONObject requestBody = new JSONObject();

    // 处理lastId参数
    Long lastId = messageBodyJson.getLong("lastId");
    requestBody.put("lastId", Objects.isNull(lastId) ? 0L : lastId);

    // 处理limit参数（0-10000）
    Integer limit = messageBodyJson.getInteger("limit");
    if (Objects.isNull(limit)) {
        limit = 1000;
    } else if (limit < 0) {
        limit = 0;
    } else if (limit > 10000) {
        limit = 10000;
    }
    requestBody.put("limit", limit);

    return requestBody;
}
```

### 2. CbsPayQueryCnapResponse.groovy ✅
**文件位置**: `script/CbsPayQueryCnapResponse.groovy`

**主要功能**:
- 继承 `CbsPayCommonResponse` 基类
- 处理银行接口响应结果
- 响应状态检查（成功/失败）
- 数据格式转换，将银行数据映射为业务对象格式
- 支持批量数据处理

**核心代码**:
```groovy
@Override
protected String buildInnerResponseBody(JSONObject respBodyJson) {
    // 检查响应状态
    if (!CHANNEL_RESP_PARAM_KEY_CODE_VALUE_SUCCESS.equalsIgnoreCase(
            respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_CODE))) {
        return buildFailedResponse(respCode, respMessage).toJSONString();
    }

    // 处理联行号数据列表
    JSONArray dataListArray = dataJsonObject.getJSONArray(CHANNEL_RESP_PARAM_KEY_DATA_LIST);
    List<JSONObject> cnapsDataList = buildCnapsDataList(dataListArray);

    respJson.put("data", cnapsDataList);
    return respJson.toJSONString();
}
```

### 3. 数据字段映射

**请求字段**:
| 字段名 | 类型 | 必填 | 说明 | 默认值 | 校验规则 |
|--------|------|------|------|--------|----------|
| lastId | Long | N | 查询起始ID | 0 | - |
| limit | Integer | N | 本次查询条数 | 1000 | 0-10000 |

**���应字段**:
| 字段名 | 类型 | 说明 | 来源 |
|--------|------|------|------|
| id | Long | 主键ID | 银行接口 |
| bankCode | String | 银行行别代码 | 银行接口 |
| cityCode | String | 6位城市码 | 银行接口 |
| cnapsCode | String | 联行号 | 银行接口 |
| type | String | 联行号类别 | 银行接口 |
| expiredDate | Date | 结束日期 | 银行接口（时间戳转Date） |
| fullName | String | 网点全名 | 银行接口 |
| modifyDate | Date | 更新时间 | 银行接口（时间戳转Date） |
| modifyType | String | 变更类别（I/U/D） | 银行接口 |
| relateCode | String | 关联联行号 | 银行接口 |
| status | String | 行号状态（A-正常） | 银行接口 |
| validDate | Long | 有效日期（时间戳） | 银行接口 |
| bankTypeName | String | 银行类型名称 | 银行接口 |
| provinceCode | String | 省份代码 | 银行接口 |
| cityName | String | 城市名称 | 银行接口 |
| provinceName | String | 省份名称 | 银行接口 |

## 设计要点

### 1. 参数校验
- `lastId` 为空时默认为0，确保首次查询能正常进行
- `limit` 有明确的边界控制（0-10000），防止请求过大数据量

### 2. 异常处理
- 请求体为空时返回null
- 响应失败时调用 `buildFailedResponse` 构建错误响应
- 数据为空时返回空列表而非null

### 3. 日志记录
- 记录请求参数（lastId, limit）
- 记录响应数据量
- 记录前5条数据用于调试
- 错误时记录详细的错误信息

### 4. 代码规范
- 继承公共基类，复用通用逻辑
- 使用常量定义响应参数键名
- 方法职责单一，逻辑清晰
- 添加详细的注释和JavaDoc

## 后续工作

1. **网关配置** - 需要在网关管理后台配置：
   - 接口ID: `cbs_cnaps_query`
   - 应用ID: `payment_cbs`
   - 业务类型: `CBS_SYNC`
   - 渠道代码: `CBS_BANK`

2. **联调测试** - 需要与银行接口进行联调：
   - 验证请求参数格式
   - 验证响应数据格式
   - 验证分页逻辑
   - 验证异常场景处理

3. **性能测试** - 需要测试大数据量场景：
   - 测试10000条数据的响应时间
   - 测试网络异常时的处理
   - 测试超时场景

---

**文档版本**: v1.0
**最后更新**: 2026-02-04
**维���人员**: Payment Team