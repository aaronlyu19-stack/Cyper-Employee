package cn.caijiajia.fundcore.service.fundcore.clearing.repayrecon;

import cn.caijiajia.fundcore.bo.clearing.ClearingRepayReconOperationContext;
import cn.caijiajia.fundcore.bo.clearing.ClearingSyncPlanContext;
import cn.caijiajia.fundcore.bo.clearing.RepayPlanItemBo;
import cn.caijiajia.fundcore.bo.common.RepayReconInfo;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.clearing.RepayPlanService;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCheckHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.helper.ClearingCommonHelper;
import cn.caijiajia.fundcore.service.fundcore.clearing.syncplan.ClearingSyncPlanService;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.loanutil.enums.TransResultStatus;
import cn.caijiajia.redis.client.DistributedLock;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


/**
 * @author MJC
 * @create 2021/7/20
 * @desc 二清 还款对账 对账信息转交二清还款处理类
 **/
@Slf4j
@Component
public class ClearingRepayReconAgent {

    @Autowired
    protected StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private RepayPlanService repayPlanService;
    @Autowired
    protected DistributedLock distributedLock;
    @Autowired
    private ClearingCheckHelper clearingCheckHelper;

    @Autowired
    protected ClearingSyncPlanService clearingSyncPlanService;

    @Autowired
    private ClearingRepayReconProcessorSelector clearingRepayReconProcessorSelector;

    public void handle(List<JSONObject> content, ClearingRepayReconOperationContext context) {
        log.info("二清还款对账:{},{}", JSON.toJSONString(content), context);
        try {
            if (CollectionUtils.isEmpty(content)) {
                return;
            }
            // 根据配置 可支持的二清资方 
            if (!supportBank()) {
                return;
            }
            List<RepayReconInfo> repayReconInfos = content.stream()
                    .map(jsonObject -> JSON.toJavaObject(jsonObject, RepayReconInfo.class)).collect(Collectors.toList());

            for (RepayReconInfo repayReconInfo : repayReconInfos) {
                handleRecon(repayReconInfo, context);
            }

        } catch (Exception e) {
            log.warn("二清还款对账代理类处理异常,", e);
        }
    }

    private boolean supportBank() {
        String bank = DbKeyThreadlocalStore.getBankThreadLocal();
        return clearingCheckHelper.supportBank(bank);
    }

    private void handleRecon(RepayReconInfo repayReconInfo, ClearingRepayReconOperationContext context) {
        if (repayReconInfo == null || repayReconInfo.getActualRepaidPrincipal() == null
                || !TransResultStatus.SUCCESS.name().equals(repayReconInfo.getTransStatus().name())) {
            return;
        }

        StageOrder stageOrder = stageOrderService.getStageOrderLoanReceiptNo(repayReconInfo.getTransId());
        if (stageOrder == null) {
            stageOrder = stageOrderService.getStageOrderByStageOrderNo(repayReconInfo.getStageOrder());
        }
        String lockKey = ClearingCommonHelper.lockKey(stageOrder.getFund(), stageOrder.getStageOrderNo());
        try {
            // 分布式锁
            distributedLock.lock(lockKey);

            // 检查是否存在二清计划表，不存在则同步
            List<RepayPlanItemBo> repayPlanItemBos = checkAndSyncPlan(stageOrder);
            context.setStageOrder(stageOrder);
            context.setRepayPlanItemBoList(repayPlanItemBos);

            // 选择符合条件的处理器处理
            clearingRepayReconProcessorSelector.selectAndProcess(repayReconInfo, context);

        } finally {
            distributedLock.unlock(lockKey);

        }
    }

    /**
     * 检查是否存在二清计划表，不存在则同步
     *
     * @param stageOrder
     * @return
     */
    private List<RepayPlanItemBo> checkAndSyncPlan(StageOrder stageOrder) {
        List<RepayPlanItemBo> repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());
        if (CollectionUtils.isEmpty(repayPlanItemBos)) {
            clearingSyncPlanService.syncPlan(ClearingSyncPlanContext.builder().stageOrder(stageOrder).build());
            repayPlanItemBos = repayPlanService.listRepayPlan(stageOrder.getId().longValue());

        }
        return repayPlanItemBos;

    }
}
