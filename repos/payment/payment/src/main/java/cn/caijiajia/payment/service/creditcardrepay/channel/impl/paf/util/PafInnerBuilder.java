package cn.caijiajia.payment.service.creditcardrepay.channel.impl.paf.util;

import cn.caijiajia.card.common.constant.CardType;
import cn.caijiajia.payment.common.constant.CreditCardPayChannel;
import cn.caijiajia.payment.util.BizCodeEnum;
import cn.caijiajia.payment.common.constant.inner.TransResultStatus;
import cn.caijiajia.payment.service.creditcardrepay.bo.common.UserSignCardSubmitOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.input.CreditCardPreSignCardInput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardRepayOutput;
import cn.caijiajia.payment.service.creditcardrepay.bo.output.CreditCardResumeSignCardOutput;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbRepayResultResp;
import cn.caijiajia.payment.service.paychannel.yqb.bo.resp.YqbSignApplyResp;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;
import cn.caijiajia.payment.util.TimeUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * @author liMingLiang
 * @date 2019/11/20
 */
public class PafInnerBuilder {

    private PafInnerBuilder() {
    }

    public static UserSignCardSubmitOutput buildUserSignCardApplyOutputV2(PaymentTransInfo paymentTransBo) {
        UserSignCardSubmitOutput output = new UserSignCardSubmitOutput();
        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        PaymentTransInfo.SignLog signInfo = extend.getSignLog();
        output.setVerifyVcode(signInfo.getVerifyVcode());
        output.setRespCode(paymentTransBo.getThirdPartyCode());
        output.setRespMsg(paymentTransBo.getThirdPartyMessage());
        // 对上游返回，后续确认签约会传过来
        output.setSeqNo(paymentTransBo.getThirdPartyMerchSerial());
        if (StringUtils.isNotBlank(signInfo.getBankCardId())) {
            output.setStatus(TransResultStatus.SUCCESS);
        } else if (signInfo.getVerifyVcode() != null) {
            output.setStatus(TransResultStatus.SUCCESS);
        } else {
            output.setStatus(TransResultStatus.FAILED);
        }
        return output;
    }

    public static CreditCardResumeSignCardOutput buildCreditCardResumeBindCardOutput(TransResultStatus status, String respCode, String respMsg) {
        CreditCardResumeSignCardOutput output = new CreditCardResumeSignCardOutput();
        output.setStatus(status);
        output.setRespCode(respCode);
        output.setRespMsg(respMsg);
        return output;
    }

    public static CreditCardRepayOutput buildCreditCardRepayV2Resp(YqbRepayResultResp src, Date createdAt) {
        TransResultStatus status = TransResultStatus.UNKNOWN;
        CreditCardRepayOutput resp = new CreditCardRepayOutput();
        if (src.getStatus() == YqbRepayResultResp.Status.SUCCESS) {
            status = TransResultStatus.SUCCESS;
        } else if (src.getStatus() == YqbRepayResultResp.Status.FAILURE || src.getStatus() == YqbRepayResultResp.Status.CLOSED) {
            status = TransResultStatus.FAILED;
        } else if (StringUtils.equals(src.getRespCode(), "311024") && TimeUtils.overtime(createdAt)) {
            status = TransResultStatus.FAILED;
        }
        resp.setStatus(status);
        resp.setRespCode(src.getRespCode() + "_" + src.getTransCode());
        resp.setRespMsg(src.getRespMsg() + "_" + src.getTransDesc());
        resp.setDevelopMsg(src);
        return resp;
    }

    public static PaymentTransInfo assemblePaymentTransBo(CreditCardPreSignCardInput input, YqbSignApplyResp resp, String bankName, String orderNo) {
        PaymentTransInfo paymentTransBo = new PaymentTransInfo();
        paymentTransBo.setOrderNo(orderNo);
        paymentTransBo.setResult(TransResultStatus.UNKNOWN.toString());
        if (BooleanUtils.isFalse(resp.getSendVcode()) && StringUtils.isNotBlank(resp.getBankId())) {
            paymentTransBo.setResult(TransResultStatus.SUCCESS.toString());
        }
        //记录签约数据
        paymentTransBo.setCardNo(input.getCardNo());
        paymentTransBo.setCardType(CardType.DEBIT.toString());
        paymentTransBo.setCertificateNo(input.getIdNo());
        paymentTransBo.setName(input.getUserName());
        paymentTransBo.setThirdPartyChannel(CreditCardPayChannel.PAF_PAY.toString());
        paymentTransBo.setThirdPartyCode(resp.getRespCode());
        paymentTransBo.setThirdPartyMessage(resp.getRespMsg());
        paymentTransBo.setThirdPartyMerchSerial(resp.getTraceNo());
        paymentTransBo.setBizSerial(input.getBizSerial());
        paymentTransBo.setUid(input.getUid());
        paymentTransBo.setBizCode(BizCodeEnum.CREDIT_CARD_REPAY.name());
        paymentTransBo.setThirdPartyMerchId(resp.getMerchantId());
        paymentTransBo.setMobile(input.getMobile());

        PaymentTransInfo.SignLog signLog = new PaymentTransInfo.SignLog();
        signLog.setVerifyVcode(resp.getSendVcode());
        signLog.setBankCardId(resp.getBankId());
        signLog.setTraceNo(resp.getTraceNo());
        signLog.setTransId(resp.getTraceNo());
        signLog.setStatusOriginal(resp.getRespCode() + "_" + resp.getRespMsg());

        PaymentTransInfo.Extend extend = paymentTransBo.fetchExtend();
        extend.setDebitCardName(bankName);
        extend.setDebitCardNo(input.getCardNo());
        extend.setSignLog(signLog);
        return paymentTransBo;
    }
}
