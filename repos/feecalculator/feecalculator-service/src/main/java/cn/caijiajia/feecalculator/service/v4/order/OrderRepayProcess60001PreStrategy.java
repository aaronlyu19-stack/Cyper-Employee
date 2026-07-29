package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayInputBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;


/**
 * desc:策略调用前置处理
 *
 * @author 1+7
 * @date 2024/4/7 2:01 PM
 */
@Component("order60001PreStrategy")
@Slf4j
public class OrderRepayProcess60001PreStrategy extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private RepaySparkingService repaySparkingService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 repayBizFlowContext) {
        RepaymentTrialReqV3 repaymentTrialReqV3 = repayBizFlowContext.getRepaymentTrialReqV3();
        List<OrderInfoBo> inputOrderList = repaySparkingService.buildInputOrderList(repayBizFlowContext.getThisRepayOrders());
        RepayInputBo repayInputBo = RepayInputBo.builder()
                .orderList(inputOrderList)
                .trialDeducts(repayBizFlowContext.getTrialDeducts())
                .isBill(false)
                .repayDate(repayBizFlowContext.getRepayDate())
                .build();
        repayBizFlowContext.setSparklingStartTime(System.currentTimeMillis());//设置开始时间戳
        contextV4ProcessContext.addFact("REPAY", repayInputBo);
        contextV4ProcessContext.addFact("uid", repaymentTrialReqV3.getUid());
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_60001_PRE_STRATEGY.getDesc();
    }
}
