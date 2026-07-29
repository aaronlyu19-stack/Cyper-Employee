package cn.caijiajia.payment.service.paychannel.lianlianpay.client.actualclient;

import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.PostMsg;
import cn.caijiajia.payment.service.paychannel.lianlianpay.client.dto.inner.req.InstantPayResultInnerReq;

/**
 * @author liMingLiang
 * @date 2019/9/3
 */
public interface ILianLianPayActualClient {

    /**
     * 付款申请API
     */
    String instantPay(PostMsg postMsg);

    /**
     * 确认付款API
     */
    default String instantPayConfirm(PostMsg postMsg) {
        throw new UnsupportedOperationException("该API未验证");
    }

    /**
     * 付款结果查询API
     *
     * @param postMsg
     */
    String instantPayResult(InstantPayResultInnerReq postMsg);
}
