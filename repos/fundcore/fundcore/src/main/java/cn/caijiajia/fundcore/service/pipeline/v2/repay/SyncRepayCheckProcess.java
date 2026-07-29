package cn.caijiajia.fundcore.service.pipeline.v2.repay;

import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayTransBo;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.redis.client.DistributedLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * 用于检查当前是否存在正在同步给资方订单的分期
 */
@Service
public class SyncRepayCheckProcess extends AutoNameProcess<RepayTransBo> {
    @Autowired
    private TransLogService transLogService;

    @Autowired
    private StagePlanService stagePlanService;

    @Autowired
    private DistributedLock distributedLock;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayTransBo> processContext, RepayTransBo repayTransBo) {
        try {
            distributedLock.lock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
            StagePlan stagePlan = stagePlanService.getStagePlan(repayTransBo.getRepayReq().getOrderNo(), repayTransBo.getRepayReq().getStagePlans().get(0).getStage());
            if (StagePlanStatusEnum.PAY_OFF.toString().equals(stagePlan.getFundStatus())) {
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.FAIL);
                return createSuccessProcessResult();
            }
            if (transLogService.existSyncRepayPlan(repayTransBo.getRepayReq().getOrderNo(), "SYNC_REPAY")) {
                boolean isSameRecord = Optional.ofNullable(transLogService.existSyncRepayPlanTransLog(repayTransBo.getRepayReq().getOrderNo(), "SYNC_REPAY"))
                        .map(transLog -> repayTransBo.getBizSerial().equals(transLog.getBizSerial())).orElse(false);
                if (isSameRecord) {
                    processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.SUCCESS);
                    return createSuccessProcessResult();
                }
                processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.PROCESS);
                return createPausedProcessResult("当前存在正在同步给资方的分期计划，请等待");
            }
            transLogService.createSyncRepayTransLog(repayTransBo);
            processContext.addFact(DecisionInputConstant.FACT_SYNC_REPAY_CHECK, StatusEnum.SUCCESS);
            return createSuccessProcessResult();
        } finally {
            distributedLock.unlock("sync_repay:" + repayTransBo.getRepayReq().getOrderNo());
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
