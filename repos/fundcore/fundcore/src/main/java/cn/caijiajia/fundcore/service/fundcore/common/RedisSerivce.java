package cn.caijiajia.fundcore.service.fundcore.common;

import cn.caijiajia.fundcore.bo.PostpositionAssetBo;
import cn.caijiajia.fundcore.configuration.Configs;
import cn.caijiajia.fundcore.constant.CommonConstant;
import cn.caijiajia.fundcore.enums.BizSupportEnum;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.configs.StandGraySwitcher;
import cn.caijiajia.fundcore.service.gateway.fundgw.callback.listener.FgCallbackByRedisAndFlowHandler;
import cn.caijiajia.redis.client.RedisClient;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RedisSerivce {
    @Qualifier(value = "fundcore")
    @Autowired
    private RedisClient redisClient;

    @Autowired
    private Configs configs;

    @Autowired
    private StandGraySwitcher standGraySwitcher;

    public void set(String key, String value, long timeout, TimeUnit unit) {
        redisClient.getRedisOps().opsForValue().set(key, value, timeout, unit);
    }

    public void set(String key, String value) {
        redisClient.getRedisOps().opsForValue().set(key, value);
    }

    /**
     * Set {@code key} to hold the string {@code value} if {@code key} is absent.
     * 根据key设置value,当key不存在时设置成功:返回true,否则设置失败:返回false
     *
     * @param key
     * @param value
     * @return
     * @see <a href="http://redis.io/commands/setnx">Redis Documentation: SETNX</a>
     */
    public boolean setIfAbsent(String key, String value) {
        Boolean b = redisClient.getRedisOps().opsForValue().setIfAbsent(key, value);
        return b != null && b;
    }

    /**
     * Set {@code key} to hold the string {@code value} if {@code key} is absent.
     * 根据key设置value,当key不存在时设置成功:返回true,否则设置失败:返回false
     *
     * @param key
     * @param value
     * @param timeout
     * @param timeUnit
     * @return
     * @see <a href="http://redis.io/commands/setnx">Redis Documentation: SETNX</a>
     */
    public boolean setIfAbsent(String key, String value, long timeout, TimeUnit timeUnit) {
        if (setIfAbsent(key, value)) {
            // 设置成功时, 设置一下失效时间
            redisClient.getRedisOps().expire(key, timeout, timeUnit);
            return true;
        }
        return false;
    }

    public String get(String key) {
        return StringUtils.isBlank(key) ? null : redisClient.get(key);
    }

    public void delete(String[] keys) {
        redisClient.delete(keys);
    }

    public void delete(String key) {
        redisClient.delete(key);
    }

    /**
     * 判断缓存中是否包含指定的key
     *
     * @param key
     * @return
     * @author bazhandao
     * @date 2023-04-26
     */
    public boolean hasKey(String key) {
        Boolean b = redisClient.getRedisOps().hasKey(key);
        return b != null && b;
    }


    /**
     * 向指定key值的集合中放入value
     *
     * @param key
     * @param value
     */
    public void setSetKeyValue(String key, String value) {
        redisClient.getRedisOps().opsForSet().add(key, value);
    }

    /**
     * 获取指定key值集合的count个随机元素
     *
     * @param key
     * @param count
     * @return
     */
    public Set<String> getSet(String key, Long count) {
        return redisClient.getRedisOps().opsForSet().distinctRandomMembers(key, count);
    }


    /**
     * 随机从set中取出一个元素
     *
     * @param key String
     * @return members
     */
    public String randomMemberFromSet(String key) {
        return redisClient.getRedisOps().opsForSet().randomMember(key);
    }

    /**
     * set是否包含元素值
     *
     * @param key   String
     * @param value String
     * @return Boolean
     */
    public Boolean isSetMember(String key, String value) {
        return redisClient.getRedisOps().opsForSet().isMember(key, value);
    }

    /**
     * set是否包含元素值
     *
     * @param key String
     * @return Long
     */
    public Long getSetSize(String key) {
        return redisClient.getRedisOps().opsForSet().size(key);
    }

    /**
     * 先从缓存中读取数据
     *
     * @param bank
     * @param bizSupportEnum
     * @param bizSerial
     * @param clazz
     * @param <T>
     * @return
     */
    public <T> T getResultByCache(String bank, BizSupportEnum bizSupportEnum, String bizSerial, Class<T> clazz) {
        T t = null;
        try {
            String redisKey = String.format(FgCallbackByRedisAndFlowHandler.REDIS_KEY, bank, bizSupportEnum.name(), bizSerial);
            String result = get(redisKey);
            if (StringUtils.isNotBlank(result)) {
                log.info("从缓存中获取数据，redisKey={}, value={}", redisKey, result);
                t = JSONObject.parseObject(result, clazz);
            }
        } catch (Exception ex) {
            log.warn("bank={}, bizSupportEnum={}, 从缓存中获取数据失败", bank, bizSupportEnum.name(), ex);
        }
        return t;
    }

    public boolean fundgwCallbackFlag(String bank, BizSupportEnum bizSupportEnum, String bizSerial) {
        try {
            String redisKey = String.format(FgCallbackByRedisAndFlowHandler.FUNDGW_CALLBACK_REDIS_KEY, bank, bizSupportEnum.name(), bizSerial);
            String result = get(redisKey);
            return StringUtils.isNotBlank(result);
        } catch (Exception ex) {
            log.warn("bank={}, bizSupportEnum={}, 从缓存中获取回调数据失败", bank, bizSupportEnum.name(), ex);
        }
        return false;
    }

    /**
     * 存入缓存中
     */
    public void setCache(String redisKey, Object result) {
        try {
            Integer cacheTime = Optional.ofNullable(configs.getCreditCacheTime().get(DbKeyThreadlocalStore.getBankThreadLocal())).orElse(configs.getCreditCacheTime().get("DEFAULT"));
            if (cacheTime == null) {
                cacheTime = 10;
            }
            set(redisKey, JSONObject.toJSONString(result), cacheTime, TimeUnit.MINUTES);
        } catch (Exception ex) {
            log.warn("存入缓存异常， redisKey:{}", redisKey, ex);
        }
    }

    /**
     * 缓存中是否包含
     *
     * @return
     */
    public boolean cacheContain(String redisKey) {
        try {
            String result = get(redisKey);
            return StringUtils.isNotBlank(result);
        } catch (Exception ex) {
            log.warn("从缓存中获取数据异常， redisKey:{}", redisKey, ex);
            return false;
        }
    }

    /**
     * 申请过后需要暂停的时间配置
     *
     * @param bank
     * @param bizType
     * @return
     */
    private Integer getProcessPausedTime(String bank, String bizType) {

        //根据资方选择放款查询时间，没有配置的，取默认时间
        boolean flag = Optional.ofNullable(configs.getQueryWaitTimeConf().get(bizType)).isPresent();
        Integer timeWait = 2;
        if (flag && Optional.ofNullable(configs.getQueryWaitTimeConf().get(bizType).get(bank)).isPresent()) {
            timeWait = Optional.ofNullable(configs.getQueryWaitTimeConf().get(bizType).get(bank)).get();
        } else if (flag && Optional.ofNullable(configs.getQueryWaitTimeConf().get(bizType).get("DEFAULT")).isPresent()) {
            timeWait = Optional.ofNullable(configs.getQueryWaitTimeConf().get(bizType).get("DEFAULT")).orElse(2);
        }

        return timeWait;
    }

    /**
     * 获取秒级配置
     *
     * @param bank
     * @param bizType
     * @return
     */
    private Integer getProcessPausedTimeBySecond(String bank, String bizType) {
        // 支持秒级配置，通过业务类型 + "_SECOND"
        if (BizSupportEnum.CREDIT_QUERY.name().equals(bizType) || BizSupportEnum.LEND_QUERY.name().equals(bizType)) {
            String secondBizTypeSupport = bizType + "_SECOND";
            boolean flag = Optional.ofNullable(configs.getQueryWaitTimeConf().get(secondBizTypeSupport)).isPresent();
            if (flag && Optional.ofNullable(configs.getQueryWaitTimeConf().get(secondBizTypeSupport).get(bank)).isPresent()) {
                return configs.getQueryWaitTimeConf().get(secondBizTypeSupport).get(bank);
            }
        }
        return null;
    }

    public String setBizFlowPausedTime(String pausedKey, String bank, String bizSerial, String bizSupport) {
        pausedKey = StringUtils.isBlank(pausedKey) ? String.format(CommonConstant.BUSINESS_PAUSED_REDIS_KEY, bank, bizSerial) : pausedKey;
        try {
            // 判断是否有配置秒级间隔，如果没有，则使用分钟级间隔
            Integer processPausedTimeSecond = getProcessPausedTimeBySecond(bank, bizSupport);
            if (processPausedTimeSecond != null && processPausedTimeSecond > 0) {
                set(pausedKey, bizSerial, processPausedTimeSecond, TimeUnit.SECONDS);
                return pausedKey;
            }

            Integer processPausedTime = getProcessPausedTime(bank, bizSupport);
            if (processPausedTime > 0) {
                // 设置查询暂停时间
                set(pausedKey, bizSerial, processPausedTime, TimeUnit.MINUTES);
            }
        } catch (Exception e) {
            log.warn("查询暂停时间存入redis异常", e);
        }

        return pausedKey;
    }


    public void incr(String key) {
        redisClient.getRedisOps().opsForValue().increment(key, 1);
    }

    public boolean expire(String key) {
        return expire(key, 30, TimeUnit.MINUTES);
    }

    public boolean expire(String key, long timeout, TimeUnit unit) {
        return redisClient.getRedisOps().expire(key, timeout, unit);
    }

    /**
     * 缓存动码hold单标识
     *
     * @param bizSerial
     * @param bank
     */
    public void setVcodeRepayHoldKey(String bizSerial, String bank) {
       String holdKey = String.format(CommonConstant.REPAY_VCODE_HOLD_KEY, bank, bizSerial) ;
        try {
            // 获取hold单的暂停时间
            PostpositionAssetBo postpositionAssetBo = standGraySwitcher.getPostpositionAssetConfig(bank);
            if(Objects.isNull(postpositionAssetBo)){
                return;
            }
            Integer processPausedTime = postpositionAssetBo.getTimeOut();
            if (processPausedTime > 0) {
                // 设置查询暂停时间
                set(holdKey, bizSerial, processPausedTime, TimeUnit.SECONDS);
            }
        } catch (Exception e) {
            log.warn("查询暂停时间存入redis异常", e);
        }
    }
}
