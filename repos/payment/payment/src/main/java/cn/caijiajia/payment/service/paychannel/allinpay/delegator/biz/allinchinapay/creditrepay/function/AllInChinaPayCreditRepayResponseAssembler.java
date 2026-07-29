package cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.function;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.constants.AllinChinaPayBindDebitCardStatusCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.biz.allinchinapay.creditrepay.constants.AllinChinaPayCreditCardRepayStatusCode;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayBindDebitCardSubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayMemberRegisterResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.base.AllInPayBaseResp;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.payment.util.TimeUtils;
import cn.caijiajia.payment.domain.bo.common.log.LogPayLoad;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Date;
import java.util.Optional;

/**
 * @author liMingLiang
 * @date 2019/12/03
 */
@Slf4j
public class AllInChinaPayCreditRepayResponseAssembler {

    private static final PayLog PAY_LOG = PayLog.of(log);

    private static final String RESP_CODE_SUCCESS = "000000";

    private AllInChinaPayCreditRepayResponseAssembler() {
    }

    public static AllInChinaPayCreditCardRepayMemberRegisterResp buildMemberRegister(JSONObject respJson) {
        AllInChinaPayCreditCardRepayMemberRegisterResp resp = createBaseResp(respJson, new AllInChinaPayCreditCardRepayMemberRegisterResp());
        resp.setMemberId(respJson.getString("data"));
        resp.setRespStatus(calcStatusForSimpleSubmit(respJson, resp.getRespCode(), resp.getMemberId()));
        return resp;
    }

    public static AllInChinaPayCreditCardRepayBindDebitCardSubmitResp buildBindDebitCardSubmit(JSONObject respJson) {
        AllInChinaPayCreditCardRepayBindDebitCardSubmitResp resp = createBaseResp(respJson, new AllInChinaPayCreditCardRepayBindDebitCardSubmitResp());
        resp.setData(respJson.getString("data"));
        resp.setRespStatus(calcStatusForSimpleSubmit(respJson, resp.getRespCode(), resp.getData()));
        return resp;
    }

    public static AllInChinaPayCreditCardRepayBindDebitCardResultResp buildBindDebitCardResult(JSONObject respJson) {
        AllInChinaPayCreditCardRepayBindDebitCardResultResp resp = new AllInChinaPayCreditCardRepayBindDebitCardResultResp();
        fetchData(respJson).ifPresent(data -> resp.setBindResult(data.getString("bindResult")));
        Pair<AllInPayBaseResp.Status, String> pair = AllinChinaPayBindDebitCardStatusCode.calcStatus(resp.getBindResult()).orElseGet(() -> {
            PAY_LOG.error(null, LogPayLoad.of("无法识别的状态码", resp));
            return Pair.of(AllinChinaPayBindDebitCardStatusCode.STATUS_NOT_FOUND.getStatus(), AllinChinaPayBindDebitCardStatusCode.STATUS_NOT_FOUND.getCaption());
        });
        resp.setRespStatus(pair.getLeft());
        resp.setBindResultDesc(pair.getRight());
        return resp;
    }

    public static AllInChinaPayCreditCardRepaySubmitResp buildCreditCardRepaySubmit(JSONObject respJson) {
        AllInChinaPayCreditCardRepaySubmitResp resp = createBaseResp(respJson, new AllInChinaPayCreditCardRepaySubmitResp());
        fetchData(respJson).ifPresent(data -> {
            resp.setMessage(data.getString("message"));
            resp.setStat(data.getString("stat"));
            resp.setOrderNo(data.getString("orderNo"));
        });
        resp.setRespStatus(calcCreditCardRepayStat(resp.getStat(), respJson).getLeft());
        if (resp.getRespStatus() == AllInPayBaseResp.Status.SUCCESS) {
            resp.setRespStatus(AllInPayBaseResp.Status.PROCESSING);
        }
        checkResp(resp.getRespStatus(), resp.getRespCode(), respJson);
        return resp;
    }

    public static AllInChinaPayCreditCardRepayResultResp buildCreditCardRepayResult(JSONObject respJson, Date launchTime) {
        AllInChinaPayCreditCardRepayResultResp resp = createBaseResp(respJson, new AllInChinaPayCreditCardRepayResultResp());
        fetchData(respJson).ifPresent(data -> {
            resp.setMessage(data.getString("message"));
            resp.setStat(data.getString("stat"));
            resp.setOrderNo(data.getString("orderNo"));
            resp.setRemark(data.getString("remark"));
        });
        resp.setRespStatus(calcCreditCardRepayStat(resp.getStat(), respJson).getLeft());
        checkResp(resp.getRespStatus(), resp.getRespCode(), respJson);
        refreshStatusForNotFound(resp, launchTime);
        return resp;
    }

    private static void refreshStatusForNotFound(AllInChinaPayCreditCardRepayResultResp resp, Date launchTime) {
        if (resp.getRespStatus() != AllInPayBaseResp.Status.PROCESSING) {
            return;
        }
        if (StringUtils.equals(resp.getRespCode(), "000001") && StringUtils.equals(resp.getRespMsg(), "订单不存在") && TimeUtils.overtime(launchTime)) {
            resp.setRespStatus(AllInPayBaseResp.Status.FAILURE);
        }
    }

    private static AllInPayBaseResp.Status calcStatusForSimpleSubmit(JSONObject respJson, String code, String data) {
        if (StringUtils.equals(RESP_CODE_SUCCESS, code)) {
            if (StringUtils.isBlank(data)) {
                PAY_LOG.error(null, LogPayLoad.of("通联银联信用卡还款接口响应有误", respJson));
                return AllInPayBaseResp.Status.FAILURE;
            }
            return AllInPayBaseResp.Status.SUCCESS;
        } else {
            return AllInPayBaseResp.Status.FAILURE;
        }
    }

    private static Pair<AllInPayBaseResp.Status, String> calcCreditCardRepayStat(String stat, JSONObject respJson) {
        return AllinChinaPayCreditCardRepayStatusCode.calcStatus(stat).orElseGet(() -> {
            PAY_LOG.error(null, LogPayLoad.of("无法识别的状态码", respJson));
            return Pair.of(AllinChinaPayCreditCardRepayStatusCode.STATUS_NOT_FOUND.getStatus(), AllinChinaPayCreditCardRepayStatusCode.STATUS_NOT_FOUND.getCaption());
        });
    }

    private static void checkResp(AllInPayBaseResp.Status status, String code, JSONObject respJson) {
        if (status == AllInPayBaseResp.Status.SUCCESS && !StringUtils.equals(RESP_CODE_SUCCESS, code)) {
            PAY_LOG.error(null, LogPayLoad.of(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESPONSE_PARAMS_ERROR.getMsg(), respJson));
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ALLIN_CHINAPAY_CREDIT_CARD_REPAY_RESPONSE_PARAMS_ERROR, respJson.toJSONString());
        }
    }

    private static <T extends AllInPayBaseResp> T createBaseResp(JSONObject innerResp, T resp) {
        resp.setRespCode(innerResp.getString("code"));
        resp.setRespMsg(innerResp.getString("msg"));
        return resp;
    }

    private static Optional<JSONObject> fetchData(JSONObject respJson) {
        return Optional.ofNullable(respJson.getJSONObject("data"));
    }
}
