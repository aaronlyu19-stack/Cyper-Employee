package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_INCLUDE_EXCEED_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期包含逾期结清
 */
@Component
public class MultiIncludeExceedClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getExceedCnt() > 0 && stagePlanBo.getExceedCnt() != stagePlanBo.getInputStagePlanTotal()) {

            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 最后一期置灰
            if (repayRuleBo.getClearContainExceed() != null && repayRuleBo.getClearContainExceed()
                    && stagePlanBo.getStageTotal().equals(stagePlanBo.getStageNo())) {
                throw new RepayFrontBizException(MULTI_INCLUDE_EXCEED_CLEAR);
            }
        }

        return true;
    }


}
