package cn.caijiajia.payment.domain.bo.common.decision.output;

import lombok.Data;

/**
 * ChannelSupportBankNameListInput
 *
 * @author kancy
 * @date 2020/11/11 0:10
 */
@Data
public class ChannelSupportBankNameListOutput {
    /**
     * 渠道类型
     */
    private String bankNames;
}
