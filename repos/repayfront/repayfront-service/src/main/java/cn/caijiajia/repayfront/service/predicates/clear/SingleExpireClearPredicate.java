package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.SINGLE_EXPIRE_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 单期到期结清
 */
@Component
@Slf4j
public class SingleExpireClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {

        if (stagePlanBo.getDays() == 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 最后一期到期结清
            if (repayRuleBo.getClearExpireOnlyLastPlan() != null && repayRuleBo.getClearExpireOnlyLastPlan()) {
                throw new RepayFrontBizException(SINGLE_EXPIRE_CLEAR);
            }
        }

        return true;
    }


}
