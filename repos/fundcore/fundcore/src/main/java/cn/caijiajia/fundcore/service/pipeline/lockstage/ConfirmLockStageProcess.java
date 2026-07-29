package cn.caijiajia.fundcore.service.pipeline.lockstage;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feignclient.LoanFeignClient;
import cn.caijiajia.fundcore.bo.fundcorebo.SyncLoanStageBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.CommonService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loan.common.req.repay.IncomeReq;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

@Slf4j
public class ConfirmLockStageProcess extends AutoNameProcess<SyncLoanStageBo> {

    @Autowired
    private LoanFeignClient loanFeignClient;

    @Autowired
    private CommonService commonService;

    @Override
    protected ProcessResult doProcess(ProcessContext<SyncLoanStageBo> processContext, SyncLoanStageBo syncLoanStageBo) {
        if (commonService.isDarkness("DEFAULT", "LOCKSTAGE")) {
            return pause("当前正处于锁订单黑暗期");
        }
        try {
            loanFeignClient.income(buildIncomeReq(syncLoanStageBo));
        } catch (Exception e) {
            log.warn("bank={}, bizSerial={},stageOrderNo={}, 锁订单同步分期确认异常", syncLoanStageBo.getBank(), syncLoanStageBo.getBizSerial(), syncLoanStageBo.getStageOrderNo(), e);
            processContext.addFact(DecisionInputConstant.FACT_UNLOCK_SYNC_LOAN_STAGE, StatusEnum.SUCCESS);
        }
        return next();
    }

    public IncomeReq buildIncomeReq(SyncLoanStageBo syncLoanStageBo) {
        return IncomeReq.builder()
                .incomeSerial(syncLoanStageBo.getBizSerial())
                .lockSerial(syncLoanStageBo.getBizSerial())
                .uid(syncLoanStageBo.getUid())
                .channel(syncLoanStageBo.getBank())
                .amount(getAmount(syncLoanStageBo.getAffectPlans()))
                .build();
    }

    public Integer getAmount(List<StagePlan> stagePlans) {
        Integer repayAmount = 0;
        for (StagePlan stagePlan : stagePlans) {
            repayAmount = stagePlan.getActualAmount();
        }
        return repayAmount;
    }
}
