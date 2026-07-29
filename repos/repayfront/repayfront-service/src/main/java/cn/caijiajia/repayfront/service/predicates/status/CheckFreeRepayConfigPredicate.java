package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.feecalculator.common.util.BigDecimalBuilder;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.fundconfig.common.constant.lendrule.FlexibleRepayMinAmountEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.repayfront.common.constant.Constants;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.service.IRepayRuleConfigService;
import com.google.common.base.Predicate;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * @desc:校验灵活还款业务的特殊配置
 * @author: lujie
 * @version: V1.0.0
 * @datetime: 2022/7/8 15:05
 **/
@Component
public class CheckFreeRepayConfigPredicate implements Predicate<RepayOrderBo> {

    @Autowired
    private IRepayRuleConfigService repayRuleConfigService;

    @Override
    public boolean apply(@Nullable RepayOrderBo repayOrderBo) {
        if (!Constants.STRING_Y.equals(repayOrderBo.getFreeRepay()) || repayOrderBo.getExceedCnt() > 0) {
            return true;
        }

        RepayRule.RepayFront repayFront = repayRuleConfigService.repayFront(repayOrderBo.getAssetBank(), repayOrderBo.getAssetId(), repayOrderBo.getUid());
        //灵活还款剩余本金最小金额，注意：资金配置中心的单位是元
        if (repayFront.getFlexibleRepayRemainPrincipalMinAmount() != null || repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getLeftPrincipalAfterRepay).anyMatch(Objects::isNull)) {
            Integer stageOrderLeftPrincipalAfterRepay = repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getLeftPrincipalAfterRepay).reduce(0, IntegerUtil::add);
            Integer diffPrincipal = IntegerUtil.subtract(new BigDecimalBuilder(repayFront.getFlexibleRepayRemainPrincipalMinAmount()).multiply(100).intValue(), stageOrderLeftPrincipalAfterRepay);
            if (stageOrderLeftPrincipalAfterRepay != 0 && diffPrincipal < 0) {
                throw new RepayFrontBizException(ErrorResponseConstants.FREE_REPAY_LEFT_PRINCIPAL_LESS_THAN_MIN_LIMIT.getCode(),
                        String.format(ErrorResponseConstants.FREE_REPAY_LEFT_PRINCIPAL_LESS_THAN_MIN_LIMIT.getMsg(), repayFront.getFlexibleRepayRemainPrincipalMinAmount()));
            }
        }

        //如果资金配置中心没有配置，或者已经发生逾期，则不进行最小金额的校验（逾期判断逻辑是任意分期逾期就认为是逾期）
        if (repayFront.getFlexibleRepayMinAmount() == null
                || repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getRepayAmount).anyMatch(Objects::isNull)
                || repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getPrincipal).anyMatch(Objects::isNull)) {
            return true;
        }

        Integer stageOrderRepayAmt = repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getRepayAmount).reduce(0, IntegerUtil::add);
        Integer stageOrderRepayPrincipalAmt = repayOrderBo.getRepayPlanBoList().stream().map(StagePlanBo::getPrincipal).reduce(0, IntegerUtil::add);

        //逾期前最小还款金额需要覆盖到本金
        if (FlexibleRepayMinAmountEnum.GREATER_THAN_INTEREST.equals(repayFront.getFlexibleRepayMinAmount()) && IntegerUtil.subtract(0, stageOrderRepayPrincipalAmt) <= 0) {
            throw new RepayFrontBizException(ErrorResponseConstants.FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_LEFT_PRINCIPAL_LIMIT.getCode(),
                    ErrorResponseConstants.FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_LEFT_PRINCIPAL_LIMIT.getMsg());
        }

        Integer stageOrderMinRepayAmount = new Integer(1);
        if (FlexibleRepayMinAmountEnum.MORE_THAN_A_PENNY.equals(repayFront.getFlexibleRepayMinAmount()) && IntegerUtil.subtract(stageOrderMinRepayAmount, stageOrderRepayAmt) <= 0) {
            throw new RepayFrontBizException(ErrorResponseConstants.FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_MIN_LIMIT.getCode(),
                    ErrorResponseConstants.FREE_REPAY_MIN_REPAY_AMOUNT_LESS_THAN_MIN_LIMIT.getMsg());
        }
        return true;
    }
}
