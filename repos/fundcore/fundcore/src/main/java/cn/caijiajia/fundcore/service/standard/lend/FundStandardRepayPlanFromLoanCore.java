package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.QuotaHandleResult;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.loanutil.bo.StagePlanBo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.joda.time.DateTime;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 还款计划从核心读取
 * @author zengxiaojie
 */
@Slf4j
@Service
public class FundStandardRepayPlanFromLoanCore extends AbstractStandardBizFlowProcess<LendTransBo> {

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        List<StagePlanBo> stagePlanBos = lendForm.getPlanList();
        // lendForm中的还款计划为空
        if (CollectionUtils.isEmpty(stagePlanBos)) {
            return createPausedProcessResult("还款计划列表为空");
        }

        QuotaHandleResult quotaHandleResult = lendTransBo.getLendProcess().getLendResult();
        Date actualLendDt = quotaHandleResult.getActualLendDt();

        List<RepayPlanStoreResult.RepayPlan> repayPlans = stagePlanBos.stream().map(planBo -> {
            Integer fee = planBo.getFee();
            Integer principal = planBo.getPrincipal();
            Integer totalAmt = fee + principal;
            Date repayDt = new DateTime(actualLendDt).plusMonths(planBo.getStage()).toDate();
            return RepayPlanStoreResult.RepayPlan.builder()
                    .fund(lendForm.getBank()).totalAmount(totalAmt).interest(fee)
                    .principal(principal)
                    // 计算新的还款日期
                    .repayDate(repayDt)
                    .totalStage(planBo.getTotalStage()).stageNo(planBo.getStage())
                    .build();
        }).collect(Collectors.toList());

        RepayPlanStoreResult result = RepayPlanStoreResult.builder()
                .status(StatusEnum.SUCCESS).retCode("0000").retMsg("成功")
                .plans(repayPlans)
                .build();
        lendTransBo.setRepayPlanStoreResult(result);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
