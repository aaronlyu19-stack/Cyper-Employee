package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import cn.caijiajia.repayfront.common.vo.ErrorResponseConstants;
import cn.caijiajia.repayfront.configuration.IFundConfigGather;
import cn.caijiajia.repayfront.domain.bo.RepayOrderBo;
import cn.caijiajia.repayfront.domain.bo.RepayRuleBo;
import cn.caijiajia.repayfront.domain.bo.StagePlanBo;
import cn.caijiajia.repayfront.exception.RepayFrontBizException;
import cn.caijiajia.repayfront.util.Logger;
import cn.caijiajia.repayfront.util.dto.LogPayLoad;
import com.google.common.base.Predicate;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;


/**
 * 线下还款部分还款规则校验器
 * <p>
 * 该类用于校验线下还款场景下的部分还款规则，包括：
 * <ul>
 *   <li>逾期部分还款限制校验</li>
 *   <li>提前还款部分还款限制校验</li>
 *   <li>还款日当天部分还款限制校验</li>
 *   <li>债转前后部分还款限制校验</li>
 * </ul>
 * </p>
 *
 * @author baizhaojun
 * @since 2021/2/18
 */
@Slf4j
@Component
public class CheckOfflinePartRepayPredicate implements Predicate<RepayOrderBo> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IFundConfigGather fundConfigGather;

    /**
     * 执行线下还款部分还款规则校验
     * <p>
     * 针对还款订单中的每个分期计划，根据配置的还款规则进行以下校验：
     * <ul>
     *   <li>人工代扣场景下，逾期/提前还款的部分还款限制</li>
     *   <li>提前还款部分还款超限校验</li>
     *   <li>逾期且债转前部分还款超限校验</li>
     *   <li>债转后部分还款限制校验</li>
     *   <li>还款日当天部分还款限制校验</li>
     * </ul>
     * </p>
     *
     * @param repayOrderBo 还款订单业务对象
     * @return true 校验通过
     * @throws RepayFrontBizException 当不满足部分还款规则时抛出业务异常
     */
    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null) {
            return true;
        }
        for (StagePlanBo stagePlanBo : repayOrderBo.getRepayPlanBoList()) {
            boolean partRepay = calcPartRepay(stagePlanBo);
            Boolean planAllPayOff = repayOrderBo.getExistFundPayOffStagePlan();
            long days = ChronoUnit.DAYS.between(LocalDate.now(), LocalDateTime.ofInstant(stagePlanBo.getRepaymentDate().toInstant(), ZoneId.systemDefault()).toLocalDate());
            if (repayOrderBo.getRepayWay() != null && RepayWay.isManualDeduct(repayOrderBo.getRepayWay()) && partRepay) {
                if (BooleanUtils.isTrue(repayRuleBo.getPartialRepaymentExpireRepay()) && days < 0) {
                    throw new RepayFrontBizException(ErrorResponseConstants.PARTIAL_REPAYMENT_EXPIRE_REPAY_NOT_SUPPORT);
                }
                if (BooleanUtils.isTrue(repayRuleBo.getPartialRepaymentEarlyRepay()) && days >= 0) {
                    throw new RepayFrontBizException(ErrorResponseConstants.PARTIAL_REPAYMENT_EARLY_REPAY_NOT_SUPPORT);
                }
            }
            if (repayRuleBo.isBeforePartRepayExceed() && days >= 0 && partRepay) {
                throw new RepayFrontBizException(ErrorResponseConstants.BEFORE_PART_REPAY_EXCEED_NOT_SUPPORT);
            }
            if (repayRuleBo.isAfterPartRepayExceedBeforeDebtTransfer() && days < 0 && BooleanUtils.isNotTrue(planAllPayOff) && partRepay) {
                throw new RepayFrontBizException(ErrorResponseConstants.AFTER_PART_REPAY_EXCEED_BEFORE_DEBT_TRANSFER_NOT_SUPPORT);
            }
            planAllPayOff = BooleanUtils.toBooleanDefaultIfNull(planAllPayOff, true);
            if (repayRuleBo.isAfterDebtTransferPartRepay() && planAllPayOff && partRepay) {
                throw new RepayFrontBizException(ErrorResponseConstants.AFTER_DEBT_TRANSFER_PART_REPAY_NOT_SUPPORT);
            }
            // 还款日当天部分还款不支持
            if (BooleanUtils.isTrue(repayRuleBo.isRepayDayPartRepay()) && days == 0 && partRepay) {
                throw new RepayFrontBizException(ErrorResponseConstants.REPAY_DAY_PART_REPAY_NOT_SUPPORT);
            }
        }
        return true;
    }

    /**
     * 计算是否为部分还款
     * <p>
     * 判断规则：本次还款金额 < 应还金额（剩余金额）。
     * 对于使用双担保的资产方，会从剩余金���中扣除担保费和提前结清费后再进行比较。
     * </p>
     *
     * @param stagePlanBo 分期计划业务对象
     * @return true 表示本次为部分还款；false 表���非部分还款或字段为空自动通过
     */
    private boolean calcPartRepay(StagePlanBo stagePlanBo) {
        if (stagePlanBo.getLeftAmount() == null || stagePlanBo.getRepayAmount() == null) {
            LOGGER.debug(LogPayLoad.of("规则或金额字段为空，部分还款校验自动通过", stagePlanBo));
            return false;
        }
        Integer leftAmount = stagePlanBo.getLeftAmount();
        if (fundConfigGather.isUseDoubleGuarantee(stagePlanBo.getAssetBank(), stagePlanBo.getAssetId())) {
            leftAmount = IntegerUtil.subtract(stagePlanBo.getWarrantyFeeOut(), leftAmount);
            leftAmount = IntegerUtil.subtract(stagePlanBo.getEarlySettleFee(), leftAmount);
        }
        return stagePlanBo.getRepayAmount() - leftAmount < 0;
    }

}
