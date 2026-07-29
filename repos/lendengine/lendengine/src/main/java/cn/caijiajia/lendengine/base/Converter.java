package cn.caijiajia.lendengine.base;

/**
 * @Auther: houjun
 * @Date: 2018/5/16 18:54
 * @Description:
 */
public interface Converter<S, T> {

    T convert(S source);
}
