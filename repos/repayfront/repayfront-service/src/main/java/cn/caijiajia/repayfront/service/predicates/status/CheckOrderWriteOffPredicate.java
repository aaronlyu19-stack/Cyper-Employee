package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

/**
 * Created by zengxiaojie on 2019/07/04.
 * 订单状态是否处于出让状态
 */
@Component
public class CheckOrderWriteOffPredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (repayOrderBo.isWriteOff()) {
            throw new RepayFrontBizException(ErrorResponseConstants.SOLD);
        }

        return true;
    }


}
