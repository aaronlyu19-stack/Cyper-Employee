/**
 * Caijiajia confidential
 * <p>
 * Copyright (C) 2017 Shanghai Shuhe Co., Ltd. All rights reserved.
 * <p>
 * No parts of this file may be reproduced or transmitted in any form or by any means,
 * electronic, mechanical, photocopying, recording, or otherwise, without prior written
 * permission of Shanghai Shuhe Co., Ltd.
 */
package cn.caijiajia.user.service;

import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.user.configuration.Configs;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

/**
 * IP聚集数据服务
 * 负责记录和查询IP聚集情况，用于风控系统检测同IP多用户登录
 *
 * @author wuyichao
 * @date 2026/02/03
 */
@Service
public class IpAggregationService {

    private static final Logger log = LoggerFactory.getLogger(IpAggregationService.class);

    private static final String REDIS_KEY_PREFIX = "user:ip_user_aggregation:";
    private static final long ONE_HOUR_MILLIS = 3600_000L;
    private static final long TWO_HOURS_SECONDS = 7200L;


    @Autowired
    @Qualifier("userRedisClient")
    private RedisClient redisClient;

    @Autowired
    @Qualifier("taskExecutor")
    private AsyncTaskExecutor taskExecutor;

    @Autowired
    private Configs configs;
    /**
     * 异步记录用户登录IP数据
     * 在用户登录时调用，不阻塞登录流程
     *
     * @param uid 用户UID
     * @param ip 客户端IP
     */
    public void recordUserLoginAsync(String uid, String ip) {
        if (configs.getIpAggrSaveConfig() != 1) {
            return;
        }
        if (StringUtils.isBlank(uid) || StringUtils.isBlank(ip)) {
            log.warn("recordUserLoginAsync: uid or ip is blank. uid={}, ip={}", uid, ip);
            return;
        }

        taskExecutor.execute(() -> recordUserLogin(uid, ip));
    }

    /**
     * 记录用户登录IP数据到Redis
     * 使用ZSet存储，score为时间戳，member为uid
     *
     * @param uid 用户UID
     * @param ip 客户端IP
     */
    private void recordUserLogin(String uid, String ip) {
        try {
            String redisKey = REDIS_KEY_PREFIX + ip;
            long currentTimestamp = System.currentTimeMillis();
            long oneHourAgo = currentTimestamp - ONE_HOUR_MILLIS;

            // 1. 添加当前用户到 ZSet
            redisClient.getRedisOps().opsForZSet().add(redisKey, uid, currentTimestamp);

            // 2. 清理1小时前的过期数据
            redisClient.getRedisOps().opsForZSet().removeRangeByScore(redisKey, 0, oneHourAgo);

            // 3. 设置Key的TTL为2小时
            redisClient.getRedisOps().expire(redisKey, TWO_HOURS_SECONDS, TimeUnit.SECONDS);

            log.debug("recordUserLogin success. uid={}, ip={}", uid, ip);

        } catch (Exception e) {
            log.error("Failed to record IP aggregation data. uid={}, ip={}", uid, ip, e);
        }
    }

    /**
     * 查询指定IP在最近1小时内的不同用户数（排除当前用户）
     * 用于风控系统实时检测IP聚集情况
     *
     * @param ip 客户端IP
     * @param uid 当前用户UID（用于排除）
     * @return 不同用户数
     */
    public Integer queryDistinctUserCount(String ip, String uid) {
        if (StringUtils.isBlank(ip) || StringUtils.isBlank(uid)) {
            log.warn("queryDistinctUserCount: ip or uid is blank. ip={}, uid={}", ip, uid);
            return 0;
        }

        try {
            String redisKey = REDIS_KEY_PREFIX + ip;
            long currentTimestamp = System.currentTimeMillis();
            long oneHourAgo = currentTimestamp - ONE_HOUR_MILLIS;

            // 1. 统计1小时内的用户数
            Long count = redisClient.getRedisOps().opsForZSet().count(redisKey, oneHourAgo, currentTimestamp);
            if (count == null) {
                count = 0L;
            }

            // 2. 检查当前用户是否在集合中
            Double score = redisClient.getRedisOps().opsForZSet().score(redisKey, uid);

            // 3. 如果当前用户在集合中，且在1小时内，则减1
            if (score != null && score >= oneHourAgo) {
                count = Math.max(0, count - 1);
            }

            log.debug("queryDistinctUserCount result. ip={}, uid={}, count={}", ip, uid, count);

            return count.intValue();

        } catch (Exception e) {
            log.error("Failed to query IP aggregation data. ip={}, uid={}", ip, uid, e);
            return 0;
        }
    }
}
