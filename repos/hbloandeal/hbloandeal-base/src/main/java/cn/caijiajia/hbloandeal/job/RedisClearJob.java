package cn.caijiajia.hbloandeal.job;

import cn.caijiajia.hbloandeal.bo.RedisClearParamsBo;
import cn.caijiajia.hbloandeal.bo.RedisScanResultBo;
import cn.caijiajia.hbloandeal.configuration.Configs;
import cn.caijiajia.hbloandeal.service.cache.CacheService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.*;

/**
 * @author: 黄昊
 * @date: 2026/1/7 11:27 AM
 * @description: redis缓存清理任务
 */
@JobInfo(jobName = "redisClearJob")
@Slf4j
public class RedisClearJob extends JobExecutor {

    @Autowired
    private Configs configs;

    @Autowired
    private CacheService cacheService;

    private static final String REDIS_SCAN_CURSOR_KEY = "hbloandeal:redis_scan_cursor_key";

    private static final String PREFIX_FLAG = "*";

    @Override
    public JobResult execute(String extParams) {

        // 查询获取清理配置信息
        RedisClearParamsBo redisClearParamsBo = configs.getRedisClearParamsBo();
        if (Objects.isNull(redisClearParamsBo) || StringUtils.isBlank(redisClearParamsBo.getPrefix()) || redisClearParamsBo.getPrefix().startsWith(PREFIX_FLAG)) {
            log.info("RedisClearJob 未配置清理参数");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 判断清理开关是否打开
        if (1 != redisClearParamsBo.getClearSwitch()) {
            log.info("RedisClearJob 清理开关未打开");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // scan 扫描出待清理的keys
        String cursor = getRedisScanCursor(extParams);
        RedisScanResultBo redisScanResultBo = cacheService.scanKeys(redisClearParamsBo.getPrefix(), cursor, redisClearParamsBo.getClearNumber());

        // scan结果校验
        List<String> keys = redisScanResultBo.getKeys();
        if ("0".equals(redisScanResultBo.getCursor()) && CollectionUtils.isEmpty(keys)) {
            log.info("RedisClearJob 执行scan游标为0，删除执行完成");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        } else {
            // 缓存保存游标信息
            cacheService.set(REDIS_SCAN_CURSOR_KEY, redisScanResultBo.getCursor());
        }

        if (CollectionUtils.isEmpty(keys)) {
            log.info("RedisClearJob 待删除keys获取为空");
            return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
        }

        // 循环进行删除
        handleDeleteKeys(keys, redisClearParamsBo);

        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    /**
     * 删除keys
     *
     * @param keys               待删除的redis 的key
     * @param redisClearParamsBo 清理参数
     */
    private void handleDeleteKeys(List<String> keys, RedisClearParamsBo redisClearParamsBo) {
        int totalSize = keys.size();
        int onceDeleteNumber = redisClearParamsBo.getOnceDeleteNumber();
        int sleepTime = redisClearParamsBo.getSleepTime();

        // 计算需要循环的次数
        int batchCount = (totalSize + onceDeleteNumber - 1) / onceDeleteNumber;

        for (int i = 0; i < batchCount; i++) {
            // 计算当前批次的起始和结束索引
            int fromIndex = i * onceDeleteNumber;
            int toIndex = Math.min(fromIndex + onceDeleteNumber, totalSize);

            // 获取当前批次的keys
            List<String> batchKeys = keys.subList(fromIndex, toIndex);
            String[] keysArray = batchKeys.toArray(new String[0]);

            try {
                // 执行删除
                long start = System.currentTimeMillis();
                if (BooleanUtils.isTrue(redisClearParamsBo.getUseUnlink())) {
                    cacheService.unlink(keysArray);
                } else {
                    cacheService.delete(keysArray);
                }

                log.info("单次执行删除命令耗时：{}", System.currentTimeMillis() - start);

                // 每次删除完成后休眠一段时间
                Thread.sleep(sleepTime);
            } catch (Exception e) {
                log.error("RedisClearJob 删除keys失败，批次: {}, keys数量: {}", i + 1, batchKeys.size(), e);
            }
        }
    }

    /**
     * 获取 Redis SCAN 扫描的游标位置
     *
     * @return
     */
    private String getRedisScanCursor(String extParams) {

        // 缓存获取游标位置信息
        String cursor = cacheService.get(REDIS_SCAN_CURSOR_KEY);
        if (StringUtils.isNotBlank(extParams)) {
            try {
                RedisClearParamsBo redisClearParamsBo = JSONObject.parseObject(extParams, RedisClearParamsBo.class);
                if (Objects.nonNull(redisClearParamsBo) && StringUtils.isNotBlank(redisClearParamsBo.getScanCursor())) {
                    cursor = redisClearParamsBo.getScanCursor();
                }
            } catch (Exception e) {
                log.warn("RedisClearJob 解析extParams失败，使用缓存游标, extParams: {}", extParams, e);
            }
        }

        if (StringUtils.isBlank(cursor)) {
            // 缓存没有，则从0开始
            return "0";
        }
        return cursor;

    }

    public void insertRedisTestData() {
        for (int i = 0; i < 10; i++) {
            Map<String, String> batchInsert = new HashMap<>();
            for (int f = 0; f < 10000; f++) {
                batchInsert.put("hbloandealSchemeStageWarrantyFee" + UUID.randomUUID(), String.valueOf(f));
            }
            cacheService.multiSet(batchInsert);
        }
    }
}
