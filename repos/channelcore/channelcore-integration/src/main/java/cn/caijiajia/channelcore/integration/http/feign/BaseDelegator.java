package cn.caijiajia.channelcore.integration.http.feign;

import cn.caijiajia.framework.exceptions.CjjException;
import cn.caijiajia.framework.exceptions.HttpClientException;
import lombok.extern.slf4j.Slf4j;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * <pre>
 * 调外部接口代理基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/26
 */
@Slf4j
public class BaseDelegator {

    /**
     * 调用外部系统委托方法
     *
     * @param func
     * @param t
     * @param <T>
     * @param <R>
     * @return
     */
    protected <T, R> R delegator(T t, Function<T, R> func) {
        try {
            return func.apply(t);
        } catch (CjjException e) {
            log.warn("channel core call external cjj error", e);
            throw e;
        } catch (HttpClientException e) {
            log.warn("channel core call external http error", e);
            throw e;
        } catch (Exception e) {
            log.warn("channel core call external system error", e);
            throw e;
        }
    }

    /**
     * 调用外部系统委托方法
     *
     * @param consumer
     * @param <T>
     * @return
     */
    protected <T> void delegator(T t, Consumer<T> consumer) {
        try {
            consumer.accept(t);
        } catch (CjjException e) {
            log.warn("channel core call external cjj error", e);
            throw e;
        } catch (HttpClientException e) {
            log.warn("channel core call external http error", e);
            throw e;
        } catch (Exception e) {
            log.warn("channel core call external system error", e);
            throw e;
        }
    }

}
