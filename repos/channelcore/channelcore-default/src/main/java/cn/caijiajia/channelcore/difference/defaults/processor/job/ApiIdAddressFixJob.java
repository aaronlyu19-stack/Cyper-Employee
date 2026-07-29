package cn.caijiajia.channelcore.difference.defaults.processor.job;

import brave.Tracing;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.service.common.file.IOssFileService;
import cn.caijiajia.channelcore.service.img.ApplyImageService;
import cn.caijiajia.channelcore.utils.SchedulerUtils;
import cn.caijiajia.schedulerplus.client.JobCodeMessages;
import cn.caijiajia.schedulerplus.client.JobExecutor;
import cn.caijiajia.schedulerplus.client.JobInfo;
import cn.caijiajia.schedulerplus.client.JobResult;
import cn.caijiajia.tradecommon.tradeutil.scheduler.SchedulerExt;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import javax.annotation.Resource;


/**
 * <pre>
 * API身份证地址修复
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/4/12
 */
@Slf4j
@JobInfo(jobName = "apiIdAddressFixJob")
public class ApiIdAddressFixJob extends JobExecutor {

    private static final String FIX_TYPE_JOB = "JOB";
    private static final String FIX_TYPE_DP = "DP";

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ApplyImageService applyImageService;
    @Autowired
    private IOssFileService ossFileService;
    @Resource(name = "threadPoolTaskExecutorForMarginal")
    private ThreadPoolTaskExecutor threadPoolTaskExecutor;

    @Override
    public JobResult execute(String externalData) {
        log.info("apiIdAddressFixJob executing...externalData:{}", externalData);
        final String fixType = JSON.parseObject(externalData).getString("fixType");

        if (FIX_TYPE_JOB.equals(fixType)) {
            final String uid = JSON.parseObject(externalData).getString("uid");
            final String channel = JSON.parseObject(externalData).getString("channel");
            this.fixIdentificationAddress(uid, channel);
        }

        if (FIX_TYPE_DP.equals(fixType)) {
            final String bucketName = JSON.parseObject(externalData).getString("bucketName");
            final String filePath = JSON.parseObject(externalData).getString("filePath");
            final String fieldList = JSON.parseObject(externalData).getString("fieldList");
            final String channel = JSON.parseObject(externalData).getString("channel");
            final String ossAccount = StringUtils.defaultIfBlank(JSON.parseObject(externalData).getString("ossAccount"), "bigdata");
            final String ossFileDelimiter = StringUtils.defaultIfBlank(JSON.parseObject(externalData).getString("ossFileDelimiter"), ",");
            final Integer nThread = JSON.parseObject(externalData).getInteger("nThread");
            final Integer maxWaitTaskCount = JSON.parseObject(externalData).getInteger("maxWaitTaskCount");
            final SchedulerExt schedulerExt = SchedulerUtils.getSchedulerExt(nThread, maxWaitTaskCount);
            threadPoolTaskExecutor.submit(Tracing.current().currentTraceContext().wrap(() ->
                    this.fixIdentificationAddressByDp(bucketName, filePath, fieldList, channel, ossAccount, ossFileDelimiter, schedulerExt)));
        }
        return new JobResult(JobCodeMessages.SUCCESS_CODE, JobCodeMessages.SUCCESS_MESSAGE);
    }

    private void fixIdentificationAddressByDp(String bucketName, String filePath, String fieldList, String channel, String ossAccount, String ossFileDelimiter, SchedulerExt schedulerExt) {
        ossFileService.readFile(bucketName, filePath, ossAccount, fieldList, ossFileDelimiter, uidMap -> {
            final String uid = uidMap.get("uid");
            this.fixIdentificationAddress(uid, channel);
        }, schedulerExt);
    }

    private void fixIdentificationAddress(String uid, String channel) {
        try {
            log.info("fixIdentificationAddress start uid {} and channel {}", uid, channel);
            final UserApply userApply = userApplyWrapMapper.getUserApply(uid, channel);
            if (userApply == null) {
                log.info("uid {} ignore by userApply is null", uid);
                return;
            }
            applyImageService.fixIdentificationAddress(userApply.getUid(), userApply.getChannel(), userApply.getSerial());
        } catch (Exception e) {
            log.warn("fixIdentificationAddress error", e);
        }
    }

}
