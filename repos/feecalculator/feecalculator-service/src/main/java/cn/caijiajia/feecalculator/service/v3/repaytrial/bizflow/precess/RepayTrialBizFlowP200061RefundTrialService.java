package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BizFlowRepaymentTrialBo;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentOrderResult;
import cn.caijiajia.feecalculator.common.v3.resp.RepaymentTrialRespV3;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;


@Slf4j
@Service("BillRefundTrial")
public class RepayTrialBizFlowP200061RefundTrialService extends BaseBillRepayTrialBizFlowProcess {

    @Autowired
    private RepayTrialBizFlowP10006Service repayTrialBizFlowP10006Service;
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    public String getName() {
        return "P200061-账单制计算退款挡板相关数据";
    }

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();
        RepaymentTrialRespV3 repaymentTrialRespV3 = repayBizFlowContext.getRepaymentTrialRespV3();
        BizFlowRepaymentTrialBo repaymentTrialBo = repayBizFlowContext.getRepaymentTrialBo();
        Map<String, RepaymentOrderResult> orderResultMap = repaymentTrialRespV3.getOrderResultMap();

        repayTrialBizFlowP10006Service.calcRefundAmt(repaymentTrialBo, orderResultMap, true);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P200061-账单制计算退款挡板相关数据", stTim);

        return createSuccessProcessResult();
    }

}