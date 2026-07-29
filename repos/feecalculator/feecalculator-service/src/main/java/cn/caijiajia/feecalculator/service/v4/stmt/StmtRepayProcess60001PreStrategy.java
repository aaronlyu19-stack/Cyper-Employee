package cn.caijiajia.feecalculator.service.v4.stmt;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.RepayInputBo;
import cn.caijiajia.feecalculator.common.v3.req.BillRepaymentTrialReq;
import cn.caijiajia.feecalculator.common.v4.bo.StmtRepayBizFlowContextV4;
import cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess.RepaySparkingService;
import cn.caijiajia.feecalculator.service.v4.BaseRepayTrialBizFlowProcess;
import cn.caijiajia.feecalculator.service.v4.RepayProcessBeanNameV4;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;


/**
 * desc:策略调用前置处理
 *
 * @author 1+7
 * @date 2024/4/7 2:01 PM
 */
@Component("stmt60001PreStrategy")
@Slf4j
public class StmtRepayProcess60001PreStrategy extends BaseRepayTrialBizFlowProcess<StmtRepayBizFlowContextV4> {

    @Autowired
    private RepaySparkingService repaySparkingService;

    @Override
    protected ProcessResult process(ProcessContext<StmtRepayBizFlowContextV4> contextV4ProcessContext, StmtRepayBizFlowContextV4 repayBizFlowContext) {
        BillRepaymentTrialReq repaymentTrialReqV3 = repayBizFlowContext.getRepaymentTrialReqV3();
        RepayInputBo repayInputBo = repaySparkingService.buildRepayInputBo(repayBizFlowContext, true);
        repayBizFlowContext.setSparklingStartTime(System.currentTimeMillis());//设置开始时间戳
        contextV4ProcessContext.addFact("REPAY", repayInputBo);
        contextV4ProcessContext.addFact("uid", repaymentTrialReqV3.getUid());
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return RepayProcessBeanNameV4.STMT_60001_PRE_STRATEGY.getDesc();
    }
}
