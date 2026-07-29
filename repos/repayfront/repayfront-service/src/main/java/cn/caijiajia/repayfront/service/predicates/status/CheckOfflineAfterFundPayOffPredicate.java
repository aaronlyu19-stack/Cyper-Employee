package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.stereotype.Component;

/**
 * <pre>
 * 人工&线下还款-对资结清后还款校验
 * key：repayAfterFundPayOff
 * value：支持（false）；不支持（true）
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/4/24
 */
@Slf4j
@Component
public class CheckOfflineAfterFundPayOffPredicate implements Predicate<RepayOrderBo> {


    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        if (repayOrderBo == null || repayOrderBo.getRepayRule() == null) {
            return true;
        }
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (BooleanUtils.isTrue(repayOrderBo.getExistFundPayOffStagePlan()) && BooleanUtils.isTrue(repayRuleBo.isRepayAfterFundPayOff())) {
            throw new RepayFrontBizException(ErrorResponseConstants.REPAY_AFTER_FUND_PAY_OFF_NOT_SUPPORT);
        }
        return true;
    }
}
