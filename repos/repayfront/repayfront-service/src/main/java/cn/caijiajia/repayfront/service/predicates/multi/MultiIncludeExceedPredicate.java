package cn.caijiajia.repayfront.service.predicates.multi;

import cn.caijiajia.repayfront.util.DateUtil;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.Date;

import static cn.caijiajia.repayfront.common.vo.ErrorResponseConstants.MULTI_INCLUDE_EXCEED_REPAY;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 多期包含逾期非结清还款
 */
@Component
public class MultiIncludeExceedPredicate implements Predicate<StagePlanBo> {

    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        if (stagePlanBo.getExceedCnt() > 0 && stagePlanBo.getExceedCnt() != stagePlanBo.getInputStagePlanTotal()) {
            Integer days = DateUtil.daysBetween(DateUtil.getStartDateTimeOfDay(new Date()), stagePlanBo.getRepaymentDate());

            RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();

            if (repayRuleBo.getMultiRepayContainExceed() != null && repayRuleBo.getMultiRepayContainExceed()
                    && days >= 0) {
                throw new RepayFrontBizException(MULTI_INCLUDE_EXCEED_REPAY);
            }
        }

        return true;
    }


}
