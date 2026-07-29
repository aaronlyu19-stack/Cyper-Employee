package cn.caijiajia.accountingoperation.bizflow.manualdeduct.submit;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.AccountingoperationConstants;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.constant.manualdeduct.Indicator;
import cn.caijiajia.bankgateway.common.constant.StageOrderStatus;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.repayengine.common.resp.RepayApplyResultResp;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 非逾期订单校验
 * @author: moruihai
 * @create: 2021-08-03 12:06
 **/

@Service("manualDeductSubmitUndueCheckProcess")
@Slf4j
public class ManualDeductSubmitUndueCheckProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        RepayApplyResultResp repayApplyResultResp = manualDeductContext.getRepayApplyResultResp();

        if(Indicator.Y.name().equals(manualDeductContext.getContinueDeduct())){
            if(repayApplyResultResp != null && repayApplyResultResp.getStatus().isSuccess()){
                //过滤待扣分期中结清部分
                Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
                List<TrailOrderInfo> unDueOrderInfoList = manualDeductContext.getUnDueOrderInfoList().stream()
                        .filter(item -> StageOrderStatus.LENDING.name().equals(planInfoMap.get(item.getStagePlanNo()).getLendStatus())).collect(Collectors.toList());
                if(CollectionUtils.isNotEmpty(unDueOrderInfoList)){
                    manualDeductContext.setUnDueOrderInfoList(unDueOrderInfoList);
                    manualDeductContext.setAcutalOrderInfoList(unDueOrderInfoList);
                    manualDeductContext.setContinueDeduct(Indicator.N.name());
                    return createSuccessProcessFlag(processContext,AccountingoperationConstants.CONTINUEDEDUCT,Indicator.Y.name());
                }

            }
        }
        return createSuccessProcessFlag(processContext, AccountingoperationConstants.CONTINUEDEDUCT,Indicator.N.name());
    }
    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductSubmitUndueCheckProcess;
    }
}
