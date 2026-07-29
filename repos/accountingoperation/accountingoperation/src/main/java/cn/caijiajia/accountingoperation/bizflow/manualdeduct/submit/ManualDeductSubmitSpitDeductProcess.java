package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @program: accountingoperation-parent
 * @description: 拆分扣款
 * @author: moruihai
 * @create: 2021-08-03 12:02
 **/

@Service("manualDeductSubmitSpitDeductProcess")
@Slf4j
public class ManualDeductSubmitSpitDeductProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> overDueOrderInfoList = manualDeductContext.getOverDueOrderInfoList();
        List<TrailOrderInfo> unDueOrderInfoList = manualDeductContext.getUnDueOrderInfoList();
        if(CollectionUtils.isNotEmpty(overDueOrderInfoList)){
            manualDeductContext.setAcutalOrderInfoList(overDueOrderInfoList);
        }else {
            manualDeductContext.setAcutalOrderInfoList(unDueOrderInfoList);
        }
        if(CollectionUtils.isNotEmpty(overDueOrderInfoList) && CollectionUtils.isNotEmpty(unDueOrderInfoList)){
            manualDeductContext.setContinueDeduct(Indicator.Y.name());
        }
        return createSuccessProcessResult();
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitSpitDeductProcess;
    }
}
