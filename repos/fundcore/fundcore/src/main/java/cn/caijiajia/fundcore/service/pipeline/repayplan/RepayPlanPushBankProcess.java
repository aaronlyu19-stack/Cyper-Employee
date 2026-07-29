package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.configuration.ConfigsService;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.LendLogService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * 还款计划推送MQprocess
 *
 * @Author wangjingyuan
 * @Date 2019-04-16 20:55
 * @Version 1.0
 **/
@Slf4j
@Component
public class RepayPlanPushBankProcess extends AutoNameProcess<LendTransBo> {

    @Autowired
    private StageService stageService;
    @Autowired
    private LendLogService lendLogService;
    @Resource(name = "commonRepayPlanStoreService")
    private IRepayPlanStoreService iRepayPlanStoreService;

    @Autowired
    private ConfigsService configsService;

    /**
     * 借款成功
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        LendForm lendForm = lendTransBo.getLendForm();
        try {
            boolean useLoanCorePlan = configsService.useLoanCorePlan(lendForm.getBank(), lendForm.getAssetId());
            if (useLoanCorePlan) {
                // 发送放款成功消息
                lendLogService.sendLendSuccessMessage(lendForm.getStageOrderNo(), lendForm.getBank());
                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }

            List<StagePlan> stagePlanList = stageService.queryStagePlansByStageOrderNo(lendForm.getStageOrderNo());
            RepayPlanStoreResult result = sendBankRepayPlan(lendTransBo, stagePlanList);
            if (StatusEnum.SUCCESS == result.getStatus()) {
                // 发送放款成功消息
                lendLogService.sendLendSuccessMessage(lendForm.getStageOrderNo(), lendForm.getBank());
                return createSuccessProcessResult();
            }
        } catch (Exception e) {
            log.warn("推送还款计划失败", e);
            return createPausedProcessResult("推送还款计划失败");
        }
        return createPausedProcessResult("推送还款计划失败");
    }

    /**
     * 推送MQ消息
     *
     * @param
     * @param
     */
    private RepayPlanStoreResult sendBankRepayPlan(LendTransBo lendTransBo, List<StagePlan> stagePlans) {
        return iRepayPlanStoreService.syncRepaymentPlan(stagePlans, lendTransBo);
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
