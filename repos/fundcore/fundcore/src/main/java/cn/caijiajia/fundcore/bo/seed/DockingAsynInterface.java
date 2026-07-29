package cn.caijiajia.fundcore.bo.seed;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;

/**
 * Created by wangzhiwei on 2019/5/14.
 */
public interface DockingAsynInterface<T extends DockingRequest, F extends DockingResponse, RequestParamT> {
    T build(ProcessContext<RequestParamT> processContext, Object o);

    F call(T baseRequest, ProcessContext<RequestParamT> processContext, Object o);

    void record(Object o, ProcessContext<RequestParamT> processContext, T baseRequest, F baseResponse);

    ProcessResult execute(ProcessContext<RequestParamT> processContext, Object o);
}
