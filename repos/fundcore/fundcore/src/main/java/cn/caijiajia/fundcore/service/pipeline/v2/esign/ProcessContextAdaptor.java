package cn.caijiajia.fundcore.service.pipeline.v2.esign;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.data.ProcessInfo;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Delegate;

@RequiredArgsConstructor
public abstract class ProcessContextAdaptor<T> implements ProcessContext<T> {
    @Delegate(excludes = Exclude.class)
    private ProcessContext bizflowProcessContext;

    public ProcessContextAdaptor(ProcessContext processContext) {
        bizflowProcessContext=processContext;
    }

    @Override
    public  T getRequestParam() {
        return null;
    }

    interface Exclude<T>{
        T getRequestParam();
    }
}
