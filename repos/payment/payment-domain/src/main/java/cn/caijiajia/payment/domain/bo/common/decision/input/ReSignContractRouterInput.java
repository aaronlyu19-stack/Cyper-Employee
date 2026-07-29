package cn.caijiajia.payment.domain.bo.common.decision.input;

import lombok.Getter;
import lombok.Setter;

/**
 * 协议签约打重新签约标记
 */
@Setter
@Getter
public class ReSignContractRouterInput extends ChannelRouterInput{

    /**
     * 用户id
     */
    private String uid;

    /**
     * 扣款流水号
     */
    private String userPayBizSerial;

    /**
     * 扣款失败原因
     */
    private String userPayFailMessage;

    /**
     * 协议签约记录id
     */
    private String signContractOrderNo;

    /**
     * 协议号
     */
    private String signContractNo;

    /**
     * 渠道
     */
    private String thirdPartyChannel;

}
