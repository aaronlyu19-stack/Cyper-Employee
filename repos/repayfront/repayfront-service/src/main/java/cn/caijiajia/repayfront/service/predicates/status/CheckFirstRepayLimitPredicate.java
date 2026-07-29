package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayLimitConf;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 传入分期的首期还款日限制检查
 */
@Component
public class CheckFirstRepayLimitPredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {

        //走新校验逻辑，只针对提前结清场景进行校验
        if(repayOrderBo.getRepayRule().isChangeNewRuleGrayFlag()) {
            if(repayOrderBo.isEarlyClearRepay() && isFirstRepayLimit(repayOrderBo)){
                RepayLimitConf repayLimit = repayOrderBo.getRepayRule().getRepayLimit();
                throw new RepayFrontBizException(ErrorResponseConstants.FIRST_LIMIT.getCode(), repayLimit.getMessage());
            }
            return true;
        }
        //走老校验逻辑，任一还款场景
        if (isFirstRepayLimit(repayOrderBo)) {
            RepayLimitConf repayLimit = repayOrderBo.getRepayRule().getRepayLimit();
            throw new RepayFrontBizException(ErrorResponseConstants.FIRST_LIMIT.getCode(), repayLimit.getMessage());
        }

        return true;
    }

    /**
     * 查询是否首期还款限制
     *
     * @param repayOrderBo
     * @return
     */
    private boolean isFirstRepayLimit(RepayOrderBo repayOrderBo) {
        if (repayOrderBo.getRepayRule() == null || repayOrderBo.getRepayRule().getRepayLimit() == null) {
            return false;
        }

        Date limitRepayDate = DateUtil.addDays(repayOrderBo.getFirstInterestDate(),
                repayOrderBo.getRepayRule().getRepayLimit().getLimitDays());

        // 后面日期 - 前面日期 <= 0, 说明还没过首期还款日限制，此时不能还款
        return DateUtil.daysBetween(limitRepayDate, new Date()) <= 0;
    }

}
