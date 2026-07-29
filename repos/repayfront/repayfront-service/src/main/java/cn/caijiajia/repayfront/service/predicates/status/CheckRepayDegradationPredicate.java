package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

/**
 * 校验账务还款降级
 * @author wangtaotao
 */
@Slf4j
@Component
public class CheckRepayDegradationPredicate implements Predicate<RepayOrderBo> {

    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        if (repayOrderBo != null) {
            final boolean repayDegradation = repayOrderBo.getRepayRule().isRepayDegradation();
            if (BooleanUtils.isTrue(repayDegradation)) {
                throw new RepayFrontBizException(ErrorResponseConstants.REPAY_DEGRADATION.getCode(),
                        StringUtils.defaultIfBlank(repayOrderBo.getRepayRule().getRepayDegradationComments(), ErrorResponseConstants.REPAY_DEGRADATION.getMsg()));
            }
        }
        return true;
    }
}
