package cn.caijiajia.loancore.function.fee.split.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.IAmountSplit;
import cn.caijiajia.loancore.function.util.BigDecimalBuilder;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.DigitalUtils;
import cn.caijiajia.loancore.function.util.ExceptionUtils;

import java.util.Map;

/**
 * 实退款金额
 * @author zfl
 * @date 2025/6/15 09:43
 */
public class RefundedAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        AmountBO refundedAmount = componentAmount.get(AmountSplitType.REFUNDED);
        AmountBO refundAmount = componentAmount.get(AmountSplitType.REFUND);
        ExceptionUtils.checkArgument(refundedAmount != null, "refundedComponentChange is null");
        ExceptionUtils.checkArgument(refundAmount != null, "refundComponentChange is null");
        if (DigitalUtils.minus(refundAmount.getPostVal(), refundedAmount.getPostVal()) == 0) {
            ExceptionUtils.checkArgument(subComponentAmount.get(AmountSplitType.REFUND) != null, "subRefundComponentChange is null");
            return subComponentAmount.get(AmountSplitType.REFUND).getPostVal();
        } else {
            return new BigDecimalBuilder(BigDecimalUtil.build(refundedAmount.getPostVal()))
                    .multiply(splitSubData.getSplitRatio()).intScale().intValue();
        }
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.REFUNDED;
    }
}
