package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductDataRecordManage;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ManualDeductResultEnum;
import cn.caijiajia.accountingoperation.domain.ManualDeductDataRecord;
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
 * @program: accountingoperation-parent
 * @description: 逾期扣款等待扣款结果
 * @author: moruihai
 * @create: 2021-08-03 11:11
 **/

@Service("manualDeductSubmitWaitResultProcess")
@Slf4j
public class ManualDeductSubmitWaitResultProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private ManualDeductDataRecordManage manualDeductDataRecordManage;

    @Autowired
    private RepayFeignClientProxy repayFeignClientProxy;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        //1. 扣款提交失败的结束流程
        RepayApplySubmitResp repayApplySubmitResp = manualDeductContext.getRepayApplySubmitResp();
        if(RepayStatus.INIT_ABORT.equals(repayApplySubmitResp.getStatus())){
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSEND, Indicator.Y.name());
        }
        //2. 查询本地库是否状态为终态
       /* ManualDeductDataRecord manualDeductDataRecord = manualDeductDataRecordManage.queryManualDeductDataRecordByDeductExecNo(manualDeductContext.getDeductExecNo());
        if(ManualDeductResultEnum.valueOf(manualDeductDataRecord.getHandleStatus()).isEnd()){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSEND,Indicator.Y.name());
        }*/
        manualDeductContext.setCurrentManualDeductResultEnum(ManualDeductResultEnum.HANDLING);
        //3. 处理中的调RE 查询接口
        RepayApplyResultResp repayApplyResultResp = repayFeignClientProxy.queryApplyResult(manualDeductContext.getDeductExecNo());
        if(repayApplyResultResp != null && (repayApplyResultResp.getStatus().isFinished())){
            if(repayApplyResultResp.getStatus().isInitAbort()){
                return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSEND,Indicator.Y.name());
            }
            manualDeductContext.setRepayApplyResultResp(repayApplyResultResp);
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSEND,Indicator.N.name());
        }
        //4. 接口状态非终态继续等待循环
        return createPausedProcessResult("需要重试查询RE结果");

    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitWaitResultProcess;
    }
}
