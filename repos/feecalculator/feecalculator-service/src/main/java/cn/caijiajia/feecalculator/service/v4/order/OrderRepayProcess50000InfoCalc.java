package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * desc:
 *
 * @author 1+7
 * @date 2024/4/7 2:01 PM
 */
@Component("order50000InfoCalc")
@Slf4j
public class OrderRepayProcess50000InfoCalc extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private RepayTrialService repayTrialService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 repayBizFlowContext) {
        RepaymentTrialReqV3 reqV3 = repayBizFlowContext.getRepaymentTrialReqV3();
        // 单还款场景内，订单相关处理
        repayTrialService.orderInfoCalcByScene(repayBizFlowContext, reqV3.getTrialScene(), reqV3.getTrialType(), reqV3.getExtraInfo());
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_50000_INFO_CALC.getDesc();
    }
}
