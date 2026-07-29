package cn.caijiajia.fundcore.service.fundcore.repay.check.impl;

import cn.caijiajia.fundcore.bo.common.RepayTrialResp;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.repay.check.IRepayTrialCheckService;
import cn.caijiajia.fundcore.service.standard.bo.SparklingStrategyOutBo;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @author machi
 */
@Service
public class DefaultRepayTrialCheckServiceImpl implements IRepayTrialCheckService {

    private static final String RE_AMOUNT_CANT_LESS_THAN_TRIAL_AMOUNT = "RE_AMOUNT_CANT_LESS_THAN_TRIAL_AMOUNT";
    private static final String RE_AMOUNT_MUST_EQUAL_TRIAL_AMOUNT = "RE_AMOUNT_MUST_EQUAL_TRIAL_AMOUNT";
    private static final String RE_AMOUNT_CANT_GREATER_THAN_TRIAL_AMOUNT = "RE_AMOUNT_CANT_GREATER_THAN_TRIAL_AMOUNT";

    private static final String RE_AMOUNT_MUST_GREATER_THAN_TRIAL_AMOUNT = "RE_AMOUNT_MUST_GREATER_THAN_TRIAL_AMOUNT";

    @Override
    public boolean repayTrialCheck(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 获取还款检查项
        List<SparklingStrategyOutBo.RepayCheckItem> repayCheckItemList =
                Optional.ofNullable(repayTransBo.getSparklingStrategyOutBo())
                        .map(SparklingStrategyOutBo::getRepayCheckItems)
                        .orElse(null);
        if (CollectionUtils.isEmpty(repayCheckItemList)) {
            // 没有配置项，默认校验通过
            return true;
        }
        List<String> checkEnums = Lists.newArrayList(RE_AMOUNT_CANT_LESS_THAN_TRIAL_AMOUNT,
                RE_AMOUNT_MUST_EQUAL_TRIAL_AMOUNT,
                RE_AMOUNT_CANT_GREATER_THAN_TRIAL_AMOUNT,
                RE_AMOUNT_MUST_GREATER_THAN_TRIAL_AMOUNT);
        // 获取预还款的检查项
        String checkItem = repayCheckItemList.stream()
                .filter(v -> v.isEnableCheck() && checkEnums.contains(v.getCheckItem()))
                .sorted(Comparator.comparing(SparklingStrategyOutBo.RepayCheckItem::getOrder))
                .map(SparklingStrategyOutBo.RepayCheckItem::getCheckItem)
                .findFirst().orElse(null);
        if (StringUtils.isBlank(checkItem)) {
            // 没有可用配置项，默认校验通过
            return true;
        }
        // ================== 开始校验金额 =====================
        // 试算结果不成功，默认校验通过
        if (Objects.isNull(repayTrialResp) || !Objects.equals(StatusEnum.SUCCESS, repayTrialResp.getStatus())) {
            return true;
        }
        // 试算金额不存在，则校验失败
        if (Objects.isNull(repayTrialResp.getTrialAmount())) {
            return false;
        }
        switch (checkItem) {
            case RE_AMOUNT_CANT_LESS_THAN_TRIAL_AMOUNT:
                return amountNotLessThanTrialAmount(repayTransBo, repayTrialResp);
            case RE_AMOUNT_MUST_EQUAL_TRIAL_AMOUNT:
                return amountMustEqual(repayTransBo, repayTrialResp);
            case RE_AMOUNT_CANT_GREATER_THAN_TRIAL_AMOUNT:
                return amountNotGreaterThanTrialAmount(repayTransBo, repayTrialResp);
            case RE_AMOUNT_MUST_GREATER_THAN_TRIAL_AMOUNT:
                return amountMustGreaterThanTrialAmount(repayTransBo, repayTrialResp);
            default:
                return true;
        }
    }


    private boolean amountNotLessThanTrialAmount(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 < 资方试算金额，则还款失败
        if (repayTransBo.getRepayReq().getRepayTotal() < repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE扣款总金额小于资方试算金额");
            return false;
        }

        return true;
    }

    private boolean amountMustEqual(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 != 资方试算金额，则还款失败
        if (repayTransBo.getRepayReq().getRepayTotal() != repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额与资方试算金额不一致");
            return false;
        }

        return true;
    }

    private boolean amountNotGreaterThanTrialAmount(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 > 资方试算金额，则还款失败
        if (!Objects.isNull(repayTrialResp.getTrialAmount()) &&
                repayTransBo.getRepayReq().getRepayTotal() > repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额大于资方试算金额");
            return false;
        }

        return true;
    }

    private boolean amountMustGreaterThanTrialAmount(RepayTransBo repayTransBo, RepayTrialResp repayTrialResp) {
        // 上游还款总金额 <= 资方试算金额，则还款失败
        if (!Objects.isNull(repayTrialResp.getTrialAmount()) &&
                repayTransBo.getRepayReq().getRepayTotal() <= repayTrialResp.getTrialAmount().intValue()) {
            putRepayTrialCheckResult(repayTrialResp, "RE传入的扣款总金额没有大于资方试算金额");
            return false;
        }

        return true;
    }

}
