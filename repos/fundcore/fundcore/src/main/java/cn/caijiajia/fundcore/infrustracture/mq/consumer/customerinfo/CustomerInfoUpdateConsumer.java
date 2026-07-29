package cn.caijiajia.fundcore.infrustracture.mq.consumer.customerinfo;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.fundcore.bo.common.CustomerInfoUpdateBo;
import cn.caijiajia.fundcore.configuration.CustomerInfoConfigs;
import cn.caijiajia.fundcore.constant.ErrorResponse;
import cn.caijiajia.fundcore.service.customerinfo.CustomerInfoHandleService;
import cn.caijiajia.fundcore.service.fundcore.common.RedisSerivce;
import cn.caijiajia.fundcore.util.redisson.DistributedLockUtil;
import com.alibaba.fastjson.JSON;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import javax.annotation.Nonnull;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * 客户信息更新消费
 *
 * @author liuchenglong
 * @date 2021/08/09 下午1:44
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerInfoUpdateConsumer {

    private final CustomerInfoHandleService customerInfoHandleService;
    private final RedisSerivce redisSerivce;
    private static final String REDIS_KEY_SEPARATION = "CustomerInfoUpdateConsumer";
    private static final String LOCK_KEY_SEPARATION = "CustomerInfoUpdateConsumerLock";
    private final CustomerInfoConfigs customerInfoConfigs;
    private final DistributedLockUtil distributedLockUtil;

    public void receiveCustomerInfoUpdateMsg(@Payload CustomerInfoUpdateBo customerInfoUpdateBo) {
        try {
            log.info("CustomerInfoUpdateConsumer receiveCustomerInfoUpdateMsg start, customerInfoUpdateBo:{}", customerInfoUpdateBo);
            if (Objects.isNull(customerInfoUpdateBo)) {
                log.warn("CustomerInfoUpdateConsumer receiveCustomerInfoUpdateMsg customerInfoUpdateBo is null");
                return;
            }
            if (StringUtils.isBlank(customerInfoUpdateBo.getUid())) {
                log.warn("CustomerInfoUpdateConsumer receiveCustomerInfoUpdateMsg uid is blank");
                return;
            }
            if (isRepeatRequest(customerInfoUpdateBo)) {
                log.info("CustomerInfoUpdateConsumer receiveCustomerInfoUpdateMsg 收到重复消息，不予处理, 消息内容:{}",
                        JSON.toJSONString(customerInfoUpdateBo));
                return;
            }
            customerInfoHandleService.customerInfoUpdateNotify(customerInfoUpdateBo);
        } catch (Exception e) {
            log.warn("客户信息更新消费发生异常", e);
            throw new CjjServerException(ErrorResponse.SYSTEM_ERROR_CODE, "客户信息更新消费发生异常");
        }
        log.info("CustomerInfoUpdateConsumer receiveCustomerInfoUpdateMsg end");
    }

    /**
     * 重复请求判断
     *
     * @param customerInfoUpdateBo 用户信息
     * @return true—重复请求，false-不是重复请求
     */
    private boolean isRepeatRequest(@Nonnull CustomerInfoUpdateBo customerInfoUpdateBo) {
        String uid = customerInfoUpdateBo.getUid();
        String key = REDIS_KEY_SEPARATION + uid;
        String lockKey = LOCK_KEY_SEPARATION + uid;
        if (redisSerivce.cacheContain(key)) {
            return true;
        }
        return distributedLockUtil.lock(lockKey, () -> setCache(key, customerInfoUpdateBo), null, "");
    }

    private boolean setCache(@Nonnull String key, @Nonnull CustomerInfoUpdateBo customerInfoUpdateBo) {
        if (redisSerivce.cacheContain(key)) {
            return true;
        }
        Integer interval = customerInfoConfigs.getCustomerInfoUpdateRepeatRequestInterval();
        interval = Objects.isNull(interval) ? 5 : interval;
        redisSerivce.set(key, JSON.toJSONString(customerInfoUpdateBo), interval, TimeUnit.SECONDS);
        return false;
    }
}
