package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.loan.common.constants.StagePlanStatus;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

/**
 * Created by zengxiaojie on 2019/07/05.
 * 分期是否代扣中
 */
@Component
public class CheckPlanWithholdPredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (isThirdPay(repayOrderBo)) {
            throw new RepayFrontBizException(ErrorResponseConstants.REPAY_THIRD_PAYING);
        }

        return true;
    }

    private boolean isThirdPay(RepayOrderBo repayOrderBo) {
        Long withholdCount = repayOrderBo.getRepayPlanBoList().stream()
                .filter(stagePlanBo -> StagePlanStatus.THIRD_PAYING.name().equals(stagePlanBo.getStatus()))
                .collect(Collectors.counting());
        return withholdCount > 0 ? true : false;
    }

}
