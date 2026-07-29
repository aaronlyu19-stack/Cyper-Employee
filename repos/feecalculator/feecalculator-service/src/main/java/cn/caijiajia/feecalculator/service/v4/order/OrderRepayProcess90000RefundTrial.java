package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.repaytrial.RefundTrialService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/10 7:51 PM
 */
@Component("order90000RefundTrial")
@Slf4j
public class OrderRepayProcess90000RefundTrial extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private RefundTrialService refundTrialService;
    @Autowired
    private OrderInfoService orderInfoService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> processContext, OrderRepayBizFlowContextV4 contextV4) {
        // 入账场景才进行退款试算
        Map<String, RepaymentOrderResult> orderResultMap = contextV4.getRepaymentTrialRespV3().getOrderResultMap();
        List<OrderInfoBo> orderInfoBos = orderInfoService.transferOrderInfoList(contextV4.getOrderInfoMapByScene());
        refundTrialService.calcRefundAmt(orderInfoBos, contextV4.getRepayDate(), orderResultMap, false);
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_90000_BUILD_REFUND_TRIAL.getDesc();
    }
}
