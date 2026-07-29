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
 * @desc:多期逾期后债转前结清还款规则校验(BDT=BeforeDebtTransfer) 任意期没有通过校验，则全部不能通过校验（Confirmed By Sai Yiwei）
 * <p>
 * 多期全部还款，全部分期逾期，其中全部在债转前
 * 多期全部还款，全部分期逾期，其中既存在债转前，也存在已债转
 * 多期全部还款，部分分期逾期，部分分期未逾期：逾期部分全部未债转
 * 多期全部还款，部分分期逾期，部分分期未逾期：逾期部分部分未债转，部分已债转
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/6/2 23:04
 **/
@Component
public class MultiExceedBDTClearPredicate implements Predicate<StagePlanBo> {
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
