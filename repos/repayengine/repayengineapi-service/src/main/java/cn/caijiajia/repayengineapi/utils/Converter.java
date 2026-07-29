package cn.caijiajia.repayengineapi.utils;

/**
 * 对象装换
 * @description: 对象装换
 * @author: wuqingwu
 * @create: 2024/09/20 11:03
 */
@FunctionalInterface
public interface Converter<S, T> {

    /**
     * 对象装换
     * @param source 原始值
     * @return 后值
     */
    T convert(S source);
}
