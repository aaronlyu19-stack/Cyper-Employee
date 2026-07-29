package cn.caijiajia.feecalculator.service.v4.order;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.req.RepaymentTrialReqV3;
import cn.caijiajia.feecalculator.common.v4.bo.OrderRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import cn.caijiajia.feecalculator.service.repaytrial.RepayTrialService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * desc:账期制基本订单数据处理准备
 *
 * @author 1+7
 * @date 2024/4/2 11:01 PM
 */
@Component("order20000BaseInfo")
@Slf4j
public class OrderRepayProcess20000BaseInfo extends BaseRepayTrialBizFlowProcess<OrderRepayBizFlowContextV4> {

    @Autowired
    private RepayTrialService repayTrialService;
    @Autowired
    private OrderInfoService orderService;

    @Override
    protected ProcessResult process(ProcessContext<OrderRepayBizFlowContextV4> contextV4ProcessContext, OrderRepayBizFlowContextV4 repayBizFlowContext) {
        RepaymentTrialReqV3 req = repayBizFlowContext.getRepaymentTrialReqV3();

        List<OrderInfoBo> origOrderBos = orderService.getOrigRepayOrderInfo(req.getOrderList(),req.getRepayTrialConfigsMap());
        // context信息封装
        repayTrialService.buildContext(repayBizFlowContext, origOrderBos, req.getRepayAmount(), req.getTrialDeducts(), req.getTrialType(), null);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.ORDER_20000_BASE_INFO.getDesc();
    }

}
