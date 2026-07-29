package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description: 更新扣款结果信息
 * @author: moruihai
 * @create: 2021-08-03 11:13
 **/
@Service("manualDeductSubmitUpdateResultProcess")
@Slf4j
public class ManualDeductSubmitUpdateResultProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        RepayApplyResultResp repayApplyResultResp = manualDeductContext.getRepayApplyResultResp();
        boolean isHasUpdate = manualDeductCommonService.updateManualDeductResultWithReturn(repayApplyResultResp, manualDeductContext.getDeductExecNo());
        manualDeductContext.setHasDeductUpdate(isHasUpdate);
        return createSuccessProcessResult();
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitWaitResultProcess;
    }
}
