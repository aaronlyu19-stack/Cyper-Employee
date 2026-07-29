package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P10002")
public class RepayTrialBizFlowP10002Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private OrderInfoService orderService;

    @Autowired
    private DeductService deductService;

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
        //查询订单信息
        List<OrderInfoBo> orderList = orderService.queryOrderInfoByOrder(repayBizFlowContext.getLogId(), repaymentTrialBo);
        repaymentTrialBo.setOrderList(orderList);

        //未传入试算单时，内部构造试算单
        deductService.buildTrialDeduct(repaymentTrialBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P10002-查询订单数据&订单配置&调用资方试算";
    }

    @Override
    protected void initFacts(ProcessContext<OrderRepayBizFlowContext> processContext, OrderRepayBizFlowContext repayBizFlowContext) {
        processContext.addFact("sparklFlag", Boolean.TRUE);
    }
}
