package cn.caijiajia.channelcoreapi.domain.repay;

import cn.caijiajia.channelcoreapi.constants.repay.GuaranteeDeductStatus;
import cn.caijiajia.channelcoreapi.domain.channelgw.BaseChannelGwResult;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import lombok.experimental.Accessors;

/**
 * 融担渠道代扣查询网关返回结果
 *
 * @author liuchenglong
 * @date 2025-10-10 16:26
 */
@Getter
@Setter
@ToString
@Accessors(chain = true)
public class GuaranteeDeductQueryGwResult extends BaseChannelGwResult {

    /**
     * 渠道代扣状态
     */
    private GuaranteeDeductStatus deductStatus;
    /**
     * 扣款成功金额，单位为分。记录该笔扣款中成功扣款的具体金额。
     */
    private Integer deductSuccessAmount;
}
