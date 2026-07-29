package cn.caijiajia.payment.domain.bo.common.decision.output;

import lombok.Getter;
import lombok.Setter;

/**
 * 协议签约打重新签约标记
 */
@Setter
@Getter
public class ReSignContractRouterOutput extends ChannelRouterOutput{
    /**
     * 协议签约记录id
     */
    private String signContractOrderNo;

    /**
     * 重新签约标记，true：重新签约，false：不重新签约
     */
    private boolean reSignContract;

    /**
     * 协议签约渠道
     */
    private String thirdPartyChannel;
}
