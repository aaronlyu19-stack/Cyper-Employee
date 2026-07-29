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
 * @description: 对资结清前还款校验
 * key：repayBeforeFundPayOff
 * value：支持（false）；不支持（true）
 * @author: wuqingwu
 * @create: 2022/10/20 15:55
 */
@Slf4j
@Component
public class CheckOfflineBeforeFundPayOffPredicate implements Predicate<RepayOrderBo> {


    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null || BooleanUtils.isNotTrue(repayRuleBo.isRepayBeforeFundPayOff())) {
            return true;
        }
        if(BooleanUtils.isTrue(repayOrderBo.getExistFundNotPayOffStagePlan())){
            throw new RepayFrontBizException(ErrorResponseConstants.REPAY_BEFORE_FUND_PAY_OFF);
        }
        return true;
    }
}
