package cn.caijiajia.payment.domain.bo.common.decision.input;

import lombok.Data;

/**
 * ValidationCardChannelRouterInput
 *
 * @author kancy
 * @date 2020/11/11 0:19
 */
@Data
public class ValidationCardChannelRouterInput extends ChannelRouterInput{
    /**
     * 银行名称
     */
    private String bankName;
    /**
     * 银行卡类型
     * CREDIT、DEBIT
     */
    private String bankCardType;

}
