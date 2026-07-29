package cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.AbstractEnjoyManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.enjoy.EnjoyManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.enjoy.EnjoyBizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @description: 提交扣款流程-更新扣款结果信息-节点
 * @author: xiajiyun
 * @createDate: 2021-12-09 4:27 下午
 */
@Slf4j
@Service("enjoySubmitUpdateResultProcess")
public class EnjoySubmitUpdateResultProcess extends AbstractEnjoyManualDeductBizFlowService<EnjoyManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<EnjoyManualDeductContext> processContext, EnjoyManualDeductContext enjoyManualDeductContext) {
        log.info("提交扣款流程-更新扣款结果信息-节点, enjoySubmitUpdateResultProcess = {}", processContext.getBizSerial());
        RepayApplyResultResp repayApplyResultResp = enjoyManualDeductContext.getRepayApplyResultResp();
        // 更新扣款结果信息
        boolean isHasUpdate = manualDeductCommonService.updateManualDeductResultWithReturn(repayApplyResultResp, enjoyManualDeductContext.getDeductExecNo());
        enjoyManualDeductContext.setHasDeductUpdate(isHasUpdate);
        return createSuccessProcessResult();
    }

    @Override
    protected EnjoyBizFlowNodeEnum getCurrentBizFlowNode() {
        return EnjoyBizFlowNodeEnum.enjoySubmitUpdateResultProcess;
    }
}
