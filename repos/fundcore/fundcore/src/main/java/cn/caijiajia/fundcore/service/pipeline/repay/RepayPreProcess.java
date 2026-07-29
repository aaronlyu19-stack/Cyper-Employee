package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.StagePlan;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.service.fundcore.common.StagePlanService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import cn.caijiajia.fundcore.util.RepayUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@Slf4j
public class RepayPreProcess extends AutoNameProcess<RepayBo> {
    @Autowired
    private StagePlanService stagePlanService;
    @Autowired
    private RepayUtils repayUtils;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayBo> processContext, RepayBo repayBo) {
        try {
            //判断小于当期的还款计划
            if (repayBo.getRepayReq().getStagePlans().size() > 1) {
                log.info("当前不支持多期还款:" + repayBo.getRepayReq().getBizSerial());
                repayUtils.repayFile(repayBo.getRepayReq().getBizSerial(), "当前不支持多期还款", true);
                processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_STATUS, StatusEnum.FAIL);
                return ProcessResult.builder()
                        .processExecStatus(BizFlowStatus.SUCCESS)
                        .build();
            }
            List<StagePlan> stagePlans = stagePlanService.getStagePlans(repayBo.getRepayReq().getStagePlans());
//            stagePlans.sort(Comparator.comparing(StagePlan::getStageNo));
            StagePlan firstStagePlan = stagePlans.get(0);
            if (repayBo.getRepayReq().getRepayTotal() < firstStagePlan.getTotalAmount()) {
                log.warn("当前用户{}流水号{}还款金额小于当前期的本息", repayBo.getRepayReq().getUid(),
                        repayBo.getRepayReq().getBizSerial());
                processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_STATUS, StatusEnum.FAIL);
                return ProcessResult.builder()
                        .processExecStatus(BizFlowStatus.SUCCESS)
                        .build();
            }
            log.info("当前用户{}流水号{}预还款通过", repayBo.getRepayReq().getUid(), repayBo.getRepayReq().getBizSerial());
            processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_STATUS, StatusEnum.SUCCESS);
            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } catch (Exception e) {
            log.warn("当前用户{}流水号{}异常{}", repayBo.getRepayReq().getUid(), repayBo.getRepayReq().getBizSerial(), e);
            processContext.addFact(BizFlowConstant.FACT_CREDIT_REPAY_STATUS, StatusEnum.FAIL);
            return ProcessResult.builder()
                    .processExecStatus(BizFlowStatus.SUCCESS)
                    .build();
        }
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
