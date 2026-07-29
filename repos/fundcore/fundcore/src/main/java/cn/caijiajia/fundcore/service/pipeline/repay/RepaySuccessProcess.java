package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bankgateway.common.constant.StagePlanStatusEnum;
import cn.caijiajia.bankgateway.common.req.RepayReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.Comparator;
import java.util.Date;
import java.util.List;

@Slf4j
@Component
public class RepaySuccessProcess extends AutoNameProcess<RepayBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private StageOrderService stageOrderService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private TransactionTemplate transactionTemplate;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayBo> processContext, RepayBo repayBo) {
        try {
            insertBatchRecord(repayBo);
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.SUCCESS);
            log.info("{}还款成功，数据更新成功", repayBo.getRepayReq().getBizSerial());
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn("{}还款状态更新异常{}", repayBo.getRepayReq().getBizSerial(), e);
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.PAUSED).build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

    public void insertBatchRecord(RepayBo repayBo) {
        List<RepayReq.StagePlanBo> stagePlans = repayBo.getRepayReq().getStagePlans();

        List<StagePlan> stagePlanList = stagePlanService.getStagePlans(repayBo.getRepayReq().getStagePlans());
        for (StagePlan stagePlan : stagePlanList) {
            for (RepayReq.StagePlanBo stagePlanBo : stagePlans) {
                if (stagePlanBo.getStage().equals(stagePlan.getStageNo())
                        && stagePlanBo.getStageOrderNo().equals(stagePlan.getStageOrderNo())) {
                    stagePlan.setDamageFee(stagePlanBo.getLateFee() + stagePlanBo.getInterest());
                    stagePlan.setActualAmount(stagePlanBo.getTotalAmount());
                }
            }
        }
        Date now = new Date();
        stagePlans.sort(Comparator.comparing(RepayReq.StagePlanBo::getStage));
        transactionTemplate.execute(status -> {
            stagePlanList.stream().forEach(stagePlan -> {
                StagePlan updateStagePlan = new StagePlan();
                updateStagePlan.setId(stagePlan.getId());
                updateStagePlan.setHbStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setFundStatus(StagePlanStatusEnum.PAY_OFF.toString());
                updateStagePlan.setHbRepaidTime(now);
                updateStagePlan.setDamageFee(stagePlan.getDamageFee());
                updateStagePlan.setActualAmount(stagePlan.getActualAmount());
                updateStagePlan.setFundRepaidTime(now);
                stagePlanService.updateStagePlanSelective(updateStagePlan);
                if (stagePlan.getStageNo().equals(stagePlan.getTotalStage())) {
                    StageOrder updateStageOrder = new StageOrder();
                    updateStageOrder.setHbStatus(StageOrderStatus.PAY_OFF.toString());
                    updateStageOrder.setFundStatus(StageOrderStatus.PAY_OFF.toString());
                    updateStageOrder.setFundRepayTime(now);
                    stageOrderService.uploadStageOrderByStageOrderNo(updateStageOrder, stagePlan.getStageOrderNo());
                }
            });
            transLogService.uploadTransLogSuccess(repayBo.getRepayReq().getBizSerial(), stagePlans.get(0).getStage(), stagePlans.get(stagePlans.size() - 1).getStage());
            return true;
        });
    }

}
