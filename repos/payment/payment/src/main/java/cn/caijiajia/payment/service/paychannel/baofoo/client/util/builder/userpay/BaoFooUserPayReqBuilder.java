package cn.caijiajia.payment.service.paychannel.baofoo.client.util.builder.userpay;

import cn.caijiajia.payment.domain.bo.manage.BaoFooPayProperty;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooUserPayInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooUserPayResultInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.inner.req.BaoFooUserPayShareResultInnerReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayResultReq;
import cn.caijiajia.payment.service.paychannel.baofoo.client.dto.req.BaoFooUserPayShareResultReq;

/**
 * @author liMingLiang
 * @date 2019/10/16
 */
public class BaoFooUserPayReqBuilder {

    private BaoFooUserPayReqBuilder() {
    }

    public static BaoFooUserPayInnerReq buildRepayReq(BaoFooUserPayReq req, BaoFooPayProperty property) {
        return BaoFooUserPayInnerReq.builder()
            .payCode(req.getBankCode())
            .cardNo(req.getCardNo())
            .idNo(req.getIdNo())
            .name(req.getName())
            .mobile(req.getMobile())
            .bizSerial(req.getBizSerial())
            .transSerialNo(req.getBizSerial())
            .amount(req.getAmount())
            .reqReserved(req.getUid())
            .launchTime(req.getLaunchTime())
            .merchantId(property.getMerchantId())
            .terminalId(property.getTerminalId())
            .build();
    }

    public static BaoFooUserPayResultInnerReq buildRepayResultReq(BaoFooUserPayResultReq req, BaoFooPayProperty property) {
        return BaoFooUserPayResultInnerReq.builder()
            .launchTime(req.getLaunchTime())
            .merchantId(property.getMerchantId())
            .terminalId(property.getTerminalId())
            .transSerialNo(req.getBizSerial())
            .originTransId(req.getOriginBizSerial())
            .build();
    }

    public static BaoFooUserPayShareResultInnerReq buildRepayShareResultReq(BaoFooUserPayShareResultReq req, BaoFooPayProperty property) {
        return BaoFooUserPayShareResultInnerReq.builder()
            .merchantId(property.getMerchantId())
            .terminalId(property.getTerminalId())
            .transSerialNo(req.getBizSerial()) // 对应trans_log.merchSerial
            .originTransId(req.getOriginBizSerial())
            .reqReserved(req.getOriginBizSerial())
            .build();
    }
}
