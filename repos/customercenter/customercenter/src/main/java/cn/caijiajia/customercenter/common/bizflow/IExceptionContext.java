package cn.caijiajia.customercenter.common.bizflow;

/**
 * 客户中心bizflow上下文
 *
 * @author 付晓飞
 * @date 2025/4/1 10:53
 */
public interface IExceptionContext {

    /**
     * 获取异常
     * @return 执行异常
     */
    Exception getException();

    /**
     * 设置异常
     *
     * @param exception 异常
     */
    void setException(Exception exception);
}
