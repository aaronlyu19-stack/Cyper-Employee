package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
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
@Component("stmt90000RefundTrial")
@Slf4j
public class StmtRepayProcess90000RefundTrial extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {

    @Autowired
    private RefundTrialService refundTrialService;
    @Autowired
    private OrderInfoService orderInfoService;

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> processContext, StmtRepayBizFlowContextV4 stmtContextV4) {
        // 入账场景才进行退款试算
        stmtContextV4.getBillRepaymentTrialResp().getCouponRepaymentTrialResps().forEach(repaymentTrialRespV3 -> {
            Map<String, RepaymentOrderResult> orderResultMap = repaymentTrialRespV3.getRepaymentTrialRespV3().getOrderResultMap();

            List<OrderInfoBo> orderInfoBos = orderInfoService.transferOrderInfoList(stmtContextV4.getOrderInfoMapByScene());
            refundTrialService.calcRefundAmt(orderInfoBos, stmtContextV4.getRepayDate(), orderResultMap, true);
        });
        return createSuccessProcessResult();
    }


    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_90000_BUILD_REFUND_TRIAL.getDesc();
    }
}
