package cn.caijiajia.channelcore.difference.aqy.processor.job;

import cn.caijiajia.aliyun.service.core.auth.AliyunVaultContext;
import cn.caijiajia.channelcore.difference.aqy.config.AqyFilePushPropertiesConfig;
import cn.caijiajia.channelcore.difference.aqy.service.file.AqyFilePushDataService;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import com.alibaba.fastjson.JSON;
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
public class AqyFilePushJob extends JobExecutor {
    protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Autowired
    private AqyFilePushPropertiesConfig aqyFilePushPropertiesConfig;
    @Resource(name = "threadPoolTaskExecutor")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;
    @Autowired
    private AqyFilePushDataService aqyFilePushDataService;

    @Override
    public JobResult execute(String externalData) {
        JSONObject exterArgument = null;
        if (StringUtils.isNotBlank(externalData)) {
            logger.info(">>>AqyFilePushJob Job 参数:{}", externalData);
            exterArgument = JSON.parseObject(externalData);
        }
        String bucktName = aqyFilePushPropertiesConfig.getBucketName();
        List<AqyFilePushPropertiesConfig.AqyFilePushObj> filePushObjList = aqyFilePushPropertiesConfig.getAqyFilePushList();
        logger.info(">>>文件解析处理开始...buckName:{}", bucktName);
        CountDownLatch latch = new CountDownLatch(filePushObjList.size());
        List<Future<Boolean>> threadCall = new ArrayList<>();
        String batchNo = (exterArgument != null && StringUtils.isNotBlank(exterArgument.getString("batchNo"))) ?
                exterArgument.getString("batchNo") : DateFormatUtils.format(new Date(), "yyyyMMdd");
        for (AqyFilePushPropertiesConfig.AqyFilePushObj filePushObj : filePushObjList) {
            logger.info(">>>AQY 异步处理任务 {},{},{}", filePushObj.getFileType(),
                    filePushObj.getFilepath(), filePushObj.getFileName());
            Future<Boolean> future = threadPoolTaskExecutor
                    .submit(() -> {
                        String fileType = filePushObj.getFileType();
                        String fileName = filePushObj.getFileName();
                        String filepath = filePushObj.getFilepath();
                        try {
                            ///// 大数据要求  上下文需要添加 Account ‘bigdata’
                            if (bucktName.contains("bigdata")) {
                                AliyunVaultContext.setAccount("bigdata");
                            }
                            aqyFilePushDataService.readFileDataPersistence(batchNo, bucktName, fileName, fileType, filepath);
                        } catch (Exception e) {
                            logger.warn("DidiFilePushJob 文件解析异常,fileType:" + fileType + ",fileName:" + fileName
                                    , e);
                            return false;
                        } finally {
                            latch.countDown();
                            if (bucktName.contains("bigdata")) {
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
