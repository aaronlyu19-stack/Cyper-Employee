package cn.caijiajia.paymentengine.service.process;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.paymentengine.domain.context.Context;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/10/29 17:17
 */
public interface IBizFlowService {

    void initFacts(ProcessContext<Context> processContext);

    void initcontext(Context context);

    void preMonitor(Context context);

    void preProcess(Context context);

    ProcessResult process(Context context);

    void refreshProcessResult(ProcessResult result);

    void postProcess(Context context);

    void postMonitor(Context context);

    void refreshcontext(Context context);

    void refreshFacts(ProcessContext<Context> processContext);

    void refreshProcessContext(ProcessContext<Context> processContext);
}
