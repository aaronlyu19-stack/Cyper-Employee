package cn.caijiajia.fundcore.bo.seed;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.common.constant.BizFlowStatus;
import cn.caijiajia.bizflow.decision.core.constant.PipelineExecStatus;
import lombok.extern.slf4j.Slf4j;

/**
 * Created by wangzhiwei on 2019/5/14.
 */
@Slf4j
public abstract class DockingAsynAction<T extends DockingRequest, F extends DockingResponse, RequestParamT> implements DockingAsynInterface<T, F, RequestParamT> {
    private static final String CUT_DAY = "cutday";

    @Override
    public abstract T build(ProcessContext<RequestParamT> processContext, Object o);

    @Override
    public abstract F call(T baseRequest, ProcessContext<RequestParamT> processContext, Object o);

    @Override
    public abstract void record(Object o, ProcessContext<RequestParamT> processContext, T baseRequest, F baseResponse);

    protected  ProcessResult callFail(F baseResponse){
        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS)
                .isSaveProcessInfo(Boolean.valueOf(true))
                .build();
    }

    @Override
    public ProcessResult execute(ProcessContext<RequestParamT> processContext, Object o) {
        T baseRequest = build(processContext, o);
        F baseResponse = call(baseRequest, processContext, o);

        if (null != baseResponse
                && null != baseResponse.getExecStatus()
                && PipelineExecStatus.PAUSED.equals(baseResponse.getExecStatus())) {
            return ProcessResult.builder()
                    .processExecStatus(BizFlowStatus.PAUSED)
                    .message("交互策略暂停")
                    .isSaveProcessInfo(Boolean.valueOf(false))
                    .build();
        }
        record(o, processContext, baseRequest, baseResponse);
        if(baseResponse==null){
            ProcessResult processResult = callFail(baseResponse);
            if(processResult!=null){
                return processResult;
            }

        }
        if (null != baseResponse
                && null != baseResponse.getExecStatus()
                && PipelineExecStatus.PAUSED.equals(baseResponse.getExecStatus())) {
            return ProcessResult.builder()
                    .processExecStatus(BizFlowStatus.PAUSED)
                    .message("落库策略暂停")
                    .isSaveProcessInfo(Boolean.valueOf(false))
                    .build();
        }
        return ProcessResult.builder()
                .processExecStatus(BizFlowStatus.SUCCESS)
                .isSaveProcessInfo(Boolean.valueOf(true))
                .build();
    }
}
