package cn.caijiajia.user.utils.parallel;

import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * chencheng 2020/2/17
 */
public abstract class ParallelExecuteUtil<R,P> {
    //1.执行任务的定义

    //2.包装返回

    //3.结果值的等待获取

    //接口定义
    public abstract R function(P param) throws Exception;

    public ParallelResult<R> execute(P param){
        final Map<String, Object> allParamsMap = ParameterThreadLocalUtils.getAllParamsMap();
        CompletableFuture<R> future = CompletableFuture.supplyAsync(() -> {
            try {
                ParameterThreadLocalUtils.setParameterThreadLocal(allParamsMap);
                return function(param);
            } catch (Exception e) {
                throw new CompletionException(e);
            }
        });
        return new ParallelResult(future);
    }
}
