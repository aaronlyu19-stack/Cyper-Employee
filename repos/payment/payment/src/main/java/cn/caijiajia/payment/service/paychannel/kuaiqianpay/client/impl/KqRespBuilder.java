package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.config.bo.CommonConfig;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.TradeStatus;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.exception.KqRespErrorMsg;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractSignResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractUserPayResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractUserPayResultResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.ContractVerifyResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.UserPayResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.resp.UserPayResultResp;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.util.KqExceptionUtils;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.util.KqInnerUtils;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.tradecommon.tradeutil.ExceptionUtils;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019-05-17
 */
@Slf4j
class KqRespBuilder {

    private static final String XML_CONTAINER = "MasMessage";

    private static final PayLog PAY_LOG = PayLog.of(log);

    private KqRespBuilder() {
    }

    static ContractSignResp buildRespForContractSign(JSONObject respJson, CommonConfig commonConfig) {
        JSONObject content = safetyGetContent(KqBizType.CONTRACT_SIGN, respJson);
        ContractSignResp resp = ContractSignResp.builder()
                .token(content.getString("token"))
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .build();
        resp.setMerchantId(commonConfig.getMerchantId());
        return resp;
    }

    static ContractVerifyResp buildRespForContractVerify(JSONObject respJson) {
        JSONObject content = safetyGetContent(KqBizType.CONTRACT_VERIFY, respJson);
        return ContractVerifyResp.builder()
                .payToken(content.getString("payToken"))
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .build();
    }

    static ContractUserPayResp buildRespForContractUserPay(JSONObject respJson) {
        JSONObject content = safetyGetContent(KqBizType.CONTRACT_USER_PAY, respJson);
        return ContractUserPayResp.builder()
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .refNumber(content.getString("refNumber"))
                .build();
    }

    static ContractUserPayResultResp buildRespForContractUserPayResult(JSONObject respJson) {
        JSONObject content = safetyGetContent(KqBizType.CONTRACT_USER_PAY_RESULT, respJson);
        return ContractUserPayResultResp.builder()
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .txnStatus(content.getString("txnStatus"))
                .voidFlag(content.getString("voidFlag"))
                .nonFullPayoutFlag(content.getString("succUnderAmountId"))
                .payAmount(KqInnerUtils.yuanStr2FenLong(content.getString("payAmount")))
                .build();
    }

    static UserPayResultResp buildUserPayRespForTradeNotFound(KqRespErrorMsg errorMsg, Date launchTime) {
        TradeStatus status = calcTradeStatusForTradeNotFound(launchTime);
        return UserPayResultResp.builder()
            .status(status)
            .respCode(errorMsg.getErrorCode())
            .respMsg(errorMsg.getErrorMessage())
            .build();
    }

    static ContractUserPayResultResp buildContractUserPayRespForTradeNotFound(KqRespErrorMsg errorMsg, Date launchTime) {
        TradeStatus status = calcTradeStatusForTradeNotFound(launchTime);
        return ContractUserPayResultResp.builder()
            .status(status)
            .respCode(errorMsg.getErrorCode())
            .respMsg(errorMsg.getErrorMessage())
            .build();
    }

    private static TradeStatus calcTradeStatusForTradeNotFound(Date launchTime) {
        TradeStatus status = TradeStatus.UNKNOWN;
        LocalDateTime launchDateTime = LocalDateTime.ofInstant(launchTime.toInstant(), ZoneId.systemDefault());
        if (launchDateTime.plusMinutes(30).isBefore(LocalDateTime.now())) {
            PAY_LOG.warn(null, "快钱支付交易提交未成功，没有记录，超时置失败");
            status = TradeStatus.FAILED;
        }
        return status;
    }

    static UserPayResp buildRespForUserPay(JSONObject respJson) {
        JSONObject content = safetyGetContent(KqBizType.USER_PAY, respJson);
        return UserPayResp.builder()
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .refNumber(content.getString("refNumber"))
                .build();
    }

    static UserPayResultResp buildRespForUserPayResult(JSONObject respJson) {
        JSONObject content = safetyGetContent(KqBizType.USER_PAY_RESULT, respJson);
        return UserPayResultResp.builder()
                .respCode(content.getString("responseCode"))
                .respMsg(content.getString("responseTextMessage"))
                .txnStatus(content.getString("txnStatus"))
                .voidFlag(content.getString("voidFlag"))
                .nonFullPayoutFlag(content.getString("succUnderAmountId"))
                .payAmount(KqInnerUtils.yuanStr2FenLong(content.getString("payAmount")))
                .build();
    }

    private static JSONObject safetyGetContent(KqBizType contractSign, JSONObject respJson) {
        JSONObject container = safetyGetJson(respJson, XML_CONTAINER);
        return safetyGetJson(container, contractSign.obtainRespDataElementName());
    }

    private static JSONObject safetyGetJson(JSONObject input, String key) {
        if (input == null) {
            PAY_LOG.error(null, ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR.getMsg());
            throw ExceptionUtils.newServerException(ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR);
        }
        JSONObject output = input.getJSONObject(key);
        if (output != null) {
            return output;
        }
        PAY_LOG.warn(null, ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR.getMsg() + ", key: " + key + ", input: " + input);
        KqRespErrorMsg kqRespErrorMsg = getErrorMsg(input);
        if (kqRespErrorMsg != null) {
            throw KqExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_RESPONSE_BUSINESS_EXCEPTION, kqRespErrorMsg);
        } else {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.XML_RESPONSE_PARSE_ERROR, "key: " + key + ", input: " + input);
        }
    }

    private static KqRespErrorMsg getErrorMsg(JSONObject input) {
        JSONObject errorContent = input.getJSONObject("ErrorMsgContent");
        if (errorContent == null) {
            return null;
        }
        return KqRespErrorMsg.builder()
                .errorCode(errorContent.getString("errorCode"))
                .errorMessage(errorContent.getString("errorMessage"))
                .build();
    }
}
