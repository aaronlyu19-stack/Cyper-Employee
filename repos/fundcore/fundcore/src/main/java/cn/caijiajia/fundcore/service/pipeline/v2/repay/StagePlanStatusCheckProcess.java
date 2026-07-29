package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.loanutil.enums.BankEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.time.LocalTime;
import java.util.List;

/**
 * Created by zhanghao on 2019/6/13.
 */
@Slf4j
@Component
public class StagePlanStatusCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private Configs configs;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        List<Integer> stageNoList = repayTransBo.getStageNoList();
        List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayTransBo.getOrderNo(), stageNoList);
        boolean existPayOff = stagePlans.stream().anyMatch(stagePlan -> StagePlanStatusEnum.PAY_OFF.name().equals(stagePlan.getFundStatus()));
        if (existPayOff) {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
        } else {
            processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.SUCCESS);
        }

        //秦农代偿特殊处理
        if (BankEnum.QINNOBANK.name().equals(repayTransBo.getBank()) && repayTransBo.getIsMargin()){
            Integer marginHour = (Integer)configs.getBankProperties().get(BankEnum.QINNOBANK.name()).get("marginHour");
            Integer marginMinute = (Integer)configs.getBankProperties().get(BankEnum.QINNOBANK.name()).get("marginMinute");
            if (LocalTime.now().getHour() > marginHour || (LocalTime.now().getHour() == marginHour && LocalTime.now().getMinute() >= marginMinute)){
                processContext.addFact(DecisionInputConstant.FACT_REPAY_CHECK, StatusEnum.FAIL);
                repayTransBo.setRepayResult(RepayResult.builder().status(StatusEnum.FAIL)
                        .retMsg("资方已代偿").build());
                return createSuccessProcessResult();
            }
        }
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
