package cn.caijiajia.payment.service.paychannel.baofoo.util;

import cn.caijiajia.payment.common.constant.PayStatus;
import cn.caijiajia.payment.domain.bo.validation.CardValidationRequestForm;
import cn.caijiajia.payment.common.enums.ValidationResultEnum;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooCardVerifyReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.resp.BaoFooCardVerifyResp;

/**
 * @author liMingLiang
 * @date 2019/10/12
 */
public class BaoFooBoBuilder {

    private BaoFooBoBuilder() {
    }

    public static  BaoFooCardVerifyReq buildBaoFooCardVerifyReq(CardValidationRequestForm form, String bizSerial) {
        return BaoFooCardVerifyReq.builder()
            .bizCode(form.getBizCode())
            .bizSerial(bizSerial)
            .cardType(form.getCardType())
            .cardNo(form.getCardNo())
            .idNo(form.getCertificateNo())
            .mobile(form.getMobile())
            .name(form.getName())
            .uid(form.getUid())
            .build();
    }

    public static BaoFooCardVerifyResp buildCardVerifyRespForRespError(Exception e) {
        BaoFooCardVerifyResp resp;
        resp = BaoFooCardVerifyResp.builder()
            .status(PayStatus.UNKNOWN)
            .retCode(ValidationResultEnum.UNKNOWN.name())
            .retMsg(e.getMessage())
            .build();
        return resp;
    }
}
