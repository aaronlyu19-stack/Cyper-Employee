package cn.caijiajia.paymentengine.util;

@FunctionalInterface
public interface Converter<S, T> {

    T convert(S source);
}