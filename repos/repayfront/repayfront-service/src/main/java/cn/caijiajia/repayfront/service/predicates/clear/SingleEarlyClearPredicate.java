package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.SINGLE_EARLY_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 单期提前结清
 */
@Component
public class SingleEarlyClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {

        if (stagePlanBo.getDays() > 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 只包含最后一期的提前结清 不允许还款
            if (repayRuleBo.getClearEarlyOnlyLastPlan() != null && repayRuleBo.getClearEarlyOnlyLastPlan()) {
                throw new RepayFrontBizException(SINGLE_EARLY_CLEAR);
            }

            if(!repayRuleBo.isChangeNewRuleGrayFlag()){
                // 不包含逾期的订单结清
                if (repayRuleBo.getClearNotContainExceed() != null
                        && repayRuleBo.getClearNotContainExceed()
                        && isAllowSingleEarlyRepay(repayRuleBo, stagePlanBo.getDays())) {
                    throw new RepayFrontBizException(SINGLE_EARLY_CLEAR);
                }
            }

        }

        return true;
    }

    private boolean isAllowSingleEarlyRepay(RepayRuleBo repayRuleBo, Integer days) {
        if (repayRuleBo.getEarlyRepayLimitDays() != null
                && days.compareTo(repayRuleBo.getEarlyRepayLimitDays()) > 0) {
            // true表示要置灰
            return true;
        }

        return false;
    }

}
