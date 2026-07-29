package cn.caijiajia.fundcore.service.fundcore.repay.check.handler.repayTrial;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigFundRepayRule;
import cn.caijiajia.assemble.element.domainobj.fundconfig.module.fundrepay.CompensatoryRepurchaseRuleModule;
import cn.caijiajia.fundconfig.common.workshop.constant.RepayTrialSceneEnum;
import cn.caijiajia.fundcore.bo.config.BankInfoConfig;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.BankInfoConfigs;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.RepayCheckEnum;
import cn.caijiajia.fundcore.enums.TransType;
import cn.caijiajia.fundcore.service.FundConfigService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.jointloan.JointLoanService;
import cn.caijiajia.fundcore.util.DateUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * @author huangshimin
 * @date 2024/2/22
 * <p>
 * 还款试算校验规则配置
 */
@Slf4j
@Service
public class FundConfigRepayTrialCheckService {

    @Autowired
    private List<IRepayTrialCheck> iRepayTrialChecks;
    @Autowired
    private FundConfigService fundConfigService;
    @Autowired
    private BankInfoConfigs bankInfoConfigs;
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;
    @Autowired
    private JointLoanService jointLoanService;

    public void repayTrialCheck(RepayTransBo repayTransBo) {
        // 只有扣款走校验
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(repayTransBo.getBank(), repayTransBo.getAssetId());
        iRepayTrialChecks.stream()
                .sorted(Comparator.comparingInt(v -> v.scene().getSort()))
                .forEach(service -> service.repayCheck(repayTransBo, fundConfigFundRepayRule.getFundDeductRepayTrialCheckModule()));

    }

    /**
     * 试算场景校验，是否需要走试算接口
     * <p>
     * 提前部分还、提前还多期，入账不做试算。
     *
     * 放在外层判断即可
     *
     * @param repayTransBo
     * @return
     */
    public boolean checkNeedRepayTrial(RepayTransBo repayTransBo) {
        BankInfoConfig bankInfoConfig = bankInfoConfigs.getBankInfoConfig().get(repayTransBo.getBank());
        boolean isIncomeNotify = repayTransBo.getDataJson().getBooleanValue("isIncomeNotify");
        boolean supportFundJointLoan = jointLoanService.isOtherJointLoan(repayTransBo.getBank(),
                repayTransBo.getUid(), repayTransBo.getAssetId());
        // 联合贷线下入账无需试算 资方联合贷需要走试算
        if (BooleanUtils.isTrue(repayTransBo.getJointLoan()) && isIncomeNotify && !supportFundJointLoan) {
            return false;
        }
        // 属于线下income进来的，不需要试算
        if (bankInfoConfig != null && bankInfoConfig.isOffLineIncomeNotRepayTrial() && isIncomeNotify) {
            return false;
        }
        FundConfigFundRepayRule fundConfigFundRepayRule = fundConfigService.getFundConfigFundRepayRule(repayTransBo.getBank(), repayTransBo.getAssetId());
        return trialScenes(repayTransBo, fundConfigFundRepayRule.getFundDeductRepayTrialCheckModule().getRepayTrialScenes(),fundConfigFundRepayRule.getCompensatoryRepurchaseRuleModule());
    }

    private boolean trialScenes(RepayTransBo repayTransBo, List<String> repayTrialScenes, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {
        List<StagePlan> curRepayPlan = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), repayTransBo.getStageNoList());
        Map<String, Integer> resultMap = repayTransBo.getResultMap();

        boolean needTrial = false;
        for (String repayTrialScene : repayTrialScenes) {
            RepayTrialSceneEnum repayTrialSceneEnum = RepayTrialSceneEnum.valueOf(repayTrialScene);
            // 如果返回了true，就跳过余下循环，代表需要试算
            if (checkRepayTrialScene(repayTrialSceneEnum, curRepayPlan, resultMap, repayTransBo,Optional.ofNullable(compensatoryRepurchaseRuleModule).orElse(new CompensatoryRepurchaseRuleModule()))) {
                needTrial = true;
                break;
            }
        }
        //代偿/回购后不走试算的资方配置
        if (configs.getBankAssetidList().containsKey(CommonConstant.NO_COMPENSATION_REPAY_TRIAL_FUND)
                && configs.getBankAssetidList().get(CommonConstant.NO_COMPENSATION_REPAY_TRIAL_FUND).contains(repayTransBo.getBank()) && Boolean.TRUE.equals(repayTransBo.getIsMargin())) {
            needTrial = false;
        }

        return needTrial;
    }

    private boolean checkRepayTrialScene(RepayTrialSceneEnum repayTrialSceneEnum, List<StagePlan> curRepayPlan, Map<String, Integer> resultMap, RepayTransBo repayTransBo, CompensatoryRepurchaseRuleModule compensatoryRepurchaseRuleModule) {
        boolean needTrial = false;
        switch (repayTrialSceneEnum) {
            // 全场景调用
            case ALL_SCENES:
                needTrial = true;
                break;
            // 账单日试算
            case REPAY_ON_BILLING_DATE:
                needTrial = curRepayPlan.stream().allMatch(plan -> DateUtils.compareDate(new Date(), plan.getRepayDate()) == 0);
                break;
            // 逾期试算（含宽限期后）
            case OVERDUE_REPAY:
                needTrial = curRepayPlan.stream().allMatch(plan -> DateUtils.compareDate(new Date(), plan.getRepayDate()) > 0);
                break;
            // 逾期还款（不含宽限期)
            case OVERDUE_REPAY_WITHOUT_GRACE_PERIOD:
                needTrial = curRepayPlan.stream().allMatch(plan -> DateUtils.compareDate(new Date(), DateUtils.addDay(plan.getRepayDate(), Optional.ofNullable(compensatoryRepurchaseRuleModule.getPenaltyGracePeriod()).orElse(0))) > 0);
                break;
                    // 提前结清
            case EARLY_SETTLE:
                needTrial = resultMap.containsKey(RepayCheckEnum.SETTLE_ADVANCE.name());
                break;
            // 提前还款
            case REPAY_ADVANCE:
                needTrial = resultMap.containsKey(RepayCheckEnum.REPAY_ADVANCE.name());
                break;
            // 提前还多款
            case EARLY_REPAY_MULTI:
                needTrial = resultMap.containsKey(RepayCheckEnum.MULTI_STAGE.name());
                break;
            // 提前部分还
            case EARLY_PART_REPAY:
                needTrial = resultMap.containsKey(RepayCheckEnum.EARLY_PART_REPAY.name());
                break;
            // 整笔回购
            case REPURCHASE_BY_ORDER:
                needTrial = repayTransBo.getTransType().equals(TransType.BUY_BACK.name());
                break;
            // 逐期代偿
            case COMPENSATION_BY_PERIOD:
                needTrial = BooleanUtils.isTrue(repayTransBo.getIsMargin());
                break;
            default:
        }
        return needTrial;
    }

}
