package cn.caijiajia.payment.job;

import cn.caijiajia.payment.bo.OssDataSyncConfig;
import cn.caijiajia.payment.common.enums.SyncDataProcessorEnum;
import cn.caijiajia.payment.service.ossDataSync.SyncDataByOssService;
import cn.caijiajia.schedulerplus.client.*;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Collections;
import java.util.List;

/**
 * 协议信息同步任务，通过两阶段游标保证数据一致性
 *
 * @author yude
 */
@Slf4j
@JobInfo(jobName = "syncSuccessContractInfoJob")
public class SyncSuccessContractInfoJob extends JobExecutor {
    @Autowired
    private SyncDataByOssService syncDataByOssService;

    @Override
    public JobResult execute(ShardingContext shardingContext, String externalData) {
        try {
            if (StringUtils.isEmpty(externalData)) {
                return JobResult.fail("参数不能为空");
            }

            OssDataSyncConfig ossDataSyncConfig = JSONObject.parseObject(externalData, OssDataSyncConfig.class);
            SyncDataProcessorEnum syncDataProcessorEnum = ossDataSyncConfig.getSyncDataProcessorEnum();
            List<String> keys = ossDataSyncConfig.getKeyList();
            // 手动补偿部分文件
            if (CollectionUtils.isNotEmpty(keys)) {
                syncDataByOssService.syncDataForCompensation(syncDataProcessorEnum, keys);
            } else {
                syncDataByOssService.syncData(syncDataProcessorEnum);
            }

        } catch (Exception e) {
            log.error("分片执行失败", e);
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

}

