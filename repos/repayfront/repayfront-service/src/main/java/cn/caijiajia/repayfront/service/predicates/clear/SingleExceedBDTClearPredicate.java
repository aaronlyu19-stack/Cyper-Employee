package cn.caijiajia.repayfront.service.predicates.clear;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import com.google.common.base.Predicate;
import org.apache.commons.lang3.BooleanUtils;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.stereotype.Component;

/**
 * @desc:单期逾期后债转前结清还款规则校验(BDT=BeforeDebtTransfer)
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/2 22:42
 **/
@Component
public class SingleExceedBDTClearPredicate implements Predicate<StagePlanBo> {


    @Override
    public boolean apply(@Nullable StagePlanBo stagePlanBo) {
        RepayRuleBo repayRuleBo = stagePlanBo.getRepayRule();
        //配置逾期后债转前全部还款为"不支持"
        if (repayRuleBo.isAfterOverdueBeforeDebtTransferRepay() && IntegerUtil.valueof(stagePlanBo.getDays()) < 0 && BooleanUtils.isNotTrue(stagePlanBo.isFundPayOff())) {
            throw new RepayFrontBizException(ErrorResponseConstants.AFTER_OVER_DUE_BEFORE_DEBT_TRANSFER_REPAY_NOT_SUPPORT);
        }
        return true;
    }
}
