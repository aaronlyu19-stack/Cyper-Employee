package cn.caijiajia.repayengine.service.repay.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.repayengine.domain.context.RepayContext;

/**
 * @desc：TODO
 * @date：2019-08-02 14:58
 * @author：lujie
 */
public interface IBizFlowService {

    void initFacts(ProcessContext<RepayContext> processContext);

    void initRepayContext(RepayContext repayContext);

    void preMonitor(RepayContext repayContext);

    void preProcess(RepayContext repayContext);

    ProcessResult process(RepayContext repayContext);

    void refreshProcessResult(ProcessResult result);

    void postProcess(RepayContext repayContext);

    void postMonitor(RepayContext repayContext);

    void refreshRepayContext(RepayContext repayContext);

    void refreshFacts(ProcessContext<RepayContext> processContext);

    void refreshProcessContext(ProcessContext<RepayContext> processContext);
}
