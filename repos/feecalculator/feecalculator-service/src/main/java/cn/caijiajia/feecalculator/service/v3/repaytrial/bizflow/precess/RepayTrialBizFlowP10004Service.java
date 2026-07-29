package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.constant.TrialSceneEnum;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderInfoBo;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.OrderRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.StagePlanInfoBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentDetailByDeduct;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.DeductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 入账明细参数拼接
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P10004")
public class RepayTrialBizFlowP10004Service extends BaseOrderRepayTrialBizFlowProcess {

    @Autowired
    private DeductService deductService;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult process(OrderRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();

        //原始订单
        Map<String, OrderInfoBo> originalOrderMap = repaymentTrialBo.getOrderList()
                .stream()
                .collect(Collectors.toMap(OrderInfoBo::getOrderNo, Function.identity()));

        //还款金额分配到分期
        Map<String, List<StagePlanInfoBo>> deductRepayPlan = repayBizFlowContext.getDeductRepayPlan();

        //分配还款金额
        List<RepaymentDetailByDeduct> repaymentDetails = deductService.buildRepaymentDetail(repaymentTrialBo.getTrialDeducts(), deductRepayPlan, originalOrderMap);
        // 试算阶段只返回本次还款提交分期的明细
        if (!TrialSceneEnum.INCOME.name().equals(repaymentTrialBo.getTrialScene())) {
            deductService.filterByInputPlan(originalOrderMap, repaymentDetails);
        }

        RepaymentTrialRespV3 repaymentTrialRespV3 = new RepaymentTrialRespV3();
        repaymentTrialRespV3.setRepaymentDetailByDeducts(repaymentDetails);
        repayBizFlowContext.setRepaymentTrialRespV3(repaymentTrialRespV3);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P10004-试算数据组装", stTim);

        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P10004-试算数据组装";
    }
}
