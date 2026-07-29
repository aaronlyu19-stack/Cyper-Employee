package cn.caijiajia.accountingoperation.bizflow.manualDeductTask.cardLoop.loop;

import cn.caijiajia.accountingoperation.bizflow.manualDeductTask.ManualDeductTaskContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bo.manualdeduct.ManualDeductTaskDetailBo;
import cn.caijiajia.accountingoperation.common.req.manualdeduction.enjoy.EnjoySubmitReq;
import cn.caijiajia.accountingoperation.common.resp.manualdeduction.ManualDeductionSubmitResp;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BatchDeductSubmitRespCodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductTaskService;
import cn.caijiajia.accountingoperation.service.manualdeduct.enjoy.EnjoyService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Author: Xia Yu
 * @Description: 发起账期制扣款
 * @Date:Create: in 2024/4/10 18:02
 */
@Service("submitBillDeductProcess")
@Slf4j
public class SubmitBillDeductProcess extends AbstractManualDeductBizFlowService<ManualDeductTaskContext> {

    @Autowired
    private ManualDeductTaskService manualDeductTaskService;

    @Autowired
    private EnjoyService enjoyService;
    @Override
    public ProcessResult process(ProcessContext<ManualDeductTaskContext> processContext, ManualDeductTaskContext manualDeductTaskContext) {
        ManualDeductTaskDetailBo currentManualDeductTaskDetailBo = manualDeductTaskContext.getCurrentManualDeductTaskDetailBo();
        log.info("requestSerial[{}]deductNo[{}]orderNo[{}], 发起账单扣款", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(),currentManualDeductTaskDetailBo.getDeductDetail());
        ManualDeductionSubmitResp manualDeductionSubmitResp = null;
        try {
            EnjoySubmitReq enjoySubmitReq = manualDeductTaskService.convertSTMTDeductSubmitReq(manualDeductTaskContext);
            //人工扣款提交
            manualDeductionSubmitResp = enjoyService.enjoySubmit(enjoySubmitReq);
        } catch (Exception e) {
            log.info( "requestSerial[{}]deductNo[{}], 账单[{}]人工扣款提交异常", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(),currentManualDeductTaskDetailBo.getDeductDetail(), e);
            manualDeductionSubmitResp =  ManualDeductionSubmitResp.builder().code(BatchDeductSubmitRespCodeEnum.F.getCode()).msg(BatchDeductSubmitRespCodeEnum.F.getDesc()).success(false).build();
        }
        manualDeductTaskContext.setManualDeductionSubmitResp(manualDeductionSubmitResp);
        log.info("requestSerial[{}]deductNo[{}], 订单[{}]人工扣款提交结果:{}", manualDeductTaskContext.getRequestSerial(), manualDeductTaskContext.getDeductNo(),currentManualDeductTaskDetailBo.getDeductDetail(), JSON.toJSONString(manualDeductionSubmitResp));
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.submitBillDeductProcess;
    }
}
