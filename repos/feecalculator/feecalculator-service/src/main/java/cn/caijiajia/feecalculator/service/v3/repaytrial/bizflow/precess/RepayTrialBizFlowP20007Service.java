package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;
import cn.caijiajia.feecalculator.common.v3.resp.BillRepaymentTrialResp;
import cn.caijiajia.feecalculator.common.v3.resp.CouponRepaymentTrialResp;
import cn.caijiajia.feecalculator.service.constant.LogMonitorKeyEnum;
import cn.caijiajia.feecalculator.service.log.LogMonitorService;
import cn.caijiajia.feecalculator.service.log.LogMonitorUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhangxin
 * @date 2021-01-21 14:17
 */
@Service("P20007")
public class RepayTrialBizFlowP20007Service extends BaseBillRepayTrialBizFlowProcess {
    @Autowired
    private LogMonitorService logMonitorService;

    @Override
    protected ProcessResult process(BillRepayBizFlowContext repayBizFlowContext) {
        long stTim = System.currentTimeMillis();

        List<CouponRepaymentTrialResp> couponRepaymentTrialResps = repayBizFlowContext.getCouponRepaymentTrialResps();

        BillRepaymentTrialResp billRepaymentTrialResp = BillRepaymentTrialResp.builder()
                .couponRepaymentTrialResps(couponRepaymentTrialResps)
                .build();

        repayBizFlowContext.setBillRepaymentTrialResp(billRepaymentTrialResp);

        //bizflow耗时监控
        logMonitorService.bizflowLogMonitor(LogMonitorKeyEnum.REPAY_TRIAL_BIZFLOW_TIME_CONSUME, "P20007-构造试算响应", stTim);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return "P20007-构造试算响应";
    }


}
