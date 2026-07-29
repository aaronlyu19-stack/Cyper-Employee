package cn.caijiajia.repayfront.service.predicates.multi;

import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_NO_EXCEED_REPAY;
import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.REPAY_ANY_REPAY;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期不包含逾期非结清还款
 */
@Component
public class MultiNoExceedPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getExceedCnt() == 0) {
            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            // 不是传入的最早一期，需要置灰
            if (repayRuleBo.getMultiRepayNotContainExceed() != null && repayRuleBo.getMultiRepayNotContainExceed()
                    && !stagePlanBo.getInputFirstStagePlanNo().equals(stagePlanBo.getStagePlanNo())) {

                if ("ANY_REPAY".equals(stagePlanBo.getProductType())) {
                    throw new RepayFrontBizException(REPAY_ANY_REPAY);
                }

                throw new RepayFrontBizException(MULTI_NO_EXCEED_REPAY);
            }
        }


        return true;
    }


}
