package cn.caijiajia.fundcore.service.pipeline.repay;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.fundcore.bo.common.CreditRepayBo;
import cn.caijiajia.fundcore.bo.common.CreditRepayResult;
import cn.caijiajia.fundcore.bo.fundcorebo.RepayBo;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.constant.yuecai.BizFlowConstant;
import cn.caijiajia.fundcore.domain.TransLog;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.yuecai.ycenum.YcTransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.common.BfFlowService;
import cn.caijiajia.fundcore.service.fundcore.common.TransLogService;
import cn.caijiajia.fundcore.service.fundcore.repay.repay.CreditRepayService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class RepayQueryProcess extends AutoNameProcess<RepayBo> {
    @Autowired
    private CreditRepayService creditRepayService;
    @Autowired
    private TransLogService transLogService;
    @Autowired
    private BfFlowService bfFlowService;

    @Override
    protected ProcessResult doProcess(ProcessContext<RepayBo> processContext, RepayBo repayBo) {

        //流水号
        String applyNo = repayBo.getCreditRepayResult().getApplyNo();
        TransLog transLog = transLogService.selectTransLogByBizSerial(repayBo.getRepayReq().getBizSerial());
        if (StringUtils.isBlank(applyNo)) {
            if (transLog != null) {
                applyNo = transLog.getSerialNo();
            }
        }
        CreditRepayBo creditRepayBo = CreditRepayBo.builder()
                .cardNo(repayBo.getRepayReq().getCardNo())
                .accountNo(repayBo.getRepayReq().getAccountNo())
                .applyNo(applyNo)
                .uid(repayBo.getRepayReq().getUid())
                .bank(repayBo.getRepayReq().getBank())
                .orderNo(repayBo.getRepayReq().getStagePlans().get(0).getStageOrderNo())
                .build();
        CreditRepayResult result = creditRepayService.queryCreditRepay(creditRepayBo);
        if (result == null) {
            result = CreditRepayResult.builder()
                    .uid(repayBo.getRepayReq().getUid()).bank(repayBo.getRepayReq().getBank())
                    .status(StatusEnum.PROCESS)
                    .retCode(Integer.toString(ErrorResponse.RESPONSE_BLANK_CODE))
                    .retMsg(String.format(ErrorResponse.RESPONSE_BLANK_MSG, YcTransCodeEnum.REPAY_QUERY.getServiceName()))
                    .build();
        }
        if (result.getStatus() == StatusEnum.FAIL) {
            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.FAIL);

            transLogService.uploadTransLogFail(repayBo.getRepayReq().getBizSerial(), result.getReason());

            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else if (result.getStatus() == StatusEnum.SUCCESS) {

            repayBo.setCreditRepayResult(result);

            processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.SUCCESS);

            return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
        } else if (result.getStatus() == StatusEnum.NOT_EXIST) {

            boolean isOverTimeLimit = bfFlowService.checkCurrentProcessExecuteTime(processContext.getBizSerial(), "RepayInfoPushProcess", processContext.getFacts(), 120);
            if (isOverTimeLimit) {
                log.info("流水号{},还款结果查询超出限定时间", repayBo.getRepayReq().getBizSerial());

                processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.FAIL);

                transLogService.uploadTransLogFail(repayBo.getRepayReq().getBizSerial(), result.getReason());

                return ProcessResult.builder().processExecStatus(BizFlowStatus.SUCCESS).build();
            }

        }
        // 设置输入项，重试查询
        processContext.addFact(BizFlowConstant.FACT_CREDIT_CHECK_REPAY_STATUS, StatusEnum.PROCESS);
        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.PAUSED)
                .build();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }
}
