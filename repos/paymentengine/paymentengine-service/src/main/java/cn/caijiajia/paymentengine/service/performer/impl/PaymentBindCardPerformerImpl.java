package cn.caijiajia.paymentengine.service.performer.impl;

import cn.caijiajia.payment.common.constant.ValidationResultStatus;
import cn.caijiajia.payment.common.req.DoValidationCardReq;
import cn.caijiajia.payment.common.req.PreValidationCardReq;
import cn.caijiajia.payment.common.resp.ContractValidationResp;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.ChannelBindCardResult;
import cn.caijiajia.paymentengine.common.enums.HBCode;
import cn.caijiajia.paymentengine.domain.bo.card.TryBindCardParams;
import cn.caijiajia.paymentengine.domain.bo.card.BindCardResult;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.performer.IBindCardPerformer;
import cn.caijiajia.paymentengine.util.PEExceptionUtils;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

/**
 * @description: payment渠道绑卡
 * @author: wuqingwu
 * @create: 2021/12/02 13:50
 */
@Service("paymentBindCardPerformer")
public class PaymentBindCardPerformerImpl implements IBindCardPerformer {

    private static final String PAYMENT_BIZ_CODE_COMMON = "CCREPAY";
    private static final Integer PAYMENT_NO_CHANNEL_RETURN_CODE = 20005;
    @Autowired
    private PaymentValidationClient paymentValidationClient;

    @Override
    public BindCardResult tryBindCard(TryBindCardParams tryBindCardParams) {
        PreValidationCardReq validationCardReq = PreValidationCardReq.builder()
                .uid(tryBindCardParams.getUid())
                .cardNo(tryBindCardParams.getCardNo())
                .cardType(tryBindCardParams.getCardType().name())
                .certificateNo(tryBindCardParams.getCertificateNo())
                .mobile(tryBindCardParams.getBankMobile())
                .name(tryBindCardParams.getUserName())
                .bizCode(PAYMENT_BIZ_CODE_COMMON)
                .prioritySignChannelList(tryBindCardParams.getPaymentSignChannelList())
                .signContractScene(tryBindCardParams.getSceneCode().name())
                .loanLifeToken(tryBindCardParams.getLoanLifeToken())
                .channel(tryBindCardParams.getCardChannel())
                .build();
        Integer amount = calAmt(tryBindCardParams.getExtInfo());
        if (amount != null) {
            validationCardReq.setAmount(amount);
        }
        ContractValidationResp validationResp = paymentValidationClient.preValidationCardV2(validationCardReq);
        if (validationResp == null || validationResp.getStatus() == null) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        ChannelBindCardResult channelBindCardResult = getResult(validationResp.getStatus());
        //渠道已绑定该卡，不需要再次发码
        if (channelBindCardResult.isSuccessStatus() && !validationResp.getSendVCode()) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_NOT_SEND_CODE_ERROR);
        }
        //无可用渠道，涉及非数禾支持的17家银行、所有渠道都已绑定俩个场景。
        if (channelBindCardResult.isFailedStatus() && !validationResp.getSendVCode() && PAYMENT_NO_CHANNEL_RETURN_CODE.equals(validationResp.getHbCode())) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_NOT_SEND_CODE_ERROR);
        }
        return BindCardResult.builder()
                .verifyToken(validationResp.getTransSerial())
                .result(channelBindCardResult)
                .channelCode(String.valueOf(validationResp.getHbCode()))
                .message(StringUtils.isNotBlank(validationResp.getThirdPartyMessage()) ? validationResp.getThirdPartyMessage() : validationResp.getMessage())
                .build();
    }

    private Integer calAmt(Map<String, Object> extInfo) {
        if(MapUtils.isEmpty(extInfo)){
            return null;
        }
        Object amount = extInfo.get(CommonConst.AMOUNT);
        if(amount instanceof Integer){
            return (Integer) amount;
        }
        return null;
    }

    private ChannelBindCardResult getResult(ValidationResultStatus status) {
        if (status == ValidationResultStatus.SUCCESS) {
            return ChannelBindCardResult.SUCCESS;
        }
        return ChannelBindCardResult.FAILED;
    }


    @Override
    public BindCardResult confirmBindCard(TryBindCardParams tryBindCardParams) {
        DoValidationCardReq validationCardReq = DoValidationCardReq.builder()
                .uid(tryBindCardParams.getUid())
                .name(tryBindCardParams.getUserName())
                .bizCode(PAYMENT_BIZ_CODE_COMMON)
                .cardNo(tryBindCardParams.getCardNo())
                .cardType(tryBindCardParams.getCardType().name())
                .certificateNo(tryBindCardParams.getCertificateNo())
                .mobile(tryBindCardParams.getBankMobile())
                .transSerial(tryBindCardParams.getVerifyToken())
                .verfCode(tryBindCardParams.getVerifyValue())
                .build();

        ContractValidationResp validationResp = paymentValidationClient.doValidationCard(validationCardReq);
        if (validationResp == null || validationResp.getStatus() == null) {
            throw PEExceptionUtils.newServerException(HBCode.BIND_CARD_CHANNEL_ERROR);
        }
        return BindCardResult.builder()
                .result(getResult(validationResp.getStatus()))
                .channelCode(String.valueOf(validationResp.getHbCode()))
                .message(StringUtils.isNotBlank(validationResp.getThirdPartyMessage()) ? validationResp.getThirdPartyMessage() : validationResp.getMessage())
                .build();
    }

    /**
     * 正常不会调用此方法，为了代码完整性，防止NPE，返回失败。
     */
    @Override
    public BindCardResult queryBindCardResult(TryBindCardParams tryBindCardParams) {
        return BindCardResult.builder()
                .result(ChannelBindCardResult.FAILED)
                .build();
    }


}
