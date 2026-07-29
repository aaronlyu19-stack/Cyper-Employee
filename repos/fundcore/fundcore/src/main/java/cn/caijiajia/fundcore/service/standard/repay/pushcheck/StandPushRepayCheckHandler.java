package cn.caijiajia.fundcore.service.standard.repay.pushcheck;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.RepayRule;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.bo.repay.pushcheck.StandPushRepayCheckerContext;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StandardBusinessTypeEnum;
import cn.caijiajia.fundcore.enums.repay.pushcheck.StandPushRepayCheckerType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.credit.check.StandardGrayChecker;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @desc ：标准 还款推送检查执行器
 * @auth ：majc
 * @date ：2024/8/8
 **/
@Slf4j
@Component
public class StandPushRepayCheckHandler {

    @Autowired
    private List<BaseStandPushRepayChecker> checkers;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private StandardGrayChecker standardGrayChecker;
    @Autowired
    private StagePlanService stagePlanService;

    public StandPushRepayCheckerType pushRepayCheck(RepayTransBo repayTransBo) {
        boolean repayCheckGrayFlag = repayTransBo.isRepayCheckGrayFlag() || standardGrayChecker.support(StandardBusinessTypeEnum.REPAY_CHECK.name(), repayTransBo.getBank(), repayTransBo.getUid(), repayTransBo.getAssetId());

        List<StagePlan> stagePlans = stagePlanService.getStagePlansByOrderNoAndStageNo(repayTransBo.getStageNoList(), repayTransBo.getOrderNo());

        StandPushRepayCheckerContext context = new StandPushRepayCheckerContext();
        context.setStagePlans(stagePlans);
        if (repayCheckGrayFlag) {
            FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(repayTransBo.getBank(), repayTransBo.getAssetId());
            context.setIncomePushDeadlineTime(fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineTime());
            context.setIncomePushDeadlineIntervalDays(fundConfigFundRepayRule.getFundIncomePushRuleModule().getIncomePushDeadlineIntervalDays());
        } else {
            RepayRule repayRule = fundConfigService.getRepayRuleConfig(repayTransBo.getBank(), repayTransBo.getAssetId());
            context.setIncomePushDeadlineIntervalDays(repayRule.getGracePeriod());
            context.setIncomePushDeadlineTime(repayRule.getGracePeriodTime());
        }
        List<BaseStandPushRepayChecker> checkerList = checkers.stream().filter(checker -> checker.support(context, repayTransBo)).sorted(Comparator.comparingInt(v -> v.checkerType().getSort())).collect(Collectors.toList());
        for (BaseStandPushRepayChecker baseStandPushRepayChecker : checkerList) {
            boolean check = baseStandPushRepayChecker.check(context, repayTransBo);
            if (check) {
                return baseStandPushRepayChecker.checkerType();
            }
        }
        return null;
    }


}
