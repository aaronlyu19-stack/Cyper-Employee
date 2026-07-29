package cn.caijiajia.fundcore.service.standard.lend;

import cn.caijiajia.bankgateway.common.constant.StageOrderLifeCycleStatusEnum;
import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.annotation.SupportBizFlowStatus;
import cn.caijiajia.flowtrace.annotation.ContextSourceType;
import cn.caijiajia.flowtrace.annotation.FlowNode;
import cn.caijiajia.fundcore.aspect.flowtrace.FundCoreLendFlowHelper;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.LendTransBo;
import cn.caijiajia.fundcore.bo.log.LogPayLoad;
import cn.caijiajia.fundcore.constant.flowtrace.DynamicFlowTraceConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.configmigration.ConfigurationService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageService;
import cn.caijiajia.fundcore.service.standard.AbstractStandardBizFlowProcess;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 更新还款计划到分期表
 *
 * @author zengxiaojie
 */
@Slf4j
@Service
@SupportBizFlowStatus(value = StageOrderLifeCycleStatusEnum.LEND_SYNC_REPAY_PLAN)
public class FundStandardUpdateStagePlanProcess extends AbstractStandardBizFlowProcess<LendTransBo> {

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:sync:%s";

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private StageService stageService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private StageOrderService stageOrderService;

    @Autowired
    private ConfigurationService configurationService;

    @Override
    @FlowNode(nodeId = DynamicFlowTraceConstant.LEND_SYNC_PLAN, contextSourceType = ContextSourceType.METHOD_PARAM)
    public ProcessResult process(ProcessContext<LendTransBo> context) {
        FundCoreLendFlowHelper.setBizData(context);
        return super.process(context);
    }

    @Override
    protected ProcessResult doProcessAction(ProcessContext<LendTransBo> processContext, LendTransBo lendTransBo) {
        RepayPlanStoreResult result = lendTransBo.getRepayPlanStoreResult();
        LendForm lendForm = lendTransBo.getLendForm();
        if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
            String syncKey = String.format(PLAN_SYNC_PREFIX, lendForm.getStageOrderNo());
            boolean isLocked = distributedLock.tryLock(syncKey);
            if (isLocked) {
                try {
                    // 落地还款计划
                    stageService.deleteStagePlansByStageOrderNo(lendForm.getStageOrderNo());
                    List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                    if (!CollectionUtils.isEmpty(plans) && plans.size() == lendForm.getTotalStage()) {
                        // 保存还款计划
                        stagePlanService.batchInsertPlan(plans, lendForm);
                        stagePlanService.checkRepayDayAndRecordError(lendForm.getStageOrderNo(), plans);
                        return createSuccessProcessResult();
                    }
                } finally {
                    distributedLock.unlock(syncKey);
                }
            }

            log.warn("还款计划写入表异常，等待重试,bank={} result={}", lendForm.getBank(), JSON.toJSONString(result));
            return createPausedProcessResult("还款计划写入表异常");
        }
        return createPausedProcessResult("还款计划写入表异常");
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }


}
