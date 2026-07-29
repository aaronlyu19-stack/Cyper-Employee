package cn.caijiajia.user.job.base;

import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import reactor.core.Disposable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * @author kancy
 * @date 2/3/2020 13:34
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JobExecuteTemplate<T> {
    private int nThread = Runtime.getRuntime().availableProcessors();
    /**
     * @param jobName
     * @param queryData
     * @param dataHandler
     */
    public void asyncExecute(String jobName, Supplier<List<T>> queryData, Predicate<T> dataHandler) {
        asyncExecute(jobName, queryData, dataHandler, 0);
    }

    /**
     * @param jobName
     * @param queryData
     * @param dataHandler
     * @param concurrentSize
     */
    public void asyncExecute(String jobName, Supplier<List<T>> queryData, Predicate<T> dataHandler, int concurrentSize) {
        log.info("{} JOB任务执行开始", jobName);
        long start = System.currentTimeMillis();
        doAsyncExecute(jobName, queryData, dataHandler, concurrentSize);
        log.info("{} JOB任务执行完毕,执行时间为{}ms", jobName, System.currentTimeMillis() - start);
    }

    private void doAsyncExecute(String jobName, Supplier<List<T>> queryData, Predicate<T> dataHandler, int concurrentSize) {
        LongAdder skipCount = new LongAdder();
        Disposable subscribe = null;
        try {
            List<T> rList = Mono.fromSupplier(queryData).block();
            if (CollectionUtils.isNotEmpty(rList)) {
                subscribe = Flux.just(rList).subscribe(list -> {
                    int maxTaskSize = list.size();
                    log.info("当前{} JOB任务总数量：{}", jobName, maxTaskSize);
                    int threadPoolSize = (concurrentSize > 0 && concurrentSize < maxTaskSize) ? concurrentSize : maxTaskSize;
                    ExecutorService executor = Executors.newFixedThreadPool(threadPoolSize);
                    Map<String, String> copyOfContextMap = MDC.getCopyOfContextMap();
                    CompletableFuture[] futures = list.stream().map(data -> CompletableFuture.runAsync(() -> {
                        boolean result = false;
                        String param = null;
                        try {
                            MDC.setContextMap(copyOfContextMap);
                            param = JSON.toJSONString(data);
//                            log.info("开始执行{} Job任务，入参：{}", jobName, param);
                            result = dataHandler.test(data);
                        } catch (Exception ex) {
                            log.error("执行{} Job报错, param:{}, exception:{}", jobName, param, ex);
                        }
                        if (!result){
                            skipCount.increment();
                        }
                    }, executor)).toArray(CompletableFuture[]::new);
                    CompletableFuture.allOf(futures).join();
                    log.info("{} Job任务处理总数量:{}, 失败数量:{}", jobName, list.size(), skipCount.intValue());
                    // 关闭线程池
                    closeExecutorService(executor);
                });
            } else {
                log.info("{} Job没有取到任何任务数据！", jobName);
            }
        } catch (Exception e) {
            log.error(String.format("任务处理失败：%s", jobName), e);
        } finally {
            if (subscribe != null && !subscribe.isDisposed()) {
                subscribe.dispose();
            }
        }
    }

    /**
     * 同步执行
     * @param jobName
     * @param queryData
     * @param dataHandler
     */
    public void syncExecute(String jobName, Supplier<List<T>> queryData, Predicate<T> dataHandler) {
        doAsyncExecute(jobName, queryData, dataHandler, 1);
    }

    private void closeExecutorService(ExecutorService executor) {
        try {
            executor.shutdown();
            executor.awaitTermination(1, TimeUnit.MINUTES);
        } catch (InterruptedException e) {
            log.error("closeExecutorService fail", e);
        }
    }

}