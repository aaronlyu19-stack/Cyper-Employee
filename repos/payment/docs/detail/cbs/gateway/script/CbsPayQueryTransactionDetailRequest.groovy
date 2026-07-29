package cn.caijiajia.fundgwserver.handler.biz.paygw.cbspay;

import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import cn.caijiajia.fundgwserver.dto.MessageCommonContext;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang.time.DateUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 3.1.4.交易明细查询
 * 此接口用于查询账户的当日、历史交易明细信息，反映银行账户的流水情况。
 * <p>
 * 注意事项
 * 1.如需使用明细数据扎帐，请使用历史明细，当日明细可能存在数据不完整的情况（各家银行均以历史明细为准，当日明细可能因为退款、付错等问题出现变动），建议当日明细仅作为查阅参考。
 * 2.查询条件中开始日期不能晚于结束日期，日期间隔不能大于一年，日期类型区分交易日期和起息日期。
 * 3.由于账户交易查询返回数据量大，如无特殊需求建议当天查询前一天的数据，每天查询一次即可。
 * 4.支付接口的referenceNum和回单接口的settleBusinessReferenceCode与本接口的erpSerialNumber一致。
 * 5.起息日期是指一笔收款或付款能真正执行生效的日期；交易日期就是对应支付发生的具体日期。
 * 6.如需通过该接口同步交易明细，建议每小时或以上频率调用该接口取数。
 */
public class CbsPayQueryTransactionDetailRequest extends CbsPayCommonRequest {

    private final static Logger logger = LoggerFactory.getLogger(CbsPayQueryTransactionDetailRequest.class);

    @Override
    protected JSONObject buildRequestBody(GateWayMessageRequest req, MessageCommonContext context) {
        if (Objects.isNull(req)
                || StringUtils.isBlank(req.getMessageBody())) {
            return null;
        }

        String messageBody = req.getMessageBody();
        JSONObject messageBodyJson = JSONObject.parseObject(messageBody);

        // 请求参数
        JSONObject requestBody = new JSONObject();
        requestBody.put("currentPage", getCurrentPage(messageBodyJson));
        requestBody.put("pageSize", getPageSize(messageBodyJson));

        JSONArray accountInfoList = messageBodyJson.getJSONArray("accountInfoList");
        List<String> accountNoList = mapAccountInfo2AccountNo(accountInfoList);
        requestBody.put("accountNoList", accountNoList);

        JSONObject transInfoJson = messageBodyJson.getJSONObject("transInfo");
        Date startDate = transInfoJson.getDate("startDate");
        // 交易开始日期，格式为yyyy-mm-dd
        requestBody.put("startDate", DateFormatUtils.format(startDate, "yyyy-MM-dd"));
        Date endDate = transInfoJson.getDate("endDate");
        // 交易结束日期，格式为yyyy-mm-dd
//        if (DateUtils.isSameInstant(startDate, endDate)) {
//            endDate = DateUtils.addDays(endDate, 1);
//        }
        requestBody.put("endDate", DateFormatUtils.format(endDate, "yyyy-MM-dd"));
        // 日期类型,0-交易日期 1-起息日期
        requestBody.put("dateType", "0");

        logger.info("buildRequestBody rq={}", requestBody.toJSONString());
        return requestBody;
    }

    private List<String> mapAccountInfo2AccountNo(JSONArray accountInfoList) {
        List<String> accountNoList = Lists.newArrayList();

        for (int i = 0; i < accountInfoList.size(); i++) {
            JSONObject accountInfoJson = accountInfoList.getJSONObject(i);
            accountNoList.add(accountInfoJson.getString("accountNo"));
        }

        return accountNoList;
    }
}