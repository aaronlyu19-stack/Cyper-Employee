package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import cn.caijiajia.feecalculator.service.OrderInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20002")
public class RepayTrialBizFlowP20002Service extends BaseBillRepayTrialBizFlowProcess {

    @Autowired
    private OrderInfoService orderService;

    @Autowired
    private DeductService deductService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getOriginalRepaymentTrialBo();
        //查询订单信息
        List<OrderInfoBo> orderList = orderService.queryOrderByStmtNo(repayBizFlowContext.getLogId(),
            repayBizFlowContext.getRepaymentTrialReqV3()
                , repaymentTrialBo.getRepayTrialConfigsMap());
        repaymentTrialBo.setOrderList(orderList);

        //未传入试算单时，内部构造试算单
        deductService.buildTrialDeduct(repaymentTrialBo);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P20002-查询订单数据&订单配置&调用资方试算";
    }
}
