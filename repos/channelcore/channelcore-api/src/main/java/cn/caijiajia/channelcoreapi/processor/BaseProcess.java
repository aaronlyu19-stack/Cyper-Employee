package cn.caijiajia.channelcoreapi.processor;


import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.domain.BaseBO;
import cn.caijiajia.channelcoreapi.exception.ApiBizException;
import cn.caijiajia.framework.exceptions.CjjException;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 经营计划节点基类
 *
 * @param <T> 上下文参数
 */
@Slf4j
public abstract class BaseProcess<T> extends BaseBizFlowProcess<T> {

    @Override
    protected final ProcessResult doProcess(ProcessContext<T> processContext, T bizData) {
        try {
            // 节点幂等
            ProcessResult idempotent = this.idempotent(processContext, bizData);
            if (idempotent != null) {
                return idempotent;
            }
            // 执行节点
            return process(processContext, bizData);
        } catch (Exception ex) {
            // 系统异常
            log.warn("process error.", ex);
            return exceptionResult(processContext, bizData, ex);
        }
    }

    /**
     * 节点幂等
     *
     * @param processContext 节点上下文
     * @param bizData        业务领域对象
     * @return ProcessResult
     */
    protected ProcessResult idempotent(ProcessContext<T> processContext, T bizData) {
        return null;
    }

    /**
     * 系统异常处理
     * 处理业务数据后返回ERROR,中断业务流
     *
     * @param processContext 业务流上下文
     * @param bizData        业务数据
     * @param exception      异常
     * @return 是否重试
     */
    protected ProcessResult exceptionResult(ProcessContext<T> processContext, T bizData, Exception exception) {
        // 判断是否需要重试
        if (retryOnException(processContext, bizData, exception)) {
            return createPausedProcessResult(exception.getMessage());
        }
        // 业务数据处理
        this.handException(processContext, bizData, exception);
        // 返回ERROR,中断业务流
        return createErrorProcessResult(exception.getMessage());
    }


    /**
     * 是否重试
     * 目前bizflow无法获取是否最后一次重试,如果使用bziflow自带的重试,最后一次执行完之后会自动中断bizflow,导致业务数据仍然处理中
     * 需要业务系统判断是否重试,bizflow配置一直重试,直到业务系统判断不需要重试再中断
     * 节点自定义重试配置,调度任务每分钟重试一次,重试半小时后指定次数后自动退出
     *
     * @param processContext 业务流上下文
     * @param bizData        业务数据
     * @param exception      异常
     * @return 是否重试
     */
    protected boolean retryOnException(ProcessContext<T> processContext, T bizData, Exception exception) {
        return false;
    }

    /**
     * 真正业务流程
     *
     * @param processContext 业务流上下文
     * @param bizData        业务数据
     * @return ProcessResult
     */
    public abstract ProcessResult process(ProcessContext<T> processContext, T bizData);

    /**
     * 异常后处理业务数据
     *
     * @param bizData   业务数据
     * @param exception 异常
     */
    protected abstract void handException(ProcessContext<T> processContext, T bizData, Exception exception);

    /**
     * 设置异常场景下错误码和信息
     *
     * @param baseBO    业务对象
     * @param exception 异常
     */
    protected void setResultWithException(BaseBO baseBO, Exception exception) {
        baseBO.setCode(ResponseEnum.SYS_ERROR);
        baseBO.setMsg(StringUtils.defaultIfBlank(exception.getMessage(), ResponseEnum.SYS_ERROR.getMsg()));
        if (exception instanceof ApiBizException) {
            ApiBizException apiBizException = (ApiBizException) exception;
            final ResponseEnum errorResponseEnum = ResponseEnum.getErrorResponseEnum(apiBizException.getErrorCode());
            baseBO.setCode(errorResponseEnum);
            baseBO.setMsg(StringUtils.defaultIfBlank(errorResponseEnum.getMsg() + "-" + apiBizException.getMessage(), errorResponseEnum.getMsg()));
        }
    }
}
