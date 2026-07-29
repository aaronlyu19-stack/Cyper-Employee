package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.integration.RepayFeignClientProxy;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.enums.RepayStatus;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import cn.caijiajia.repayengine.common.resp.RepayApplySubmitResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 提交扣款流程-等待扣款结果-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:24 下午
 */
@Slf4j
@Service("enjoySubmitWaitResultProcess")
public class EnjoySubmitWaitResultProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-等待扣款结果-节点, enjoySubmitWaitResultProcess = {}", processContext.getBizSerial());
        //1. 扣款提交失败的结束流程
        RepayApplySubmitResp repayApplySubmitResp = enjoyManualDeductContext.getRepayApplySubmitResp();
        if (RepayStatus.INIT_ABORT.equals(repayApplySubmitResp.getStatus())) {
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSEND, Indicator.Y.name());
        }
        enjoyManualDeductContext.setCurrentManualDeductResultEnum(ManualDeductResultEnum.HANDLING);
        //2. 处理中的调RE 查询接口
        RepayApplyResultResp repayApplyResultResp = repayFeignClientProxy.queryApplyResult(enjoyManualDeductContext.getDeductExecNo());
        // 终态
        if (repayApplyResultResp != null && (repayApplyResultResp.getStatus().isFinished())) {
            if (repayApplyResultResp.getStatus().isInitAbort()) {
                return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSEND, Indicator.Y.name());
            }
            enjoyManualDeductContext.setRepayApplyResultResp(repayApplyResultResp);
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSEND, Indicator.N.name());
        }
        //3. 接口状态非终态继续等待循环
        return createPausedProcessResult("需要重试查询RE结果");
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitWaitResultProcess;
    }
}
