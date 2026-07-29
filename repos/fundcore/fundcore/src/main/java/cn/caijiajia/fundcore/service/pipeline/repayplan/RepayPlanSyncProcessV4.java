package cn.caijiajia.fundcore.service.pipeline.repayplan;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.clearing.ClearingRepayPlanChangeContext;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreInfoBo;
import cn.caijiajia.fundcore.bo.common.RepayPlanStoreResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.clearing.ClearingBizType;
import cn.caijiajia.fundcore.service.fundcore.clearing.handler.ClearingRepayHandlerFactory;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.IRepayPlanStoreService;
import cn.caijiajia.fundcore.service.fundcore.repay.plan.RepayPlanStoreServiceFactory;
import cn.caijiajia.fundcore.service.fundcore.sync.plan.SyncPlanToLocalFactory;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 还款后同步还款计划
 */
@Slf4j
@Component
public class RepayPlanSyncProcessV4 extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private RepayPlanStoreServiceFactory repayPlanStoreServiceFactory;
    @Autowired
    private DistributedLock distributedLock;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private SyncPlanToLocalFactory syncPlanToLocalFactory;
    @Autowired
    private ClearingRepayHandlerFactory clearingRepayHandlerFactory;

    private static final String PLAN_SYNC_PREFIX = "fundcore:stage:plan:repay:sync:%s";

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            String bank = repayTransBo.getBank();
            if (repayTransBo.getDataJson() == null) {
                repayTransBo.setDataJson(new JSONObject());
            }

            StageOrder stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayTransBo.getOrderNo());

            RepayPlanStoreInfoBo infoBo = RepayPlanStoreInfoBo.builder()
                    .uid(stageOrder.getUid())
                    .orderNo(repayTransBo.getOrderNo())
                    .bank(bank)
                    .loanNo(stageOrder.getLoanReceiptNo())
                    .totalStage(stageOrder.getTotalStage())
                    .dataJson(repayTransBo.getDataJson())
                    .applyNo(stageOrder.getTransSerial())
                    .lendForm(LendForm.builder().stageOrderNo(repayTransBo.getOrderNo()).build())
                    .build();

            IRepayPlanStoreService repayPlanStoreService = repayPlanStoreServiceFactory.getService(bank);
            RepayPlanStoreResult result = repayPlanStoreService.queryRepayPlan(infoBo);
            if (result != null && StatusEnum.SUCCESS == result.getStatus()) {
                String syncKey = String.format(PLAN_SYNC_PREFIX, repayTransBo.getOrderNo());
                boolean isLocked = distributedLock.tryLock(syncKey);
                if (isLocked) {
                    try {
                        //更新还款计划
                        List<RepayPlanStoreResult.RepayPlan> plans = result.getPlans();
                        if (!CollectionUtils.isEmpty(plans)) {
                            syncPlanToLocalFactory.sysStagePlan(plans, repayTransBo);

                            clearingRepayHandlerFactory.findHandler(ClearingBizType.REPAY_PLAN_CHANGE).handle(ClearingRepayPlanChangeContext.builder()
                                    .bank(stageOrder.getFund())
                                    .assetId(stageOrder.getAssetId())
                                    .uid(stageOrder.getUid())
                                    .orderNo(stageOrder.getStageOrderNo())
                                    .build());
                            // 设置输入项，重试查询
                            processContext.addFact(DecisionInputConstant.FACT_STAGE_PLAN_UPDATE_STATUS, StatusEnum.SUCCESS);
                            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
                        }
                    } finally {
                        distributedLock.unlock(syncKey);
                    }
                }
            }
            log.warn("{}未获取到还款计划，等待重试,请求参数:{}", bank, JSONObject.toJSONString(infoBo));
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        } catch (Exception e) {
            log.warn("同步还款计划异常", e);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
