package cn.caijiajia.payment.domain.bo.withdraw;

import cn.caijiajia.payment.common.constant.MerchPayWayEnum;
import cn.caijiajia.payment.common.constant.PayToolEnum;
import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class WithdrawResultQueryInput {

    /**
     * 渠道编号
     */
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 申请流水号
     */
    private String bizSerial;

}
