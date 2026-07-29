package cn.caijiajia.fundgwserver.handler.biz.paygw.cbspay;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 账户交易信息查询trsQryByBreakPoint BB6BPDQY，2.3.查询账户交易信息
 * <p>
 * 接口文档：https://openbiz.cmbchina.com/developer/UI/Business/CloudDirectConnect/Public/DocumentCenter/DocDetailHasTitile.aspx?child=DCCT20201215143758097&firstLevel=1&fabizkey=1
 * 账户管理->账务查询->7.账户交易信息查询trsQryByBreakPoint
 */
public class CbsPayQueryTransactionDetailResponse extends CbsPayCommonResponse {

    private final static Logger logger = LoggerFactory.getLogger(CbsPayQueryTransactionDetailResponse.class);
    @Override
    protected String buildInnerResponseBody(JSONObject respBodyJson) {

        String respCode = respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_CODE);
        String respMessage = respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_MSG);
        if (!CHANNEL_RESP_PARAM_KEY_CODE_VALUE_SUCCESS.equalsIgnoreCase(respBodyJson.getString(CHANNEL_RESP_PARAM_KEY_CODE))) {
            // 响应异常
            return buildFailedResponse(respCode, respMessage).toJSONString();
        }

        JSONObject dataJsonObject = respBodyJson.getJSONObject(CHANNEL_RESP_PARAM_KEY_DATA);

        JSONObject respJson = buildSuccessResponse(respCode, respMessage);
        // 分页信息
        JSONObject pageInfoJson = buildPageInfo(dataJsonObject);
        respJson.put(RESP_PARAM_KEY_RESP_PAGE_INFO, pageInfoJson);
        // 明细信息
        JSONArray dataListArray = dataJsonObject.getJSONArray(CHANNEL_RESP_PARAM_KEY_DATA_LIST);
        List<JSONObject> detailList = buildDetailList(dataListArray);
        respJson.put(RESP_PARAM_KEY_RESP_DETAIL_LIST, detailList);
        return respJson.toJSONString();
    }

    /**
     * 响应信息,TransQueryByBreakPoint_Z2
     *
     * @param respDetailArray
     * @return
     */
    private List<JSONObject> buildDetailList(JSONArray respDetailArray) {
        logger.info("buildDetailList respDetailArray={}", respDetailArray);

        if (Objects.isNull(respDetailArray)
                || respDetailArray.size() <= 0) {
            return null;
        }

        // <accountNo, accountTransInfoList>
        Map<String, List<JSONObject>> accountTransInfoMap = Maps.newHashMap();
        for (int i = 0; i < respDetailArray.size(); i++) {

            JSONObject respDetail = respDetailArray.getJSONObject(i);
            String accountNo = respDetail.getString("accountNo");
            if (StringUtils.isBlank(accountNo)) {
                continue;
            }

            List<JSONObject> accountTransInfoList = accountTransInfoMap.get(accountNo);
            if (Objects.isNull(accountTransInfoList)
                    || accountTransInfoList.size() <= 0) {
                accountTransInfoList = Lists.newArrayList();
            }
            accountTransInfoList.add(respDetail);
            accountTransInfoMap.put(accountNo, accountTransInfoList);
        }

        List<JSONObject> accountTransInfoList = Lists.newArrayList();
        for (Map.Entry<String, List<JSONObject>> entry : accountTransInfoMap.entrySet()) {

            List<JSONObject> accountTransInfoListTemp = entry.getValue();
            JSONObject accountTransInfo = new JSONObject();
            // 账户信息
            accountTransInfo.put(RESP_PARAM_KEY_RESP_ACCOUNT_INFO, mapResp2AccountInfo(accountTransInfoListTemp.get(0)));
            accountTransInfo.put("transactionInfoList", mapResp2TransactionInfoList(accountTransInfoListTemp));
            accountTransInfoList.add(accountTransInfo);
        }

        return accountTransInfoList;
    }

    /**
     * 账户信息
     *
     * @param respDetail
     * @return
     */
    private JSONObject mapResp2AccountInfo(JSONObject respDetail) {
        // 账户信息
        JSONObject accountInfo = new JSONObject();
        accountInfo.put("accountNo", respDetail.getString("accountNo"));
        accountInfo.put("accountName", respDetail.getString("accountName"));
        accountInfo.put("bankType", respDetail.getString("bankType"));
        // 开户行名称
        accountInfo.put("openBank", respDetail.getString("openBank"));
        return accountInfo;
    }

    /**
     * 交易信息
     *
     * @param respDetailList
     * @return
     */
    private List<JSONObject> mapResp2TransactionInfoList(List<JSONObject> respDetailList) {
        List<JSONObject> transactionInfoList = Lists.newArrayList();

        for (int i = 0; i < respDetailList.size(); i++) {
            JSONObject respDetail = respDetailList.get(i);
            JSONObject transactionInfo = mapResp2TransactionInfo(respDetail);

            if (i < 5) {
                logger.info("mapResp2TransactionInfoList transactionInfo={}", transactionInfo);
            }

            transactionInfoList.add(transactionInfo);
        }

        return transactionInfoList;
    }

    private JSONObject mapResp2TransactionInfo(JSONObject respDetail) {
        JSONObject transactionInfo = new JSONObject();

        // 交易日期
        transactionInfo.put("bankTransactionDate", respDetail.getDate("bankTransactionDate"));
        // 银行流水号
        transactionInfo.put("bankSerialNumber", respDetail.getString("bankSerialNumber"));
        // 交易流水号
        transactionInfo.put("transactionSerialNumber", respDetail.getString("transactionSerialNumber"));
        // 借贷类型,1-借;2-贷
        String loanType = respDetail.getString("loanType");
        if ("1".equals(loanType)) {
            loanType = "BORROW";
        } else if ("2".equals(loanType)) {
            loanType = "LOAN";
        } else {
            loanType = null;
        }
        if (!Objects.isNull(loanType)) {
            transactionInfo.put("loanType", loanType);
        }
        // 发生额
        transactionInfo.put("incurredAmount", yuanToFenUtil(respDetail.getString("incurredAmount")));
        // 交易后余额
        transactionInfo.put("accountBalance", yuanToFenUtil(respDetail.getString("accountBalance")));
        // 用途
        transactionInfo.put("purpose", respDetail.getString("purpose"));
        // 摘要
        transactionInfo.put("digest", respDetail.getString("digest"));
        // 对方账号
        transactionInfo.put("oppositeAccount", respDetail.getString("oppositeAccount"));
        // 对方户名
        transactionInfo.put("oppositeName", respDetail.getString("oppositeName"));
        // 对方开户行
        transactionInfo.put("oppositeOpeningBank", respDetail.getString("oppositeOpeningBank"));
        // 关联客户号
        transactionInfo.put("associatedCustomerNumber", respDetail.getString("associatedCustomerNumber"));
        // 客商编号,客户在公共设置>基础信息>客商管理登记的客商编码，例如C002-XX供应链管理。此处返回C002。
        transactionInfo.put("merchantNumber", respDetail.getString("merchantNumber"));
        // 客商名称,客户在公共设置>基础信息>客商管理登记的客商名称，例如C002-XX供应链管理。此处返回XX供应链管理
        transactionInfo.put("merchantName", respDetail.getString("merchantName"));
        // 起息日
        transactionInfo.put("valueDate", respDetail.getDate("valueDate"));
        // 交易代码,见附录枚举4.1.8
        transactionInfo.put("transactionCode", respDetail.getString("transactionCode"));
        // 款项性质匹配标记,1-未匹配;2-手工处理;3-系统处理;4-匹配失败
        transactionInfo.put("paymentNatureFlag", respDetail.getString("paymentNatureFlag"));
        // 明细来源,B:银行，即银行直联 U:用户,即手工/ERP接口导入
        transactionInfo.put("detailSource", respDetail.getString("detailSource"));
        // 明细类型,1-当日明细; 2-历史明细 与明细日期无关，仅标识数据来源银行的不同接口
        transactionInfo.put("detailType", respDetail.getString("detailType"));
        // 账户状态,0-正常，1-销户
        transactionInfo.put("accountStatus", respDetail.getString("accountStatus"));
        // 账户性质,客户在公共设置>基础信息>账户性质查询自定义内容，例如AA-综合户，此处返回值“AA”
        transactionInfo.put("accountNature", respDetail.getString("accountNature"));
        // 对账码,对账码，是CBS8系统通过一定规则匹配交易明细与回单成功后生成的对账码
        transactionInfo.put("checkCode", respDetail.getString("checkCode"));
        // 单位编码,客户在公共设置>基础信息>组织机构维护，例如0001-XX科技有限公司，此处返回0001
        transactionInfo.put("unitCode", respDetail.getString("unitCode"));
        // 单位名称
        transactionInfo.put("unitName", respDetail.getString("unitName"));
        // 备注
        transactionInfo.put("remark", respDetail.getString("remark"));
        // ERP业务参考号,此字段为支付接口接口的referenceNum（业务参考号）
        transactionInfo.put("erpSerialNumber", respDetail.getString("erpSerialNumber"));
        // 凭证编号
        transactionInfo.put("voucherCode", respDetail.getString("voucherCode"));
        // 记账日期
        transactionInfo.put("bookingDate", respDetail.getDate("bookingDate"));
        transactionInfo.put("currency", getCurrency(respDetail.getString("currency")));

        return transactionInfo;
    }
}