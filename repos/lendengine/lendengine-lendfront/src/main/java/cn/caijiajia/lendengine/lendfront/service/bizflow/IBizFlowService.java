package cn.caijiajia.lendengine.lendfront.service.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

public interface IBizFlowService<T> {

	void initFacts(ProcessContext<T> processContext);

	void initContext(T context);

	void preProcess(T context);

	ProcessResult process(ProcessContext<T> processContext, T context);

	void postProcess(T context);

}
