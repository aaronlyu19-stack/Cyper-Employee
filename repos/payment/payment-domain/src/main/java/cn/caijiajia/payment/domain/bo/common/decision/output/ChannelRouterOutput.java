package cn.caijiajia.payment.domain.bo.common.decision.output;

import lombok.Data;

/**
 * ChannelRouterOutput
 *
 * @author kancy
 * @date 2020/11/11 0:03
 */
@Data
public class ChannelRouterOutput {

    private String decisionResult;
    private String decisionCode;
    private String availableChannels;
    private String decisionMessage;

    /**
     * map
     * key=value,key1=value1,key2=value2
     */
    private String channelCostInfo;
}
