package cn.caijiajia.channelcore.difference.defaults.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.service.common.access.SensitiveCusMobService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * @author wuxiaoxing
 * @date 2023/7/6 14:21
 */
@Slf4j
@JobInfo
public class SyncSensitiveCusMobJob extends JobExecutor {

    @Autowired
    private SensitiveCusMobService sensitiveCusMobService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject jsonObject = JSON.parseObject(externalData);
        String bucketName = jsonObject.getString("bucketName");
        try {
            if (bucketName.contains("bigdata")) {
                AliyunVaultContext.setAccount("bigdata");
            }
            sensitiveCusMobService.loadSensitiveCusMob(bucketName, jsonObject.getString("ossAddress"), jsonObject.getInteger("size"));
        }finally {
            if (bucketName.contains("bigdata") ) {
                AliyunVaultContext.removeAccount();
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }
}
