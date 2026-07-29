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
 * 优惠金额计算
 *
 * @author zfl
 * @date 2025/6/15 09:42
 */
public class CouponAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        AmountBO couAmount = componentAmount.get(AmountSplitType.COUPON);
        AmountBO oriAmount = componentAmount.get(AmountSplitType.ORIG);
        ExceptionUtils.checkArgument(couAmount != null, "couponComponentChange is null");
        ExceptionUtils.checkArgument(oriAmount != null, "oriComponentChange is null");
        if (DigitalUtils.minus(oriAmount.getPostVal(), couAmount.getPostVal()) == 0) {
            ExceptionUtils.checkArgument(subComponentAmount.get(AmountSplitType.ORIG) != null, "subOriComponentChange is null");
            return subComponentAmount.get(AmountSplitType.ORIG).getPostVal();
        } else {
            return new BigDecimalBuilder(BigDecimalUtil.build(couAmount.getPostVal()))
                    .multiply(splitSubData.getSplitRatio()).intScale().intValue();
        }
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.COUPON;
    }
}
