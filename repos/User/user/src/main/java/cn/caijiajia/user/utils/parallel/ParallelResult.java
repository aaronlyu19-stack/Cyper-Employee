package cn.caijiajia.user.utils.parallel;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

/**
 * chencheng 2020/2/17
 */
public class ParallelResult<R> {

    private CompletableFuture<R> future;

    private R result;

    public ParallelResult(CompletableFuture<R> future) {
        this.future = future;
    }

    public R getResult() throws ExecutionException, InterruptedException {
        return future.get();
    }
}
