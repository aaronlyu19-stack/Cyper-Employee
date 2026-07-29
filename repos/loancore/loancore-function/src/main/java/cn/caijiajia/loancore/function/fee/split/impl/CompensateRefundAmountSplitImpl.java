package cn.caijiajia.loancore.function.fee.split.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.IAmountSplit;
import cn.caijiajia.loancore.function.util.BigDecimalBuilder;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;

import java.util.Map;

/**
 * 补偿退款金额
 * @author zfl
 * @date 2025/6/15 09:43
 */
public class CompensateRefundAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        ExceptionUtils.checkArgument(componentAmount.get(AmountSplitType.COMPENSATE_REFUNDED) != null, "comRefundComponentChange is null");
        return new BigDecimalBuilder(BigDecimalUtil.build(componentAmount.get(AmountSplitType.COMPENSATE_REFUNDED).getPostVal()))
                .multiply(splitSubData.getSplitRatio()).intScale().intValue();
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.COMPENSATE_REFUNDED;
    }
}
