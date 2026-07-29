package cn.caijiajia.fundcore.service.pipeline.fix;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.domain.StagePlanExample;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
public class QhjtRepayPlanSyncProcess extends AutoNameProcess<LendTransBo> {
    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;
    @Autowired
    private StageService stageService;

    /**
     * 还款计划同步
     *
     * @param processContext
     * @param lendTransBo
     * @return
     */
    @Override
    public ProcessResult doProcess(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        try {
            LendForm lendForm = lendTransBo.getLendForm();
            String bank = lendForm.getBank();
            String applyNo = lendTransBo.getLendProcess().getApplyNo();

            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(lendForm.getUid())
                    .orderNo(lendForm.getStageOrderNo())
                    .bank(bank)
                    .applyNo(applyNo)
                    .loanNo(lendTransBo.getLendProcess().getLoanNo())
                    .totalStage(lendForm.getTotalStage())
                    .creditNo(lendTransBo.getLendProcess().getCreditApplyNo())
                    .dataJson(lendTransBo.getDataJson())
                    .lendForm(lendForm)
                    .build();

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                // 更新还款计划
                List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                if (!CollectionUtils.isEmpty(plans) && plans.size() == lendForm.getTotalStage()) {
                    for (RepayPlanStoreResult.RepayPlan repayPlan : plans) {
                        StagePlanExample stagePlanExample = new StagePlanExample();
                        stagePlanExample.createCriteria().andStageOrderNoEqualTo(lendForm.getStageOrderNo())
                                .andStageNoEqualTo(repayPlan.getStageNo()).andFundEqualTo(DbKeyThreadlocalStore.getBankThreadLocal());
                        if (repayPlan.getExtParam() != null) {
                            StagePlan updateStagePlan = new StagePlan();
                            updateStagePlan.setExtraParam(repayPlan.getExtParam().toJSONString());
                            //更新extra_param
                            stageService.updatePlanByExampleSelective(updateStagePlan, stagePlanExample);
                        }
                    }
                    return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                }
                log.warn("{}还款计划返回异常，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
                return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
            }
            log.warn("{}未获取到还款计划，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        } catch (Exception e) {
            log.warn("同步还款计划失败，等待重试", e);

            // 设置输入项，重试查询
            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.PROCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
