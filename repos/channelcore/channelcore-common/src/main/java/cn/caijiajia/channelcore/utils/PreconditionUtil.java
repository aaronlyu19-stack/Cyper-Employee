package cn.caijiajia.channelcore.utils;

import java.util.function.Supplier;

/**
 * <pre>
 * 参数校验工具类
 * </pre>
 *
 * @author wangtaotao
 * @date 2022/10/10
 */
public class PreconditionUtil {


    /**
     * 校验表达式,不通过抛出指定异常
     * @param expression
     * @param exceptionSupplier
     * @param <X>
     * @throws X
     */
    public static <X extends Throwable> void checkArgument(boolean expression, Supplier<? extends X> exceptionSupplier) throws X {
        if (!expression) {
            throw exceptionSupplier.get();
        }
    }


    /**
     * 抛出指定异常
     * @param exceptionSupplier 异常函数
     * @param <X> 异常类型
     * @throws X 异常对象
     */
    public static <X extends Throwable> void throwException(Supplier<? extends X> exceptionSupplier) throws X {
            throw exceptionSupplier.get();
    }

}
