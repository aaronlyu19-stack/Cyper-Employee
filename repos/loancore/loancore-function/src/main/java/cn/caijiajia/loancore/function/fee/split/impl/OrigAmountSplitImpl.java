package cn.caijiajia.loancore.function.fee.split.impl;

import cn.caijiajia.loancore.common.bean.AmountBO;
import cn.caijiajia.loancore.common.type.AmountSplitType;
import cn.caijiajia.loancore.function.bo.input.SplitSubData;
import cn.caijiajia.loancore.function.fee.split.IAmountSplit;
import cn.caijiajia.loancore.function.util.BigDecimalBuilder;
import cn.caijiajia.loancore.function.util.BigDecimalUtil;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import org.apache.commons.collections.MapUtils;

import java.util.Map;

/**
 * 原始金额（ORIG）的拆分策略实现类
 * @author zfl
 * @date 2025/6/15 09:41
 */
public class OrigAmountSplitImpl implements IAmountSplit {
    @Override
    public Integer split(AmountSplitType componentAmountType, Map<AmountSplitType, AmountBO> componentAmount,
                         SplitSubData splitSubData) {
        ExceptionUtils.checkArgument(componentAmount.get(AmountSplitType.ORIG) != null, "oriComponentChange is null");
        if(MapUtils.isNotEmpty(splitSubData.getRechargeSubComponentAmount()) && splitSubData.getRechargeSubComponentAmount().get(AmountSplitType.ORIG) != null){
            return splitSubData.getRechargeSubComponentAmount().get(AmountSplitType.ORIG).getPostVal();
        }
        return new BigDecimalBuilder(BigDecimalUtil.build(componentAmount.get(AmountSplitType.ORIG).getPostVal()))
                .multiply(splitSubData.getSplitRatio()).intScale().intValue();
    }

    @Override
    public AmountSplitType getAmountType() {
        return AmountSplitType.ORIG;
    }
}
