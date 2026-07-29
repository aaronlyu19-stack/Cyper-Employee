package cn.caijiajia.repayengine.util;

/**
 * @author houjun
 * @date 2018/5/16 18:54
 */
@FunctionalInterface
public interface Converter<S, T> {

    T convert(S source);
}
