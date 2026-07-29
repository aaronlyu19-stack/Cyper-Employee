package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_NO_EXCEED_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期不包含逾期结清
 */
@Component
public class MultiNoExceedClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getExceedCnt() == 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 最后一期不能还
            if (repayRuleBo.getClearNotContainExceed() != null && repayRuleBo.getClearNotContainExceed()
                    && stagePlanBo.getStageTotal().equals(stagePlanBo.getStageNo())) {
                throw new RepayFrontBizException(MULTI_NO_EXCEED_CLEAR);
            }
        }

        return true;
    }


}
