package cn.caijiajia.feecalculator.service.process.impl.lend;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.BizFlowNodeEnum;
import cn.caijiajia.feecalculator.common.constant.LendTrialSceneEnum;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.domain.bo.context.LoanTrialContext;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.process.AbstractLendBizFlowService;
import cn.caijiajia.feecalculator.service.v2.loantrial.CalcPlanService;
import cn.caijiajia.feecalculator.service.v2.loantrial.LoanConfigsService;
import cn.caijiajia.fundconfig.common.constant.lendrule.RepayDayRelationToGuestEnum;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.joda.time.DateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * 配置加载及校验
 */
@Slf4j
@Service("loanConfigsBuildServiceProcess")
public class LendBizFlowP110001ConfigsBuildProcess extends AbstractLendBizFlowService {

    @Autowired
    private LoanConfigsService loanConfigsService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public ProcessResult process(ProcessContext<LoanTrialContext> processContext) {

        LoanTrialBo loanTrialBo = loanConfigsService.buildConfigs(processContext.getRequestParam().getLoanTrialBo());
        checkReqData(loanTrialBo);
        processContext.getRequestParam().setLoanTrialBo(loanTrialBo);

        return createSuccessProcessResult();
    }

    private void checkReqData(LoanTrialBo loanTrialBo) {
        if (LendTrialSceneEnum.LEND_INCOME.name().equals(loanTrialBo.getLendTrialScene())) {
            if (StringUtils.isBlank(loanTrialBo.getBank()) || StringUtils.isBlank(loanTrialBo.getAssetId())) {
                String ext = "bank或assetId未传入";
                logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_RECHARGE_DATA_ERROR, ext, loanTrialBo);
            }else {
                if (loanTrialBo.getLendRule() == null){
                    String ext = "资金配置中心未配置";
                    logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_RECHARGE_DATA_ERROR, ext, loanTrialBo);
                }
            }
            if (CalcPlanService.isRecharge(loanTrialBo.getLendRule())) {
                checkRechargeData(loanTrialBo);
            }
        }
    }

    private void checkRechargeData(LoanTrialBo loanTrialBo) {
        if (CollectionUtils.isEmpty(loanTrialBo.getBankStagePlans())) {
            String ext = "放款入账场景未回灌资方数据";
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_RECHARGE_DATA_ERROR, ext, loanTrialBo);
            return;
        }
        int sumPrincipal = loanTrialBo.getBankStagePlans().stream().mapToInt(BankStagePlan::getPrincipal).sum();
        if (sumPrincipal != loanTrialBo.getPrincipal()) {
            String ext = "放款入账场景回灌本金异常";
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_RECHARGE_DATA_ERROR, ext, loanTrialBo);
        }
        // 基于配置重算还款日
        DateTime reCalcDueDay = reCalcRepayDay(loanTrialBo);
        List<BankStagePlan> rechargePlans = loanTrialBo.getBankStagePlans();
        BankStagePlan firstRechargePlan = rechargePlans.stream().min(Comparator.comparing(BankStagePlan::getRepaymentDate)).orElse(new BankStagePlan());
        if (reCalcDueDay != null && reCalcDueDay.withTimeAtStartOfDay().toDate().compareTo(firstRechargePlan.getRepaymentDate()) != 0) {
            logMonitorService.logMonitor(LogMonitorKeyEnum.LEND_TRIAL_FUND_REPAY_DAY_DIFF,
                    String.format("回灌日期：%s，配置日期：%s", new DateTime(firstRechargePlan.getRepaymentDate()), reCalcDueDay), loanTrialBo);
        }
    }

    private static DateTime reCalcRepayDay(LoanTrialBo loanTrialBo) {
        try {
            DateTime defaultFirstDueDay = new DateTime(loanTrialBo.getLendDate()).plusMonths(1);
            DateTime reCalcDueDay = defaultFirstDueDay;
            // 月末重算还款日
            if (CalcPlanService.needDealMonthEnd(loanTrialBo)) {
                reCalcDueDay = defaultFirstDueDay.withDayOfMonth(loanTrialBo.getAccountingProcess().getRepayDaySetOfMonthEnd().getRepayDay());
            }
            // 减一日息
            LendRule lendRule = loanTrialBo.getLendRule();
            if (lendRule.getRepayPlanConfig() != null &&
                    lendRule.getRepayPlanConfig().getRepayDayRelationToGuest() == RepayDayRelationToGuestEnum.ADVANCE_ONE_DAY) {
                reCalcDueDay = new DateTime(reCalcDueDay).minusDays(1);
            }
            return reCalcDueDay;
        } catch (Exception e) {
            log.warn("重算首期还款日异常", e);
            return null;
        }
    }


    @Override
    public String getName() {
        return BizFlowNodeEnum.loanConfigsBuildServiceProcess.getDesc();
    }
}
