package cn.caijiajia.lendengine.service.lend.v3;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

public interface IBizFlowLendService<T> {
    String getBizNodeName();

    ProcessResult doProcessAction(ProcessContext<T> processContext, T t);

}
