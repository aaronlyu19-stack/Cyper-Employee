package cn.caijiajia.payment.service.common.cache.impl;

import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.payment.common.constant.PayInnerCode;
import cn.caijiajia.payment.common.constant.inner.error.ErrorRspCodeEnum;
import cn.caijiajia.payment.service.common.cache.IRedisCacheService;
import cn.caijiajia.payment.util.DateUtil;
import cn.caijiajia.payment.util.PayLog;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.http.util.Args;
import org.joda.time.DateTime;
import org.springframework.data.redis.core.SetOperations;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.data.redis.support.atomic.RedisAtomicLong;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

/**
 * @author liMingLiang
 * @date 2019-07-11
 */
@Slf4j
@Service
public class RedisCacheServiceImpl implements IRedisCacheService {

    private static final PayLog PAY_LOG = PayLog.of(log);
    private static final String KEY_CHECK = "key 不能为空";
    private static final String VALUE_CHECK = "value 不能为空";

    @Resource(name = "payment")
    private RedisClient redisClient;

    @Override
    public <T> Optional<T> get(String key, Class<T> clz) {
        Args.notBlank(key, KEY_CHECK);

        String valueStr = redisClient.get(rebuildKey(key));
        if (StringUtils.isBlank(valueStr)) {
            return Optional.empty();
        }
        return Optional.ofNullable(JSON.parseObject(valueStr, clz));
    }

    @Override
    public Optional<String> get(String key) {
        Args.notBlank(key, KEY_CHECK);

        return Optional.ofNullable(redisClient.get(rebuildKey(key)));
    }

    @Override
    public void set(String key, Object obj) {
        Args.notBlank(key, KEY_CHECK);
        Args.notNull(obj, VALUE_CHECK);

        String value;
        if (obj instanceof String) {
            value = (String) obj;
        } else {
            value = JSON.toJSONString(obj);
        }
        redisClient.set(rebuildKey(key), value);
    }

    @Override
    public boolean setIfAbsent(String key, Object obj) {
        Args.notBlank(key, KEY_CHECK);
        Args.notNull(obj, VALUE_CHECK);

        String value;
        if (obj instanceof String) {
            value = (String) obj;
        } else {
            value = JSON.toJSONString(obj);
        }

        StringRedisTemplate stringRedisTemplate = (StringRedisTemplate) redisClient.getRedisOps();
        return stringRedisTemplate.opsForValue().setIfAbsent(rebuildKey(key), value);
    }

    @Override
    public void setTimeoutHour(String key, Object obj, int timeout) {
        Args.notBlank(key, KEY_CHECK);
        Args.notNull(obj, VALUE_CHECK);

        String value;
        if (obj instanceof String) {
            value = (String) obj;
        } else {
            value = JSON.toJSONString(obj);
        }
        redisClient.getRedisOps().opsForValue().set(rebuildKey(key), value, timeout, TimeUnit.HOURS);
    }

    @Override
    public long incrementExpireHour(String key, long value, int timeOutHour) {
        Args.notBlank(key, KEY_CHECK);
        if (value <= 0
                || timeOutHour <= 0) {
            throw new CjjServerException(ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getCode(), ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getMsg());
        }

        String paymentKey = rebuildKey(key);
        StringRedisTemplate stringRedisTemplate = (StringRedisTemplate) redisClient.getRedisOps();
        RedisAtomicLong redisAtomicLong = new RedisAtomicLong(paymentKey, stringRedisTemplate.getConnectionFactory());
        if (!stringRedisTemplate.hasKey(paymentKey)) {
            // 设置初值
            redisAtomicLong.set(0);
        }

        // 设置多久后过期
        redisAtomicLong.expire(timeOutHour, TimeUnit.HOURS);

        ValueOperations<String, String> forValue = stringRedisTemplate.opsForValue();
        Long increment = forValue.increment(paymentKey, value);

        return increment;
    }

    @Override
    public long incrementExpireAt(String key, long value, int timeOutDay) {
        Args.notBlank(key, KEY_CHECK);
        if (value <= 0
                || timeOutDay <= 0) {
            throw new CjjServerException(ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getCode(), ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getMsg());
        }

        String paymentKey = rebuildKey(key);
        StringRedisTemplate stringRedisTemplate = (StringRedisTemplate) redisClient.getRedisOps();
        ValueOperations<String, String> forValue = stringRedisTemplate.opsForValue();
        if (stringRedisTemplate.hasKey(paymentKey)) {
            Long increment = forValue.increment(paymentKey, value);
            return increment;
        }

        RedisAtomicLong redisAtomicLong = new RedisAtomicLong(paymentKey, stringRedisTemplate.getConnectionFactory());
        //设置初值
        redisAtomicLong.set(0);
        //设置到什么时间过期.例：当前时间的60s后过期
        DateTime nowDateTime = DateTime.now();
        DateTime expireAtDateTime = nowDateTime.plusDays(timeOutDay);
        Date expireAtDate = DateUtil.stringToDate(expireAtDateTime.toString(), null);
        redisAtomicLong.expireAt(expireAtDate);
        Long increment = forValue.increment(paymentKey, value);
        return increment;

    }

    @Override
    public long incrementExpireAtHour(String key, long value, int timeOutHour) {
        Args.notBlank(key, KEY_CHECK);
        if (value <= 0
                || timeOutHour <= 0) {
            throw new CjjServerException(ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getCode(), ErrorRspCodeEnum.REDIS_VALUE_ILLEGAL_PARAM_ERROR.getMsg());
        }

        String paymentKey = rebuildKey(key);
        StringRedisTemplate stringRedisTemplate = (StringRedisTemplate) redisClient.getRedisOps();
        ValueOperations<String, String> forValue = stringRedisTemplate.opsForValue();
        if (stringRedisTemplate.hasKey(paymentKey)) {
            Long increment = forValue.increment(paymentKey, value);
            return increment;
        }

        RedisAtomicLong redisAtomicLong = new RedisAtomicLong(paymentKey, stringRedisTemplate.getConnectionFactory());
        //设置初值
        redisAtomicLong.set(0);
        //设置到什么时间过期.例：当前时间的60s后过期
        DateTime nowDateTime = DateTime.now();
        DateTime expireAtDateTime = nowDateTime.plusHours(timeOutHour);
        Date expireAtDate = expireAtDateTime.toDate();
        redisAtomicLong.expireAt(expireAtDate);
        Long increment = forValue.increment(paymentKey, value);
        return increment;
    }

    @Override
    public long getKeyExpire(String key, TimeUnit timeUnit) {
        String paymentKey = rebuildKey(key);
        StringRedisTemplate stringRedisTemplate = (StringRedisTemplate) redisClient.getRedisOps();
        return stringRedisTemplate.getExpire(paymentKey, timeUnit);
    }

    @Override
    public void delete(String key) {
        redisClient.delete(rebuildKey(key));
    }

    @Override
    public void queueOffer(String key, List<String> list) {
        redisClient.getRedisOps().opsForList().leftPushAll(rebuildKey(key), list);
    }

    @Override
    public long queueSize(String key) {
        Long size = redisClient.getRedisOps().opsForList().size(rebuildKey(key));
        return size == null ? 0 : size;
    }

    @Override
    public Optional<String> queuePoll(String key) {
        return Optional.ofNullable(redisClient.getRedisOps().opsForList().rightPop(rebuildKey(key)));
    }

    /**
     * 警告：只可使用前缀匹配
     * 例：pay_config*
     */
    @Override
    public void clearAll(String pattern) {
        Args.notBlank(pattern, KEY_CHECK);
        pattern = rebuildKey(pattern);
        String startStr = StringUtils.left(pattern, pattern.length() - 1);

        Set<String> set = redisClient.keys(pattern);
        if (CollectionUtils.isEmpty(set)) {
            PAY_LOG.info("「Redis」「批量删除」无匹配的key，未执行删除: " + pattern);
            return;
        }
        redisClient.delete(set.toArray(new String[0]));
    }

    private String rebuildKey(String rawKey) {
        return PayInnerCode.PAYMENT + ":" + rawKey;
    }

}
