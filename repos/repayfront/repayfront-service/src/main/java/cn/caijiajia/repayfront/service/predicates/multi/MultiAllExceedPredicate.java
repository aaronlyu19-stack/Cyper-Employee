package cn.caijiajia.repayfront.service.predicates.multi;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_ALL_EXCEED_REPAY;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期全都是逾期的非结清还款
 */
@Component
public class MultiAllExceedPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {

        if (stagePlanBo.getExceedCnt() == stagePlanBo.getInputStagePlanTotal()) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 都得逾期的订单，不允许一起还款，如有配置，传入分期非第一期不可以还款，
            if (repayRuleBo.getMultiRepayOnlyExceed() != null && repayRuleBo.getMultiRepayOnlyExceed()
                    && !stagePlanBo.getInputFirstStagePlanNo().equals(stagePlanBo.getStagePlanNo())) {
                throw new RepayFrontBizException(MULTI_ALL_EXCEED_REPAY);
            }
        }


        return true;
    }


}
