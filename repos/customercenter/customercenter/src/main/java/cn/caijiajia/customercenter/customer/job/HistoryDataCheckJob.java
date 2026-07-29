package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.configuration.CustomerConfigs;
import cn.caijiajia.customercenter.customer.configuration.CustomerDataCheckConfig;
import cn.caijiajia.customercenter.customer.datafix.CustomerDataCheckService;
import cn.caijiajia.customercenter.customer.enums.DataCheckTypeEnum;
import cn.caijiajia.redis.client.RedisClient;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.hutool.core.lang.Pair;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.annotation.Resource;

/**
 * 历史数据检查任务
 *
 * @author 付晓飞
 * @date 2025/3/31 11:05
 */
@JobInfo
public class HistoryDataCheckJob extends JobExecutor {

    @Resource(name = "customercenterRedisClient")
    private RedisClient redisClient;

    @Resource
    private CustomerConfigs customerConfigs;

    @Resource
    private CustomerDataCheckService customerDataCheckService;

    // 客户数据校验最小id
    final static String MIN_ID_KEY = "CC:CUSTOMER_DATA_CHECK:MIN_ID:%s";

    // 客户信息校验锁key
    final static String CUSTOMER_DATA_CHECK_LOCK_KEY = "CC:CUSTOMER_DATA_CHECK:LOCK:%s";

    @Override
    public JobResult execute(String externalData) {
        // 1. 解析外部数据
        JSONObject jsonObject = JSON.parseObject(externalData);
        if (jsonObject == null) {
            jsonObject = new JSONObject();
        }
        // 校验数据类型
        String dataCheckTypes = jsonObject.getString("dataCheckTypes");
        // key（by key执行任务）
        String key = jsonObject.getString("key");
        if (StringUtils.isBlank(key)) {
            // 默认执行主表校验
            key = DataCheckTypeEnum.MAIN.name();
            dataCheckTypes = DataCheckTypeEnum.MAIN.name();
        }
        // 2. 构建分布式锁key和最小id key
        String minIdKey = String.format(MIN_ID_KEY, key);
        String lockKey = String.format(CUSTOMER_DATA_CHECK_LOCK_KEY, key);
        String minIdStr = redisClient.get(minIdKey);
        CustomerDataCheckConfig checkConfig = customerConfigs.getCustomerDataCheckConfig();
        // 校验是否可以结束任务
        if (StringUtils.isNotBlank(minIdStr) && Long.parseLong(minIdStr) > checkConfig.getMaxId()) {
            // 最大ID 大于 任务最大ID，结束任务
            LogUtil.info("当前任务结束，最小ID大于最大ID", "HistoryDataCheckJob", "minId:{}", minIdStr);
            return JobResult.success();
        }

        // 3. 获取最小id和最大id
        Pair<Long, Long> minMaxId = LockUtil.lock(lockKey, () -> {
            String s = redisClient.get(minIdKey);
            if (StringUtils.isBlank(s)) {
                // 默认从1开始
                s = "1";
            }
            try {
                // 组建最小id和最大id
                long minId = Long.parseLong(s);
                long maxId = Math.min(minId + checkConfig.getPageSize() - 1, checkConfig.getMaxId());
                redisClient.set(minIdKey, String.valueOf(maxId + 1));
                return new Pair<>(minId, maxId);
            } catch (Exception e) {
                LogUtil.error("历史数据检查任务获取最小id出错", "HistoryDataCheckJob", e, s);
                throw e;
            }
        });
        Long minId = minMaxId.getKey();
        Long maxId = minMaxId.getValue();
        if (minId > maxId) {
            // 最大最小id相同时结束
            LogUtil.info("历史数据检查任务结束", "HistoryDataCheckJob", "minId:{},maxId:{}", minId, maxId);
            return JobResult.success();
        }
        // 4. 执行任务
        LogUtil.info("历史数据检查任务开始", "HistoryDataCheckJob", "minId:{},maxId:{}", minId, maxId);
        customerDataCheckService.executeCheck(minId, maxId, dataCheckTypes);
        return JobResult.success();
    }
}
