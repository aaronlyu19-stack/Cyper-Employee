package cn.caijiajia.fundcore.service.fundcore.clearing.synccomponent.handler;

import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.job.ClearingSyncComponentBo;
import cn.caijiajia.fundcore.configuration.ClearingConfigs;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.enums.SyncFileComponentType;
import cn.caijiajia.fundcore.service.fundcore.clearing.ClearingRepayRepository;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCompareHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.sparkling.RepaySparklingRepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
public abstract class AbstractClearingPlanSyncHandler {

    @Autowired
    protected StageOrderService stageOrderService;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    protected RepayPlanService repayPlanService;
    @Autowired
    protected ClearingSyncPlanService clearingSyncPlanService;
    @Autowired
    protected ClearingRepayRepository clearingRepayRepository;
    @Autowired
    protected ClearingConfigs clearingConfigs;
    @Autowired
    protected RepaySparklingRepayPlanService repaySparklingRepayPlanService;

    public abstract void handle(ClearingSyncComponentBo clearingSyncComponentBo);

    public abstract SyncFileComponentType getComponentType();

    /**
     * 检测是否存在还款计划
     * 不存在则同步
     *
     * @param stageOrder
     * @param stage
     */
    protected RepayPlanItemBo checkAndSyncPlan(StageOrder stageOrder, int stage) {
        RepayPlanItemBo origRepayPlan = repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        if (origRepayPlan == null) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            return repayPlanService.getRepayPlan(stageOrder.getId().longValue(), stage);
        }
        return origRepayPlan;
    }

    protected void updateRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        clearingRepayRepository.updateRepayPlanByDueAdjust(currentRepayPlan, origRepayPlan);
    }

    protected boolean checkUnChangeRepayPlan(RepayPlanItemBo currentRepayPlan, RepayPlanItemBo origRepayPlan) {
        return ClearingCompareHelper.checkIfChangeRepayPlan(currentRepayPlan, origRepayPlan, ClearingCompareHelper.COMPARE_REPAY_SUCCESS);

    }

    protected static Integer checkOrDefault(Integer val) {
        return ClearingCheckHelper.checkOrDefault(val);
    }
}
