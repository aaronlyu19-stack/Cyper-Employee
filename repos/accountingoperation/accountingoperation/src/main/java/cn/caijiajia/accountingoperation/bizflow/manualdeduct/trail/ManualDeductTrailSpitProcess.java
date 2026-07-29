package cn.caijiajia.accountingoperation.bizflow.manualdeduct.trail;

import cn.caijiajia.accountingoperation.bizflow.manualdeduct.AbstractManualDeductBizFlowService;
import cn.caijiajia.accountingoperation.bizflow.manualdeduct.ManualDeductContext;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @program: accountingoperation-parent
 * @description: 人工扣款试算拆分
 * @author: moruihai
 * @create: 2021-08-02 18:41
 **/
@Service("manualDeductTrailSpitProcess")
@Slf4j
public class ManualDeductTrailSpitProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        /*ManualDeductionTrailReq trailReq = manualDeductContext.getTrailReq();
        List<TrailOrderInfo> trailOrderInfoList = trailReq.getTrailOrderInfoList();
        Map<String, OrdersInfo.PlanInfo> planInfoMap = manualDeductContext.getPlanInfoMap();
        //结清试算 拆分预期分期和未到期分期
        Date currentDate = new Date();
        List<TrailOrderInfo> overDueOrderInfoList = trailOrderInfoList.stream()
                .filter(item -> DateUtil.compareDate(planInfoMap.get(item.getStagePlanNo()).getRepaymentDate(),currentDate)<=0).collect(Collectors.toList());
        manualDeductContext.setOverDueOrderInfoList(overDueOrderInfoList);
        List<TrailOrderInfo> unDueOrderInfoList = trailOrderInfoList.stream()
                .filter(item -> DateUtil.compareDate(planInfoMap.get(item.getStagePlanNo()).getRepaymentDate(),currentDate)>0).collect(Collectors.toList());
        manualDeductContext.setUnDueOrderInfoList(unDueOrderInfoList);*/
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductTrailSpitProcess;
    }
}
