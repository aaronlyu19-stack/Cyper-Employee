package cn.caijiajia.customercenter.customer.job;

import cn.caijiajia.customercenter.base.util.LockUtil;
import cn.caijiajia.customercenter.base.util.LogUtil;
import cn.caijiajia.customercenter.customer.service.CustomerChangeLogFixService;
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
 * 客户变更日志数据修复任务
 * <p>
 * 问题描述：2025-3-24 到 2025-5-12 之间的变更记录中，lastInfo 和 currInfo 两个字段的
 * customerMainInfo 数据都是变更前的数据（应该 currInfo 是变更后的数据）
 * <p>
 * 修复逻辑：
 * 1. 按 uid 分组查询问题时间段内的变更记录
 * 2. 对每个 uid 的变更记录按 id 正序排序
 * 3. 对比第 N 条的 currInfo 和第 N+1 条的 lastInfo
 * 4. 如果不一致，用第 N+1 条的 lastInfo 更新第 N 条的 currInfo
 * 5. 如果第 N 条是最后一条，用当前主数据更新第 N 条的 currInfo
 *
 * @author 付晓飞
 * @date 2025-11-06
 */
@JobInfo
public class CustomerChangeLogFixJob extends JobExecutor {

    @Resource(name = "customercenterRedisClient")
    private RedisClient redisClient;

    @Resource
    private CustomerChangeLogFixService customerChangeLogFixService;

    // 客户变更日志修复最小id
    final static String MIN_ID_KEY = "CC:CUSTOMER_CHANGE_LOG_FIX:MIN_ID";

    // 客户变更日志修复锁key
    final static String FIX_LOCK_KEY = "CC:CUSTOMER_CHANGE_LOG_FIX:LOCK";

    // 默认每批处理的数据量
    final static int DEFAULT_PAGE_SIZE = 100;

    // 默认最大 customer_change_log 的 id（2025-5-13日最大id：169499092）
    final static long DEFAULT_MAX_ID = 169499092L;

    @Override
    public JobResult execute(String externalData) {
        // 1. 解析外部数据
        JSONObject jsonObject = JSON.parseObject(externalData);
        if (jsonObject == null) {
            jsonObject = new JSONObject();
        }

        // 获取配置参数（使用final修饰，以便在lambda中使用）
        final int pageSize = jsonObject.getIntValue("pageSize") > 0
                ? jsonObject.getIntValue("pageSize")
                : DEFAULT_PAGE_SIZE;

        final long maxId = jsonObject.getLongValue("maxId") > 0
                ? jsonObject.getLongValue("maxId")
                : DEFAULT_MAX_ID;

        // 2. 获取当前处理的最小id
        String minIdStr = jsonObject.getString("minId");
        if (StringUtils.isBlank(minIdStr)) {
            minIdStr = redisClient.get(MIN_ID_KEY);
        } else {
            redisClient.set(MIN_ID_KEY, minIdStr);
        }

        // 校验是否可以结束任务
        if (StringUtils.isNotBlank(minIdStr) && Long.parseLong(minIdStr) > maxId) {
            // 最小ID 大于 任务最大ID，结束任务
            LogUtil.info("客户变更日志修复任务结束，最小ID大于最大ID", "CustomerChangeLogFixJob", "minId:{}", minIdStr);
            return JobResult.success();
        }

        // 3. 获取分布式锁，获取本次处理的id范围
        Pair<Long, Long> minMaxId = LockUtil.lock(FIX_LOCK_KEY, () -> {
            String s = redisClient.get(MIN_ID_KEY);
            if (StringUtils.isBlank(s)) {
                // 默认从1开始
                s = "1";
            }
            try {
                // 组建最小id和最大id
                long minId = Long.parseLong(s);
                long currentMaxId = Math.min(minId + pageSize - 1, maxId);
                redisClient.set(MIN_ID_KEY, String.valueOf(currentMaxId + 1));
                return new Pair<>(minId, currentMaxId);
            } catch (Exception e) {
                LogUtil.error("客户变更日志修复任务获取最小id出错", "CustomerChangeLogFixJob", e, s);
                throw e;
            }
        });

        Long minId = minMaxId.getKey();
        Long currentMaxId = minMaxId.getValue();

        if (minId > currentMaxId) {
            // 最大最小id相同时结束
            LogUtil.info("客户变更日志修复任务结束", "CustomerChangeLogFixJob", "minId:{},maxId:{}", minId, currentMaxId);
            return JobResult.success();
        }

        // 4. 执行修复任务
        LogUtil.info("客户变更日志修复任务开始", "CustomerChangeLogFixJob", "minId:{},maxId:{}", minId, currentMaxId);
        try {
            customerChangeLogFixService.fixChangeLog(minId, currentMaxId);
            LogUtil.info("客户变更日志修复任务完成", "CustomerChangeLogFixJob", "minId:{},maxId:{}", minId, currentMaxId);
        } catch (Exception e) {
            LogUtil.error("客户变更日志修复任务执行失败", "CustomerChangeLogFixJob", e, "minId:{},maxId:{}", minId, currentMaxId);
            return JobResult.fail(e.getMessage());
        }

        return JobResult.success();
    }
}
