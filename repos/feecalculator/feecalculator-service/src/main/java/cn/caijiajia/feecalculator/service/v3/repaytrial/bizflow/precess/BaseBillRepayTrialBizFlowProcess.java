package cn.caijiajia.feecalculator.service.v3.repaytrial.bizflow.precess;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.feecalculator.common.v3.bizflow.bo.BillRepayBizFlowContext;

/**
 * @author zhangxin
 * @date 2021-01-21 14:44
 */
public abstract class BaseBillRepayTrialBizFlowProcess extends BaseBizFlowProcess<BillRepayBizFlowContext> {

    @Override
    protected ProcessResult doProcess(ProcessContext<BillRepayBizFlowContext> processContext, BillRepayBizFlowContext repayBizFlowContext) {
        initFacts(processContext, repayBizFlowContext);
        return process(repayBizFlowContext);
    }

    protected abstract ProcessResult process(BillRepayBizFlowContext repayBizFlowContext);

    protected void initFacts(ProcessContext<BillRepayBizFlowContext> processContext, BillRepayBizFlowContext repayBizFlowContext){

    }


}
