package cn.caijiajia.repayfront.service.predicates.check;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Created by zengxiaojie on 2019/07/04.
 * docking服务降级，所有分期都不能还
 */
@Component
public class CheckDownGradingPredicate implements Predicate<List<RepayOrderBo>> {

    @Override
    public boolean apply(@Nullable List<RepayOrderBo> repayOrderBoList) {
        repayOrderBoList.forEach(repayOrderBo -> {
            if (repayOrderBo.isDownGrading()) {
                throw new RepayFrontBizException(ErrorResponseConstants.DOCKING_DOWNGRADING);
            }
        });
        return true;
    }
}
