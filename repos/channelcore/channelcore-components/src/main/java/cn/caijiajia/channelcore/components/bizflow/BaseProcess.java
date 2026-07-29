package cn.caijiajia.channelcore.components.bizflow;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.channelcore.constants.channelfront.BizFact;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

/**
 * bizflow节点基类
 *
 * @author Xia Yu
 * @date in 2024/8/21 18:57
 */
@Slf4j
public abstract class BaseProcess<T> extends BaseBizFlowProcess<T> {

    @Override
    protected final ProcessResult doProcess(ProcessContext<T> processContext, T bizData) {
        try {
            ProcessResult idempotent = idempotent(processContext, bizData);
            if (idempotent != null) {
                return idempotent;
            }
            return process(processContext, bizData);
        } catch (CjjServerException ex) {
            log.warn("process biz error.", ex);
            return exceptionResult(processContext, bizData, ex);
        } catch (Exception ex) {
            log.warn("process biz error.", ex);
            return exceptionResult(processContext, bizData, ex);
        }
    }

    protected ProcessResult idempotent(ProcessContext<T> processContext, T bizData) {
        return null;
    }

    /**
     * 异常处理
     * 如果节点需要重试,抛出异常
     *
     * @param processContext processContext
     * @param bizData        bizData
     */
    @SneakyThrows
    protected ProcessResult exceptionResult(ProcessContext<T> processContext, T bizData, CjjServerException exception) {
        processContext.addFact(BizFact.ERROR_CODE.getCode(), exception.getCode());
        processContext.addFact(BizFact.ERROR_MSG.getCode(), exception.getMessage());
        handCjjServerExceptionBizStatus(bizData, exception);
        if (retryOnException(processContext, bizData, exception)) {
            throw exception;
        }
        return createErrorProcessResult(exception.getMessage());
    }

    @SneakyThrows
    protected ProcessResult exceptionResult(ProcessContext<T> processContext, T bizData, Exception exception) {
        processContext.addFact(BizFact.ERROR_CODE.getCode(), ChannelBusinessErrorEnum.SERVICE_ERROR.getCode());
        processContext.addFact(BizFact.ERROR_MSG.getCode(), exception.getMessage());
        handExceptionBizStatus(bizData, exception);
        throw exception;
    }

    protected void handCjjServerExceptionBizStatus(T bizData, CjjServerException exception) {

    }

    protected void handExceptionBizStatus(T bizData, Exception exception) {

    }

    protected boolean retryOnException(ProcessContext<T> processContext, T bizData, CjjServerException exception) {
        return false;
    }

    protected boolean retryOnException(ProcessContext<T> processContext, T bizData, Exception exception) {
        return true;
    }


    /**
     * 处理业务逻辑
     *
     * @param processContext 上下文对象
     * @param bizData        业务对象
     * @return ProcessResult
     */
    public abstract ProcessResult process(ProcessContext<T> processContext, T bizData);
}
