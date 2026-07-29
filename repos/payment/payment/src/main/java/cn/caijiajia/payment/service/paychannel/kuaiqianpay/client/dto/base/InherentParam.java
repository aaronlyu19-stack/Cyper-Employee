package cn.caijiajia.payment.service.paychannel.kuaiqianpay.client.dto.base;

import cn.caijiajia.payment.service.paychannel.kuaiqianpay.constants.KqBizType;

/**
 * @author liMingLiang
 * @date 2019-05-15
 */
public interface InherentParam {

    /**
     * 获得业务类型
     */
    KqBizType obtainKqBizType();
}
