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
 * 调整金额
 * @author zfl
 * @date 2025/6/15 09:43
 */
public class AdjustAmountSplitImpl implements IAmountSplit {

    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        AmountBO oriAmount = componentAmount.get(AmountSplitType.ORIG);
        AmountBO couAmount = componentAmount.get(AmountSplitType.COUPON);
        AmountBO adjAmount = componentAmount.get(AmountSplitType.ADJUST);
        ExceptionUtils.checkArgument(couAmount != null, "couponComponentChange is null");
        ExceptionUtils.checkArgument(oriAmount != null, "oriComponentChange is null");
        ExceptionUtils.checkArgument(adjAmount != null, "oriComponentChange is null");
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        if (DigitalUtils.minus(oriAmount.getPostVal(), adjAmount.getPostVal(), couAmount.getPostVal()) == 0) {
            ExceptionUtils.checkArgument(subComponentAmount.get(AmountSplitType.ORIG) != null, "subOriComponentChange is null");
            ExceptionUtils.checkArgument(subComponentAmount.get(AmountSplitType.COUPON) != null, "subCouponComponentChange is null");
            return DigitalUtils.minus(subComponentAmount.get(AmountSplitType.ORIG).getPostVal(), subComponentAmount.get(AmountSplitType.COUPON).getPostVal());
        } else {
            return new BigDecimalBuilder(BigDecimalUtil.build(componentAmount.get(AmountSplitType.ADJUST).getPostVal()))
                    .multiply(splitSubData.getSplitRatio()).intScale().intValue();
        }
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.ADJUST;
    }
}
