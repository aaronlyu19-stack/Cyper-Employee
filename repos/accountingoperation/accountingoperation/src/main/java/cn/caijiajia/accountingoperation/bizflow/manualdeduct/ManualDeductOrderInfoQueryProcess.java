package cn.caijiajia.accountingoperation.bizflow.manualdeduct;

import cn.caijiajia.accountingoperation.constant.manualdeduct.BizFlowNodeEnum;
import cn.caijiajia.accountingoperation.service.manualdeduct.ManualDeductCommonService;
import cn.caijiajia.accountingoperation.service.offlinerepay.LoanRpcService;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.loan.common.bo.OrdersInfo;
import cn.caijiajia.loan.common.req.order.StageOrdersReq;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * @program: accountingoperation-parent
 * @description: 订单查询
 * @author: moruihai
 * @create: 2021-08-02 17:52
 **/

@Service("manualDeductOrderInfoQueryProcess")
@Slf4j
public class ManualDeductOrderInfoQueryProcess extends AbstractManualDeductBizFlowService<ManualDeductContext> {

    @Autowired
    private ManualDeductCommonService manualDeductCommonService;

    @Override
    public ProcessResult process(ProcessContext<ManualDeductContext> processContext, ManualDeductContext manualDeductContext) {

        StageOrdersResp stageOrdersResp = manualDeductCommonService.queryOrderInfo(manualDeductContext.getUid(), manualDeductContext.getOrderNoList());
        if (Objects.isNull(stageOrdersResp) || CollectionUtils.isEmpty(stageOrdersResp.getOrdersInfoList())) {
            throw new CjjClientException(12001, String.format("该订单号[%s]查找不到对应订单信息", manualDeductContext.getOrderNoList()));
        }
        manualDeductContext.setOrdersInfoList(stageOrdersResp.getOrdersInfoList());
        Map<String, OrdersInfo> ordersInfoMap = manualDeductContext.getOrdersInfoList().stream()
                .collect(Collectors.toMap(OrdersInfo::getOrderNo, Function.identity()));
        manualDeductContext.setOrdersInfoMap(ordersInfoMap);
        Map<String, OrdersInfo.PlanInfo> planInfoMap = new HashMap<>();
        manualDeductContext.getOrdersInfoList().forEach(v ->{
            v.getPlanInfoList().forEach(p ->{
                planInfoMap.put(p.getStagePlanNo(), p);
            });
        });
        //
        manualDeductContext.setPlanInfoMap(planInfoMap);
        return createSuccessProcessResult();
    }

    @Override
    protected BizFlowNodeEnum getCurrentBizFlowNode() {
        return BizFlowNodeEnum.manualDeductOrderInfoQueryProcess;
    }
}
