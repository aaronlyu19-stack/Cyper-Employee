package cn.caijiajia.channelcore.service.util;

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

}
