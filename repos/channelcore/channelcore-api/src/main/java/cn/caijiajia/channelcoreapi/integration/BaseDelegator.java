package cn.caijiajia.channelcoreapi.integration;

import cn.caijiajia.channelcoreapi.constants.ResponseEnum;
import cn.caijiajia.channelcoreapi.util.FunctionUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * <pre>
 * 调外部接口代理基类
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/4/26
 */
public abstract class BaseDelegator {
	protected final Logger log = LoggerFactory.getLogger(getClass());
	
    /**
     * 调用外部系统委托方法
     * 有出参和入参
     *
     * @param func 执行函数
     * @param t    入参
     * @param <T>  入参泛型
     * @param <R>  出参泛型
     * @return 返回值
     */
    protected <T, R> R apply(T t, Function<T, R> func) {
        return FunctionUtil.apply(t, func, ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), callError());
    }

    /**
     * 调用外部系统委托方法
     * 无出参
     *
     * @param consumer 执行函数
     * @param <T>      入参泛型
     */
    protected <T> void apply(T t, Consumer<T> consumer) {
        FunctionUtil.apply(t, consumer, ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), callError());
    }


    /**
     * 调用外部系统委托方法
     * 无入参
     *
     * @param supplier 执行函数
     * @param <R>      出参泛型
     * @return 返回值
     */
    protected <R> R apply(Supplier<R> supplier) {
        return FunctionUtil.apply(supplier, ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), callError());
    }


    /**
     * 调用外部系统委托方法
     * 无入参
     * 无出参
     *
     * @param runnable 执行函数
     * @return 返回值
     */
    protected void apply(Runnable runnable) {
        FunctionUtil.apply(runnable, ResponseEnum.CALL_EXTERNAL_ERROR.getCode(), callError());
    }

    /**
     * 获取集合中的第一个元素
     *
     * @param dataList 集合
     * @param <T>      集合类型
     * @return 首个元素
     */
    protected <T> T findFirst(List<T> dataList) {
        return Optional.ofNullable(dataList).filter(CollectionUtils::isNotEmpty).map(list -> list.get(0)).orElse(null);
    }

    /**
     * 错误信息
     *
     * @return String
     */
    protected abstract String callError();

}
