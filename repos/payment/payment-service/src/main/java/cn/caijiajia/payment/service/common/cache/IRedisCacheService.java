package cn.caijiajia.payment.service.common.cache;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
public interface IRedisCacheService {

    <T> Optional<T> get(String key, Class<T> clz);

    Optional<String> get(String key);

    void set(String key, Object obj);

    boolean setIfAbsent(String key, Object obj);

    void setTimeoutHour(String key, Object obj, int timeout);

    long incrementExpireHour(String key, long value, int timeOutHour);

    long incrementExpireAt(String key, long value, int timeOutDay);

    long incrementExpireAtHour(String key, long value, int timeOutHour);

    long getKeyExpire(String key, TimeUnit timeUnit);

    void delete(String key);

    void queueOffer(String key, List<String> list);

    long queueSize(String key);

    Optional<String> queuePoll(String key);

    void clearAll(String pattern);

}
