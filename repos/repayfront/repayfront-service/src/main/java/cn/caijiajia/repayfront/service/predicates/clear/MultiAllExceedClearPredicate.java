package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_ALL_EXCEED_CLEAR;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期全都是逾期的结清
 */
@Component
public class MultiAllExceedClearPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getExceedCnt() == stagePlanBo.getInputStagePlanTotal()) {

            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 都得逾期的订单结清，不允许还款，如有配置，那最后一期拒绝
            if (repayRuleBo.getClearOnlyContainExceed() != null && repayRuleBo.getClearOnlyContainExceed()
                    && stagePlanBo.getStageTotal().equals(stagePlanBo.getStageNo())) {
                throw new RepayFrontBizException(MULTI_ALL_EXCEED_CLEAR);
            }
        }


        return true;
    }


}
