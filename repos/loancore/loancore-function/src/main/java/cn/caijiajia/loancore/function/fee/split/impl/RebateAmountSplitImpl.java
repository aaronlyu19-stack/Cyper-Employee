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
public class RebateAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        AmountBO rebateAmount = componentAmount.get(AmountSplitType.REBATE);
        AmountBO schdRebateAmount = componentAmount.get(AmountSplitType.SCHD_REBATE);
        ExceptionUtils.checkArgument(rebateAmount != null, "refundedComponentChange is null");
        ExceptionUtils.checkArgument(schdRebateAmount != null, "refundComponentChange is null");
        if (DigitalUtils.minus(schdRebateAmount.getPostVal(), rebateAmount.getPostVal()) == 0) {
            ExceptionUtils.checkArgument(subComponentAmount.get(AmountSplitType.SCHD_REBATE) != null, "subRefundComponentChange is null");
            return subComponentAmount.get(AmountSplitType.SCHD_REBATE).getPostVal();
        } else {
            return new BigDecimalBuilder(BigDecimalUtil.build(rebateAmount.getPostVal()))
                    .multiply(splitSubData.getSplitRatio()).intScale().intValue();
        }
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.REBATE;
    }
}
