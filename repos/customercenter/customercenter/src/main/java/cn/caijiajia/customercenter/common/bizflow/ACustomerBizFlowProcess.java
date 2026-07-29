package cn.caijiajia.customercenter.common.bizflow;

import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.bizflow.process.api.BaseBizFlowProcess;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.mvc.exceptions.CjjClientException;

/**
 * 客户中心bizflow执行器
 *
 * @author 付晓飞
 * @date 2025/4/1 11:31
 */
public abstract class ACustomerBizFlowProcess<T extends IExceptionContext> extends BaseBizFlowProcess<T> {

    @Override
    protected ProcessResult doProcess(ProcessContext<T> context, T requestParam) {
        try {
            return process(context, requestParam);
        } catch (CjjClientException e) {
            LogUtil.warn("bizflow执行异常", this.getClass().getName(), e);
            context.getRequestParam().setException(e);
            throw e;
        } catch (Exception e) {
            LogUtil.error("bizflow执行异常", this.getClass().getName(), e);
            context.getRequestParam().setException(e);
            throw e;
        } finally {
            postProcess(context);
        }
    }

    public abstract ProcessResult process(ProcessContext<T> context, T requestParam);

    /**
     * 后置处理
     *
     * @param context 上下文
     */
    public void postProcess(ProcessContext<T> context) {

    }

    /**
     * 添加上下文参数
     *
     * @param context 上下文
     * @param key     参数key
     * @param value   参数值
     * @param <T>     上下文参数类型
     */
    public static <T> void putFact(ProcessContext<T> context, String key, Object value) {
        context.getFacts().put(key, value);
    }

    /**
     * 移除上下文参数
     *
     * @param context 上下文
     * @param key     参数key
     * @param <T>     上下文参数类型
     */
    public static <T> void removeFact(ProcessContext<T> context, String key) {
        context.getFacts().remove(key);
    }

    /**
     * 获取上下文参数
     *
     * @param context 上下文
     * @param key     参数key
     * @param <T>     上下文参数类型
     * @return 参数值
     */
    public static <T,R> T getFact(ProcessContext<R> context, String key) {
        return (T) context.getFacts().get(key);
    }

}