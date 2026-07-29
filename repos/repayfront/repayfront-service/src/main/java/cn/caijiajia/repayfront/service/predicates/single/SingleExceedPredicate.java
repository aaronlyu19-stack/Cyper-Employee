package cn.caijiajia.repayfront.service.predicates.single;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.SINGLE_EXCEED_REPAY;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 单期逾期非结清
 */
@Component
public class SingleExceedPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getDays() < 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 如果配置了不允许单笔逾期还
            if ((repayRuleBo.getExceedRepay() != null && repayRuleBo.getExceedRepay())) {
                throw new RepayFrontBizException(SINGLE_EXCEED_REPAY);
            }
        }

        return true;
    }


}
