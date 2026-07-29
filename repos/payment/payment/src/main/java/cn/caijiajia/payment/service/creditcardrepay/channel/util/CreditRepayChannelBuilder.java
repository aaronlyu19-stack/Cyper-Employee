package cn.caijiajia.payment.service.creditcardrepay.channel.util;

import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.domain.dto.contract.SignContractNoLog;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserSignCardResultOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardRepayInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardPreSignCardOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.req.CreditCardRepaySubmitReq;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.allinchinapay.creditrepay.AllInChinaPayCreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepayResultResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.dto.resp.creditrepay.CreditCardRepaySubmitResp;
import cn.caijiajia.payment.service.paychannel.allinpay.delegator.util.AllInPayBaseBuilderUtils;
import cn.caijiajia.payment.service.repository.creditcardrepaytranslog.bo.CreditCardRepayTransLogInfo;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.service.repository.signlog.bo.SignLogInfo;
import cn.caijiajia.payment.util.PayExceptionUtils;
import cn.caijiajia.payment.util.PayStringUtils;
import cn.caijiajia.payment.domain.bo.validation.ValidationResult;
import cn.caijiajia.tradecommon.tradeutil.TradeUtils;
import com.alibaba.fastjson.JSON;
import com.google.common.base.Enums;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/11/21
 */
public class CreditRepayChannelBuilder {

    private CreditRepayChannelBuilder() {
    }

    public static CreditCardPreSignCardOutput buildOutputOfAllinPay(Pair<Boolean, Object> pair) {
        CreditCardPreSignCardOutput output = new CreditCardPreSignCardOutput();
        if (pair.getLeft()) {
            output.setStatus(TransResultStatus.SUCCESS);
        } else {
            output.setStatus(TransResultStatus.FAILED);
        }
        output.setVerifyVcode(false);
        output.setDevelopMsg(pair.getRight());
        return output;
    }

    public static CreditCardPreSignCardOutput buildOutputOfAllinContractPayForFailed(String msg) {
        CreditCardPreSignCardOutput output = new CreditCardPreSignCardOutput();
        output.setStatus(TransResultStatus.FAILED);
        output.setRespMsg(msg);
        return output;
    }


    public static CreditCardPreSignCardOutput buildPreOutputOfAllinContractPay(ValidationResult result) {
        CreditCardPreSignCardOutput output = new CreditCardPreSignCardOutput();
        output.setStatus(Enums.getIfPresent(TransResultStatus.class, result.getStatus().name()).toJavaUtil()
            .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ENUM_TYPE_TRANSFORM_FAIL, JSON.toJSONString(result))));
        output.setSeqNo(result.getTransSerialNo());
        output.setVerifyVcode(result.getStatus() == ValidationResultEnum.SUCCESS);
        output.setRespMsg(result.getMessage());
        output.setDevelopMsg(result.getThirdPartyResult());
        return output;
    }


    public static CreditCardResumeSignCardOutput buildResumeOutputOfAllinContractPay(ValidationResult result) {
        CreditCardResumeSignCardOutput output = new CreditCardResumeSignCardOutput();
        output.setStatus(Enums.getIfPresent(TransResultStatus.class, result.getStatus().name()).toJavaUtil()
            .orElseThrow(() -> PayExceptionUtils.newServerExceptionWithDevMsg(ErrorRspCodeEnum.ENUM_TYPE_TRANSFORM_FAIL, JSON.toJSONString(result))));
        output.setRespMsg(result.getMessage());
        output.setDevelopMsg(result.getThirdPartyResult());
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutput(CreditCardRepaySubmitResp resp) {
        TransResultStatus payStatus = AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus());
        String respCode = PayStringUtils.selectMsgOrNull(resp.getBizRespCode(), resp.getRespCode());
        String respMsg = PayStringUtils.selectMsgOrNull(resp.getBizRespMsg(), resp.getRespMsg());
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(payStatus);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        output.setDevelopMsg(resp);
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutputForFailed(UserSignCardResultOutput resp) {
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(TransResultStatus.FAILED);
        output.setRespCode(resp.getRespCode());
        output.setRespMsg("借记卡签约未完成：" + resp.getRespMsg());
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutputForFailed() {
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(TransResultStatus.FAILED);
        output.setRespCode(ErrorRspCodeEnum.SIGN_LOG_SUCCESSFUL_NOT_FOUND.getCode() + "");
        output.setRespMsg(ErrorRspCodeEnum.SIGN_LOG_SUCCESSFUL_NOT_FOUND.getMsg());
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutput(CreditCardRepayResultResp resp) {
        TransResultStatus payStatus = AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus());
        String respCode = PayStringUtils.selectMsgOrNull(resp.getBizRespCode(), resp.getRespCode());
        String respMsg = PayStringUtils.selectMsgOrNull(resp.getBizRespMsg(), resp.getRespMsg());
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(payStatus);
        output.setRespCode(TradeUtils.nvl(resp.getOrderStatus(), respCode));
        output.setRespMsg(TradeUtils.nvl(resp.getOrderStatusDesc(), respMsg));
        output.setDevelopMsg(resp);
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutput(AllInChinaPayCreditCardRepaySubmitResp resp) {
        TransResultStatus payStatus = AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus());
        String respCode = PayStringUtils.selectMsgOrNull(resp.getStat(), resp.getRespCode());
        String respMsg = PayStringUtils.selectMsgOrNull(resp.getMessage(), resp.getRespMsg());
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(payStatus);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        output.setDevelopMsg(resp);
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayOutput(AllInChinaPayCreditCardRepayResultResp resp) {
        TransResultStatus payStatus = AllInPayBaseBuilderUtils.calcStatus(resp.getRespStatus());
        String respCode = PayStringUtils.selectMsgOrNull(resp.getStat(), resp.getRespCode());
        String respMsg = PayStringUtils.selectMsgOrNull(resp.getMessage(), resp.getRespMsg());
        CreditCardRepayOutput output = new CreditCardRepayOutput();
        output.setStatus(payStatus);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        output.setDevelopMsg(resp);
        return output;
    }

    public static CreditCardRepaySubmitReq buildCreditCardRepaySubmitReq(CreditCardRepayInput input, String merchantId, CreditCardRepayTransLogInfo transLogInfo, SignLogInfo signLogInfo) {
        return CreditCardRepaySubmitReq.builder()
            .bizSerial(transLogInfo.getMerchSerial())
            .creditRepayAmount(input.getRepayAmount())
            .debitDeductAmount(input.getDeductAmount())
            .idNo(signLogInfo.getCertificateNo())
            .userName(signLogInfo.getName())
            .merchantId(merchantId)
            .srcDebitCardBankName(transLogInfo.getDebitCardBankName())
            .targetCreditCardBankName(transLogInfo.getCreditCardBankName())
            .submitTime(new Date())
            .srcDebitCardNo(input.getDebitCardNo())
            .targetCreditCardNo(input.getCreditCardNo())
            .build();
    }

    public static CreditCardRepaySubmitReq buildCreditCardRepaySubmitReq(CreditCardRepayInput input, String merchantId, CreditCardRepayTransLogInfo transLogInfo, SignContractNoLog signContractNoLog) {
        return CreditCardRepaySubmitReq.builder()
            .bizSerial(transLogInfo.getMerchSerial())
            .creditRepayAmount(input.getRepayAmount())
            .debitDeductAmount(input.getDeductAmount())
            .idNo(signContractNoLog.getCertificateNo())
            .userName(signContractNoLog.getName())
            .merchantId(merchantId)
            .srcDebitCardBankName(transLogInfo.getDebitCardBankName())
            .targetCreditCardBankName(transLogInfo.getCreditCardBankName())
            .submitTime(new Date())
            .srcDebitCardNo(input.getDebitCardNo())
            .targetCreditCardNo(input.getCreditCardNo())
            .build();
    }

    public static CreditCardRepaySubmitReq buildCreditCardRepaySubmitReq(CreditCardRepayInput input, String merchantId, CreditCardRepayTransLogInfo transLogInfo, PaymentTransInfo paymentTransBo) {
        return CreditCardRepaySubmitReq.builder()
            .bizSerial(transLogInfo.getMerchSerial())
            .creditRepayAmount(input.getRepayAmount())
            .debitDeductAmount(input.getDeductAmount())
            .idNo(paymentTransBo.getCertificateNo())
            .userName(paymentTransBo.getName())
            .merchantId(merchantId)
            .srcDebitCardBankName(transLogInfo.getDebitCardBankName())
            .targetCreditCardBankName(transLogInfo.getCreditCardBankName())
            .submitTime(new Date())
            .srcDebitCardNo(input.getDebitCardNo())
            .targetCreditCardNo(input.getCreditCardNo())
            .build();
    }
}
