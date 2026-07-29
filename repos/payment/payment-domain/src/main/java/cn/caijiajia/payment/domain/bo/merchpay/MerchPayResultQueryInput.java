package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.constant.EntityTypeEnum;
import cn.caijiajia.payment.common.constant.MerchPayWayEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class MerchPayResultQueryInput {

    /**
     * 渠道编号
     */
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 申请流水号
     */
    private String bizSerial;

    /**
     * 代付方式
     */
    private MerchPayWayEnum merchPayWayEnum;

    /**
     * 支付工具
     */
    private PayToolEnum payToolEnum;

    /**
     * 正向交易流水号，退款场景会使用
     */
    private String userPayMerchSerial;

    /**
     * 主体
     */
    private EntityTypeEnum entityTypeEnum;
}
