package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description: 美团处理流程
 * @author: moruihai
 * @create: 2021-08-03 10:47
 **/

@Service("manualDeductSubmitMeiTuanProcess")
@Slf4j
public class ManualDeductSubmitMeiTuanProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        return createSuccessProcessResult();
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitMeiTuanProcess;
    }
}
