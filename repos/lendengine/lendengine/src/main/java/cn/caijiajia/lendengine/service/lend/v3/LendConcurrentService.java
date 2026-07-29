package cn.caijiajia.lendengine.service.lend.v3;

import com.google.common.collect.Maps;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

@Service
public class LendConcurrentService {

    Logger logger = LoggerFactory.getLogger(LendConcurrentService.class);

    @SuppressWarnings("unchecked")
    public <T> Map<String, Object> executeTask(T t, Map<String, Function<T, ?>> functions, ThreadPoolTaskExecutor executor) {
        Map<String, Object> facts = new HashMap<>(32);
        Map<String, CompletableFuture<?>> futures = buildFutures(t, functions, executor);
        futures.forEach((k, future) -> {
            Object o;
            try {
                if ((o = future.get(10, TimeUnit.SECONDS)) instanceof Map<?, ?>) {
                    facts.putAll((Map<? extends String, ?>) o);
                } else {
                    if (o != null) {
                        facts.put(k, o);
                    }
                }
            } catch (Exception e) {
                logger.warn("InputKeyV3Service.getRouteInputKeys get {} error", k, e);
            }
        });
        return facts;
    }

    private <T> Map<String, CompletableFuture<?>> buildFutures(T t, Map<String, Function<T, ?>> functions, ThreadPoolTaskExecutor executor) {
        Map<String, CompletableFuture<?>> results = Maps.newHashMap();
        if (MapUtils.isNotEmpty(functions)) {
            functions.forEach((k, v) -> results.put(k, CompletableFuture.supplyAsync(() -> apply(t, k, v), executor)));
        }
        return results;
    }

    private <T> Object apply(T t, String k, Function<T, ?> v) {
        try {
            return v.apply(t);
        } catch (Exception e) {
            logger.warn("LendConcurrentService.buildInputKeySyncList account error,{}", k, e);
            return Maps.newHashMap();
        }
    }

}
