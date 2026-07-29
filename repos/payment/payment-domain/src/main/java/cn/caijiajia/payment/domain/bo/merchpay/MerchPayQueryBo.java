package cn.caijiajia.payment.domain.bo.merchpay;

import cn.caijiajia.payment.common.enums.ThirdPartyChannel;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;

/**
 * 代扣查询
 *
 * @date 2021-10-31 16:54
 */
@Setter
@Getter
public class MerchPayQueryBo {

    /**
     * 渠道编号
     */
    protected ThirdPartyChannel thirdPartyChannel;

    /**
     * 申请流水号
     */
    private String bizSerial;

}
