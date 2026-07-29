package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.DateUtil;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * 传入分期的首期还款日限制检查
 * @author zengxiaojie
 * @date 2019/07/05
 */
@Component
public class FirstRepayLimitOfflinePredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (isFirstRepayLimit(repayOrderBo)) {
            throw new RepayFrontBizException(ErrorResponseConstants.FIRST_LIMIT);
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
