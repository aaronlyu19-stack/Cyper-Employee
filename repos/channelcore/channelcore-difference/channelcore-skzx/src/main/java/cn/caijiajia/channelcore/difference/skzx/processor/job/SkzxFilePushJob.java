package cn.caijiajia.channelcore.difference.skzx.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.difference.skzx.config.SkzxFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.skzx.service.repay.SkzxFilePushDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DateFormatUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * @author wuxiaoxing
 * @date 2022/12/13 16:29
 */
@JobInfo
public class SkzxFilePushJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private SkzxFilePushPropertiesConfig skzxFilePushPropertiesConfig;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private SkzxFilePushDataService skzxFilePushDataService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject exterArgument = null;
        if (StringUtils.isNotBlank(externalData)) {
            logger.info(">>>SkzxFilePushJob Job 参数:{}", externalData);
            exterArgument = JSONObject.parseObject(externalData);
        }
        String bucktName = skzxFilePushPropertiesConfig.getBucketName();
        List<SkzxFilePushPropertiesConfig.SkzxFilePushObj> skzxFilePushObjList = skzxFilePushPropertiesConfig.getDidiFilePushList();
        logger.info(">>>文件解析处理开始...buckName:{}", bucktName);
        CountDownLatch latch = new CountDownLatch(skzxFilePushObjList.size());
        List<Future<Boolean>> threadCall = new ArrayList<>();
        String batchNo = (exterArgument != null && StringUtils.isNotBlank(exterArgument.getString("batchNo"))) ?
                exterArgument.getString("batchNo") : DateFormatUtils.format(new Date(), "yyyyMMdd");
        for (SkzxFilePushPropertiesConfig.SkzxFilePushObj skzxFilePushObj : skzxFilePushObjList) {
            logger.info(">>>SKZX 异步处理任务 {},{},{}", skzxFilePushObj.getFileType(),
                    skzxFilePushObj.getFilepath(), skzxFilePushObj.getFileName());
            Future<Boolean> future = threadPoolTaskExecutor
                    .submit(() -> {
                        String fileType = skzxFilePushObj.getFileType();
                        String fileName = skzxFilePushObj.getFileName();
                        String filepath = skzxFilePushObj.getFilepath();
                        String fileOssBuketName = bucktName;
                        try {
                            ///// 大数据要求  上下文需要添加 Account ‘bigdata’
                            if (fileOssBuketName.contains("bigdata")) {
                                AliyunVaultContext.setAccount("bigdata");
                            }
                            skzxFilePushDataService.readFileDataPersistence(batchNo, fileOssBuketName, fileName, fileType, filepath);
                        } catch (Exception e) {
                            logger.warn("DidiFilePushJob 文件解析异常,fileType:" + fileType + ",fileName:" + fileName
                                    , e);
                            return false;
                        } finally {
                            latch.countDown();
                            if (fileOssBuketName.contains("bigdata")) {
                                AliyunVaultContext.removeAccount();
                            }
                        }
                        return true;
                    });
            threadCall.add(future);
        }

        try {
            latch.await(10, TimeUnit.SECONDS);
        } catch (Exception e) {
            logger.warn(">>>DidiFilePushJob 处理任务超时!批量取消任务 ", e);
            for (Future<Boolean> turure : threadCall) {
                turure.cancel(true);
            }
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE
                , JobCodeMessages.SUCCESS_MESSAGE);
    }
}
