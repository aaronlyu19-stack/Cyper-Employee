package cn.caijiajia.paymentengine.service.performer.impl;

import cn.caijiajia.payment.common.bo.SignLogBo;
import cn.caijiajia.payment.common.req.BindCardParamsReq;
import cn.caijiajia.payment.common.req.SignLogReq;
import cn.caijiajia.payment.common.resp.BindCardParamsResp;
import cn.caijiajia.payment.common.resp.SignLogResp;
import cn.caijiajia.paymentengine.common.configuration.PaymentEngineConfigFunctions;
import cn.caijiajia.paymentengine.common.constant.CommonConst;
import cn.caijiajia.paymentengine.common.enums.HBCodeType;
import cn.caijiajia.paymentengine.common.enums.TransTagEnum;
import cn.caijiajia.paymentengine.domain.bo.card.CardTrans;
import cn.caijiajia.paymentengine.feign.impl.PaymentValidationClient;
import cn.caijiajia.paymentengine.service.card.ICardTransService;
import cn.caijiajia.paymentengine.service.performer.IOnceBindCardPerformer;
import cn.caijiajia.paymentengine.util.DateUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/11/06 14:42
 */
@Slf4j
@Service("paymentOnceBindCardPerformer")
public class PaymentOnceBindCardPerformerImpl implements IOnceBindCardPerformer {

    @Autowired
    private PaymentValidationClient paymentValidationClient;
    @Autowired
    private ICardTransService cardTransService;
    @Autowired
    private PaymentEngineConfigFunctions configFunctions;

    @Override
    public BindCardParamsResp getPayParams(BindCardParamsReq req) {
        return paymentValidationClient.getAppSignParams(req);
    }

    @Override
    public void queryResult(CardTrans cardTrans) {

        SignLogReq signLogReq = new SignLogReq();
        signLogReq.setPageNum(1);
        signLogReq.setPageSize(1);
        signLogReq.setBizSerial(cardTrans.getTransSerial());
        signLogReq.setUid(cardTrans.getUid());
        signLogReq.setType(cardTrans.getSubTransType());
        SignLogResp signLogResp = paymentValidationClient.getSignLog(signLogReq);
        if(signLogResp == null || CollectionUtils.isEmpty(signLogResp.getRecords())){
            return;
        }
        SignLogBo signLogBo = signLogResp.getRecords().get(0);
        if(!(CommonConst.SUCCESS.equals(signLogBo.getStatus()) || CommonConst.FAILED.equals(signLogBo.getStatus()))){
            return;
        }
        CardTrans updCardTrans = new CardTrans();
        updCardTrans.setTransSerial(cardTrans.getTransSerial());
        updCardTrans.setFinishedAt(DateUtil.getNowDate());
        updCardTrans.setCardNo(signLogBo.getCardNo());
        updCardTrans.setOuterOrderNo(signLogBo.getThirdPartyMerchSerial());
        updCardTrans.setBankName(signLogBo.getBankName());
        updCardTrans.setBankMobile(signLogBo.getMobile());
        if(CommonConst.SUCCESS.equals(signLogBo.getStatus())){
            cardTrans.setTransTag(TransTagEnum.SIGN_SUCCESS);
            updCardTrans.setTransTag(TransTagEnum.SIGN_SUCCESS);
        }
        if(CommonConst.FAILED.equals(signLogBo.getStatus())){
            cardTrans.setTransTag(TransTagEnum.SIGN_FAILED);
            updCardTrans.setTransTag(TransTagEnum.SIGN_FAILED);
            updCardTrans.setStatusDesc(signLogBo.getThirdPartyResult());
            updCardTrans.setHbCode(configFunctions.convert2HBCode(signLogBo.getHbCode(), signLogBo.getThirdPartyResult(),HBCodeType.ONE_CLICK_BIND_CARD));
        }
        cardTransService.updateByTransSerial(updCardTrans);
    }
}
