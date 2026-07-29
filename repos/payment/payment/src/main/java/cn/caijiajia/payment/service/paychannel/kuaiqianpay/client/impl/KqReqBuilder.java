package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.impl;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractSignInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractUserPayInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractUserPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.ContractVerifyInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.UserPayInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.req.UserPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.config.bo.CommonConfig;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.ContractSignReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.ContractUserPayReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.ContractUserPayResultReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.ContractVerifyReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.UserPayReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.dto.req.UserPayResultReq;
import cn.caijiajia.payment.service.paychannel.kuaiqianpay.util.KqInnerUtils;
import cn.caijiajia.payment.util.PayExceptionUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
@Slf4j
class KqReqBuilder {


    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss", Locale.CHINA).withZone(ZoneId.systemDefault());

    private KqReqBuilder() {
    }

    static ContractSignInnerReq buildReqForContractSign(ContractSignReq req, CommonConfig config) {
        ContractSignInnerReq input = new ContractSignInnerReq();
        input.setCardNo(req.getCardNo());
        input.setBizSerial(req.getBizSerial());
        input.setIdNo(req.getIdNo());
        input.setMobile(req.getMobile());
        input.setUserName(req.getUserName());

        input.setCustomerId(KqInnerUtils.compressUid(req.getUid()));
        input.setMerchantId(config.getMerchantId());
        input.setTerminalId(config.getTerminalId());
        return input;
    }

    static ContractVerifyInnerReq buildForContractVerify(ContractVerifyReq req, CommonConfig config) {
        ContractVerifyInnerReq input = new ContractVerifyInnerReq();
        input.setBizSerial(req.getBizSerial());
        input.setCardNo(req.getCardNo());
        input.setMobile(req.getMobile());
        input.setToken(req.getToken());
        input.setVCode(req.getVCode());

        input.setCustomerId(KqInnerUtils.compressUid(req.getUid()));
        input.setMerchantId(config.getMerchantId());
        input.setTerminalId(config.getTerminalId());
        return input;
    }

    static ContractUserPayInnerReq buildForContractUserPay(ContractUserPayReq req, CommonConfig config) {
        ContractUserPayInnerReq input = new ContractUserPayInnerReq();
        input.setAmount(KqInnerUtils.fenLong2YuanStr(req.getAmount()));
        input.setBizSerial(req.getBizSerial());
        input.setPayToken(req.getPayToken());
        input.setSubmitTime(DATE_TIME_FORMATTER.format(Instant.now()));
        input.setUnderAmountId(req.getMinAmount() != null ? "2" : null);
        input.setMinAmount(calcMinAmount(req.getMinAmount(), input.getUnderAmountId(), req));

        input.setCustomerId(KqInnerUtils.compressUid(req.getUid()));
        input.setMerchantId(config.getMerchantId());
        input.setTerminalId(config.getTerminalId());

        input.setExtMap(Lists.newArrayList(
                ContractUserPayInnerReq.ExtMapForContractUserPay.builder().key("savePciFlag").value("0").build(),
                ContractUserPayInnerReq.ExtMapForContractUserPay.builder().key("payBatch").value("2").build()
        ));
        return input;
    }

    static ContractUserPayResultInnerReq buildForContractUserPayResult(ContractUserPayResultReq req, CommonConfig config) {
        ContractUserPayResultInnerReq input = new ContractUserPayResultInnerReq();
        input.setBizSerial(req.getBizSerial());

        input.setMerchantId(config.getMerchantId());
        input.setTerminalId(config.getTerminalId());
        return input;
    }

    static UserPayInnerReq buildForUserPay(UserPayReq req, CommonConfig config) {
        UserPayInnerReq input = new UserPayInnerReq();
        input.setBizSerial(req.getBizSerial());
        input.setCardNo(req.getCardNo());
        input.setAmount(KqInnerUtils.fenLong2YuanStr(req.getAmount()));
        input.setEntryTime(DATE_TIME_FORMATTER.format(Instant.now()));
        input.setIdNo(req.getIdNo());
        input.setUserName(req.getUserName());
        input.setUnderAmountId(req.getMinAmount() != null ? "1" : null);
        input.setMinAmount(calcMinAmount(req.getMinAmount(), input.getUnderAmountId(), req));

        input.setCustomerId(KqInnerUtils.compressUid(req.getUid()));
        input.setMerchantId(config.getMerchantId());
        input.setTerminalId(config.getTerminalId());

        input.setExtMap(Lists.newArrayList(
                UserPayInnerReq.ExtMapForUserPay.builder().key("phone").value(req.getMobile()).build()
        ));
        return input;
    }

    private static String calcMinAmount(Long minAmount, String underAmountId, Object obj) {
        if (underAmountId == null) {
            return null;
        }
        if (minAmount == null) {
            throw PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.KUAIQIAN_REQUEST_NON_FULL_PAYOUT_EXCEPTION, JSON.toJSONString(obj));
        }
        return KqInnerUtils.fenLong2YuanStr(minAmount);
    }

    static UserPayResultInnerReq buildForUserPayResult(UserPayResultReq req, CommonConfig config) {
        UserPayResultInnerReq input = new UserPayResultInnerReq();
        input.setBizSerial(req.getBizSerial());

        input.setMerchantId(config.getMerchantId());
        return input;
    }
}
