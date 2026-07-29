package cn.caijiajia.fundgwserver.handler.biz.paygw.cbspay;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * CBS联行号数据查询响应
 * 用于处理银行接口返回的联行号数据
 *
 * @author CBS System
 * @date 2026-02-04
 */
public class CbsPayQueryCnapResponse extends CbsPayCommonResponse {

    private final static Logger logger = LoggerFactory.getLogger(CbsPayQueryCnapResponse.class);

    @Override
    protected String buildInnerResponseBody(JSONObject respBodyJson) {

        String respCode = respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_CODE);
        String respMessage = respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_MSG);

        // 检查响应状态
        if (!CHANNEL_RESP_PARAM_KEY_CODE_VALUE_SUCCESS.equalsIgnoreCase(
                respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_CODE))) {
            // 响应异常
            logger.error("CbsPayQueryCnapResponse failed, respCode={}, respMessage={}",
                        respCode, respMessage);

            // 返回失败响应
            JSONObject failedResp = new JSONObject();
            failedResp.put("result", false);
            failedResp.put("message", respMessage);
            failedResp.put("data", Lists.newArrayList());
            return failedResp.toJSONString();
        }

        // 获取数据数组（data 直接是数组）
        JSONArray dataListArray = respBodyJson.getJSONArray(CHANNEL_RESP_PARAM_KEY_DATA);
        if (Objects.isNull(dataListArray)) {
            logger.warn("CbsPayQueryCnapResponse data is null");

            // 返回成功但无数据的响应
            JSONObject emptyResp = new JSONObject();
            emptyResp.put("result", true);
            emptyResp.put("message", respMessage);
            emptyResp.put("data", Lists.newArrayList());
            return emptyResp.toJSONString();
        }

        // 处理联行号数据列表
        List<JSONObject> cnapsDataList = buildCnapsDataList(dataListArray);

        // 构建成功响应
        JSONObject respJson = new JSONObject();
        respJson.put("result", true);
        respJson.put("message", respMessage);
        respJson.put("data", cnapsDataList);

        logger.info("CbsPayQueryCnapResponse success, dataSize={}",
                    Objects.isNull(cnapsDataList) ? 0 : cnapsDataList.size());

        return respJson.toJSONString();
    }

    /**
     * 构建联行号数据列表
     *
     * @param dataListArray 银行返回的数据数组
     * @return 联行号数据列表
     */
    private List<JSONObject> buildCnapsDataList(JSONArray dataListArray) {
        if (Objects.isNull(dataListArray) || dataListArray.size() <= 0) {
            logger.warn("buildCnapsDataList dataListArray is empty");
            return Lists.newArrayList();
        }

        List<JSONObject> cnapsDataList = Lists.newArrayList();

        for (int i = 0; i < dataListArray.size(); i++) {
            JSONObject dataItem = dataListArray.getJSONObject(i);
            JSONObject cnapsData = mapRespToCnapsData(dataItem);

            // 记录前5条数据用于调试
            if (i < 5) {
                logger.info("buildCnapsDataList item[{}]={}", i, cnapsData.toJSONString());
            }

            cnapsDataList.add(cnapsData);
        }

        return cnapsDataList;
    }

    /**
     * 映射银行响应数据到联行号数据格式
     *
     * @param respDetail 银行返回的单条数据
     * @return 联行号数据对象
     */
    private JSONObject mapRespToCnapsData(JSONObject respDetail) {
        JSONObject cnapsData = new JSONObject();

        // 主键ID（外部数据源）
        cnapsData.put("id", respDetail.getLong("id"));

        // 银行行别代码
        cnapsData.put("bankCode", respDetail.getString("bankCode"));

        // 6位城市码
        cnapsData.put("cityCode", respDetail.getString("cityCode"));

        // 联行号
        cnapsData.put("cnapsCode", respDetail.getString("cnapsCode"));

        // 联行号类型
        String cnapsCodeType = respDetail.getString("cnapsCodeType");
        if (StringUtils.isNotBlank(cnapsCodeType)) {
            cnapsData.put("cnapsCodeType", cnapsCodeType);
        }

        // 删除标记
        cnapsData.put("deleted", respDetail.getBoolean("deleted"));

        // 联行号类别
        cnapsData.put("type", respDetail.getString("type"));

        // 结束日期（从时间戳转换为Date）
        Long expiredDateTs = respDetail.getLong("expiredDate");
        cnapsData.put("expiredDate", expiredDateTs != null ? new Date(expiredDateTs) : null);

        // 网点全名
        cnapsData.put("fullName", respDetail.getString("fullName"));

        // 联行号更新时间（从时间戳转换为Date）
        Long modifyDateTs = respDetail.getLong("modifyDate");
        cnapsData.put("modifyDate", modifyDateTs != null ? new Date(modifyDateTs) : null);

        // 变更类别：I-新增/U-更新/D-作废
        String modifyType = respDetail.getString("modifyType");
        if (StringUtils.isNotBlank(modifyType)) {
            cnapsData.put("modifyType", modifyType);
        }

        // 关联联行号
        cnapsData.put("relateCode", respDetail.getString("relateCode"));

        // 行号状态：A-正常，其他异常
        String status = respDetail.getString("status");
        if (StringUtils.isNotBlank(status)) {
            // 只有A是正常，其他都是异常
            cnapsData.put("status", "A".equals(status) ? "A" : "I");
        }

        // 有效日期（从时间戳转换为Date）
        Long validDateTs = respDetail.getLong("validDate");
        cnapsData.put("validDate", validDateTs != null ? new Date(validDateTs) : null);

        // 银行类型名称
        cnapsData.put("bankTypeName", respDetail.getString("bankTypeName"));

        // 省份代码
        cnapsData.put("provinceCode", respDetail.getString("provinceCode"));

        // 城市名称
        cnapsData.put("cityName", respDetail.getString("cityName"));

        // 省份名称
        cnapsData.put("provinceName", respDetail.getString("provinceName"));

        return cnapsData;
    }
}
