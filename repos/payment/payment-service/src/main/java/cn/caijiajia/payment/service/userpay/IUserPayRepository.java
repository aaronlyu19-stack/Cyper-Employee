package cn.caijiajia.payment.service.userpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.domain.dto.PaymentTransInfo;

public interface IUserPayRepository {

    /**
     * 预处理用户支付事件
     * @param entityTypeEnum 实体类型
     * @param paymentTransInfo 交易信息
     */
    void preUserPayEvent(EntityTypeEnum entityTypeEnum, PaymentTransInfo paymentTransInfo);

}
