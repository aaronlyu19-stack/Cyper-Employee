package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.SINGLE_EXCEED_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 单期逾期结清
 */
@Component
public class SingleExceedClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {

        if (stagePlanBo.getDays() < 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();
            if (repayRuleBo.getClearExceedOnlyLastPlan() != null
                    && repayRuleBo.getClearExceedOnlyLastPlan()) {
                throw new RepayFrontBizException(SINGLE_EXCEED_CLEAR);
            }
        }

        return true;
    }


}
