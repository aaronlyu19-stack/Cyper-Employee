package cn.caijiajia.repayfront.service.predicates.status;

import cn.caijiajia.feecalculator.common.util.IntegerUtil;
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
 * 分期维度的全额还款规则
 *
 * @author baizhaojun
 * @since 2021/2/18
 */
@Slf4j
@Component
public class CheckOfflineFullRepayPredicate implements Predicate<RepayOrderBo> {

    private static final Logger LOGGER = Logger.of(log);

    @Autowired
    private IFundConfigGather fundConfigGather;

    @Override
    public boolean apply(RepayOrderBo repayOrderBo) {
        RepayRuleBo repayRuleBo = repayOrderBo.getRepayRule();
        if (repayRuleBo == null || BooleanUtils.isNotTrue(repayRuleBo.isAfterOverdueBeforeDebtTransferRepay())) {
            return true;
        }
        //逾期后，债转前全额还款规则
        for (StagePlanBo stagePlanBo : repayOrderBo.getRepayPlanBoList()) {
            boolean fullRepay = calcFullRepay(stagePlanBo);
            Boolean fundPaying = BooleanUtils.isNotTrue(repayOrderBo.getExistFundPayOffStagePlan());
            long exceedDays = ChronoUnit.DAYS.between(
                    LocalDate.now(),
                    LocalDateTime.ofInstant(stagePlanBo.getRepaymentDate().toInstant(), ZoneId.systemDefault()).toLocalDate());
            if (exceedDays < 0 && fundPaying && fullRepay) {
                throw new RepayFrontBizException(ErrorResponseConstants.AFTER_OVER_DUE_BEFORE_DEBT_TRANSFER_REPAY_NOT_SUPPORT);
            }
        }
        return true;
    }

    private boolean calcFullRepay(StagePlanBo stagePlanBo) {
        if (stagePlanBo.getLeftAmount() == null || stagePlanBo.getRepayAmount() == null) {
            LOGGER.info(LogPayLoad.of("规则或金额字段为空，部分还款校验自动通过", stagePlanBo));
            return false;
        }
        Integer leftAmount = stagePlanBo.getLeftAmount();
        if (fundConfigGather.isUseDoubleGuarantee(stagePlanBo.getAssetBank(), stagePlanBo.getAssetId())) {
            leftAmount = IntegerUtil.subtract(stagePlanBo.getWarrantyFeeOut(), leftAmount);
            leftAmount = IntegerUtil.subtract(stagePlanBo.getEarlySettleFee(), leftAmount);
        }
        return stagePlanBo.getRepayAmount() - leftAmount >= 0;
    }

}
