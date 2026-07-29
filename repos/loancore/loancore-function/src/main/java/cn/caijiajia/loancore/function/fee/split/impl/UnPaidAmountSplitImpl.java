package cn.caijiajia.loancore.function.fee.split.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.IAmountSplit;
import cn.caijiajia.loancore.function.util.DigitalUtils;

import java.util.Map;

/**
 * 剩余应还金额拆分
 *
 * @author zfl
 * @date 2025/6/15 09:43
 */
public class UnPaidAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount, SplitSubData splitSubData) {
        Map<AmountSplitType, AmountBO> subComponentAmount = splitSubData.getSubComponentAmount();
        return DigitalUtils.minus(subComponentAmount.get(AmountSplitType.ORIG).getPostVal(),
                subComponentAmount.get(AmountSplitType.COUPON).getPostVal(),
                subComponentAmount.get(AmountSplitType.ADJUST).getPostVal(),
                subComponentAmount.get(AmountSplitType.PAID).getPostVal());
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.UNPAID;
    }

}
