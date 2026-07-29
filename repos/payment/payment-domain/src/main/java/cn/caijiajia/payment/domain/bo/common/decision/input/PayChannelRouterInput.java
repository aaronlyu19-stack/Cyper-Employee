package cn.caijiajia.payment.domain.bo.common.decision.input;

import lombok.Data;

/**
 * PayChannelRouterInput
 *
 * @author kancy
 * @date 2020/11/11 0:19
 */
@Data
public class PayChannelRouterInput extends ChannelRouterInput {
    /**
     * 支付金额，单位元
     */
    private Double payAmount;
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行卡类型
     * CREDIT、DEBIT
     */
    private String bankCardType;

    private String bizCode;

    /**
     * 指定渠道
     */
    private String designatedChannel;

    /**
     * 用户来源
     */
    private String requestChannel;

}
