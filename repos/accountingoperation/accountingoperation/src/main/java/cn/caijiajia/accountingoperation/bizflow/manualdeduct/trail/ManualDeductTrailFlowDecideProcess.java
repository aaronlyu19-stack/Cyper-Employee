package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.ApiChannelEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.DeductTagEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description:试算分支判断
 * @author: moruihai
 * @create: 2021-08-02 16:58
 **/

@Service("manualDeductTrailFlowDecideProcess")
@Slf4j
public class ManualDeductTrailFlowDecideProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        boolean includeMeuTuan = manualDeductContext.getOrdersInfoList().stream().allMatch(item -> ApiChannelEnum.MEITUAN.name().equals(item.getChannel()));
        manualDeductContext.setRequestOrderInfoList(manualDeductContext.getTrailReq().getTrailOrderInfoList());
        manualDeductContext.setTrailDate(manualDeductContext.getTrailReq().getTrailDate());
        if(includeMeuTuan){
            return createSuccessProcessFlag(processContext, AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P001);
        }
        if(DeductTagEnum.O.name().equals(manualDeductContext.getTrailReq().getDeductTag())){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P002);
        }
        if(DeductTagEnum.A.name().equals(manualDeductContext.getTrailReq().getDeductTag())){
            return createSuccessProcessFlag(processContext,AccountingoperationConstants.PROCESSID,AccountingoperationConstants.PROCESSID_P003);
        }
        return createErrorProcessResult("未知流程节点");
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductTrailFlowDecideProcess;
    }
}
