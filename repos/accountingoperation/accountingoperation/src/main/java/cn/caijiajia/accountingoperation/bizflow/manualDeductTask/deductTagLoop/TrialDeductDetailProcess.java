package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.deductTagLoop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.ManualDeductionAresTrailReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionAresTrailResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.converter.ManualDeductConverter;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 试算
 * @Date:Create: in 2024/4/7 14:58
 */
@Service("trialDeductDetailProcess")
@Slf4j
public class TrialDeductDetailProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private ManualDeductConverter manualDeductConverter;

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        log.info("requestSerial[{}]deductNo[{}], 开始执行任务试算", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo());
        ManualDeductionAresTrailReq manualDeductionAresTrailReq =manualDeductConverter.convertReq(manualDeductTaskContext);
        ManualDeductionAresTrailResp manualDeductionAresTrailResp = manualDeductCommonService.manualDeductAresTrail(manualDeductionAresTrailReq);
        manualDeductTaskContext.setManualDeductionAresTrailResp(manualDeductionAresTrailResp);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.trialDeductDetailProcess;
    }
}
