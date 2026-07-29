package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.bo.trail.TrailCommonResp;
import cn.caijiajia.accountingoperation.common.bo.manualdeduction.TrailOrderInfo;
import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.NewTrialService;
import cn.caijiajia.accountingoperation.service.ProductConfigService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 结清试算
 * @author: moruihai
 * @create: 2021-08-03 11:09
 **/

@Service("manualDeductAllTrailProcess")
@Slf4j
public class ManualDeductAllTrailProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private NewTrialService newTrialService;
    @Autowired
    private ProductConfigService productConfigService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {
        // 是否包含灵活还款
        boolean containsFreeRepay = isContainsFreeRepay(manualDeductContext);

        Integer submitRepayAmount = null;
        if (containsFreeRepay) {
            // 临时兼容，包含灵活还款订单时，按指定分期金额byAmount提交试算
            submitRepayAmount = manualDeductContext.getRequestOrderInfoList().stream()
                    .mapToInt(e -> manualDeductContext.getPlanInfoMap().get(e.getStagePlanNo()).getLeftAmount()).sum();
        }
        TrailCommonResp trailCommonResp = newTrialService.callTrailCommonMethod(manualDeductContext.getRequestOrderInfoList(),
                manualDeductContext.getUid(), manualDeductContext.getTrailDate(), submitRepayAmount);
        if(CollectionUtils.isNotEmpty(trailCommonResp.getOverDueOrderInfoList())){
            manualDeductContext.setOverDueOrderInfoList(trailCommonResp.getOverDueOrderInfoList());
        }
        if(CollectionUtils.isNotEmpty(trailCommonResp.getUnDueOrderInfoList())){
            manualDeductContext.setUnDueOrderInfoList(trailCommonResp.getUnDueOrderInfoList());
        }

        manualDeductContext.setTrailPlanInfoBos(trailCommonResp.getTrailPlanInfoBos());
        return createSuccessProcessResult();
    }

    private boolean isContainsFreeRepay(ManualDeductContext manualDeductContext) {
        List<TrailOrderInfo> freeRepayOrders = manualDeductContext.getRequestOrderInfoList().stream().filter(e -> {
            OrdersInfo ordersInfo = manualDeductContext.getOrdersInfoMap().get(e.getOrderNo());
            return productConfigService.isFreeRepayProduct(ordersInfo.getProductCd());
        }).collect(Collectors.toList());
        return CollectionUtils.isNotEmpty(freeRepayOrders);
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductAllTrailProcess;
    }
}
